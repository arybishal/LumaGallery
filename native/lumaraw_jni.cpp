// lumaraw_jni.cpp — JNI bridge between Luma Gallery (Kotlin) and LibRaw.
//
// Kotlin side (exact contract):
//   package com.bishalaryal.lumagallery.data
//   object RawNative {
//     external fun nativeVersion(): String
//     external fun nativeProbe(path: String): String
//     external fun nativeDecode(path: String, tempK: Float, tint: Float,
//         exposureEV: Float, halfSize: Boolean, quality: Int,
//         highlightRecovery: Boolean): ByteArray?
//     external fun nativeThumbnail(path: String): ByteArray?
//   }
//
// LibRaw is used under the CDDL-1.0 license election; see NOTICE in the
// repository root. LibRaw source is NOT vendored in this repo; it is
// downloaded and statically linked by native/build-libraw.sh.

#include <jni.h>

#include <cmath>
#include <cstdint>
#include <cstdio>
#include <cstring>
#include <string>

#include "libraw/libraw.h"

namespace {

// ---------------------------------------------------------------- utilities

std::string sanitizeField(const char* s) {
  if (!s) return std::string();
  std::string out(s);
  for (char& c : out) {
    if (c == '|' || c == '\n' || c == '\r') c = ' ';
  }
  // Trim trailing spaces LibRaw sometimes leaves in make/model strings.
  while (!out.empty() && out.back() == ' ') out.pop_back();
  size_t first = out.find_first_not_of(' ');
  if (first == std::string::npos) return std::string();
  if (first > 0) out.erase(0, first);
  return out;
}

std::string fmtFloat(float v) {
  if (!(v > 0.0f) || !std::isfinite(v)) return std::string();
  char buf[64];
  std::snprintf(buf, sizeof(buf), "%g", static_cast<double>(v));
  return std::string(buf);
}

float clampf(float v, float lo, float hi) {
  if (!std::isfinite(v)) return lo;
  return v < lo ? lo : (v > hi ? hi : v);
}

// RAII for the JNI string chars.
struct JString {
  JNIEnv* env;
  jstring str;
  const char* chars;
  JString(JNIEnv* e, jstring s) : env(e), str(s), chars(nullptr) {
    if (str) chars = env->GetStringUTFChars(str, nullptr);
  }
  ~JString() {
    if (chars) env->ReleaseStringUTFChars(str, chars);
  }
  bool ok() const { return chars != nullptr && chars[0] != '\0'; }
};

// ------------------------------------------------------- white balance math
//
// Blackbody (Planckian) RGB approximation after Tanner Helland, valid
// roughly 1000K..40000K, channels 0..255. Only channel *ratios* are used,
// and always relative to the camera's own as-shot multipliers, so the
// sensor's spectral response (already encoded in cam_mul) is preserved:
// shifting the target temperature scales R/B multipliers by how the
// illuminant colour changes between the as-shot and target temperatures.

void blackbodyRGB(double tempK, double rgb[3]) {
  double t = clampf(static_cast<float>(tempK), 1000.0f, 40000.0f) / 100.0;
  double r = (t <= 66.0) ? 255.0
                         : 329.698727446 * std::pow(t - 60.0, -0.1332047592);
  double g = (t <= 66.0)
                 ? 99.4708025861 * std::log(t) - 161.1195681661
                 : 288.1221695283 * std::pow(t - 60.0, -0.0755148492);
  double b;
  if (t >= 66.0)
    b = 255.0;
  else if (t <= 19.0)
    b = 0.0;
  else
    b = 138.5177312231 * std::log(t - 10.0) - 305.0447927307;
  rgb[0] = clampf(static_cast<float>(r), 1.0f, 255.0f);
  rgb[1] = clampf(static_cast<float>(g), 1.0f, 255.0f);
  rgb[2] = clampf(static_cast<float>(b), 1.0f, 255.0f);
}

bool camMulValid(const LibRaw& raw) {
  const float* m = raw.imgdata.color.cam_mul;
  return m[0] > 0.01f && m[1] > 0.01f && m[2] > 0.01f &&
         std::isfinite(m[0]) && std::isfinite(m[1]) && std::isfinite(m[2]);
}

// Estimate the as-shot colour temperature (Kelvin) from cam_mul.
// Returns 0 when unknown (no/invalid camera WB, or WB already applied).
int estimateAsShotTempK(const LibRaw& raw) {
  if (!camMulValid(raw)) return 0;
  if (raw.imgdata.color.as_shot_wb_applied) return 0;
  const float* m = raw.imgdata.color.cam_mul;
  const double camRG = m[0] / m[1];
  const double camBG = m[2] / m[1];

  // 1) Camera-specific table (WBCT_Coeffs: CCT, R, G1, B, G2) when present:
  //    pick the entry whose R/G and B/G ratios are closest in log space.
  double bestDist = 1e30;
  int bestTemp = 0;
  for (int i = 0; i < 64; i++) {
    const float* e = raw.imgdata.color.WBCT_Coeffs[i];
    if (e[0] < 1000.0f || e[1] <= 0.01f || e[2] <= 0.01f || e[3] <= 0.01f)
      continue;
    double dR = std::log(camRG) - std::log(e[1] / e[2]);
    double dB = std::log(camBG) - std::log(e[3] / e[2]);
    double dist = dR * dR + dB * dB;
    if (dist < bestDist) {
      bestDist = dist;
      bestTemp = static_cast<int>(e[0] + 0.5f);
    }
  }
  if (bestTemp > 0 && bestDist < 0.25) return bestTemp;

  // 2) Generic fallback: search temperatures whose predicted multipliers
  //    (anchored to typical daylight multipliers R~1.9, B~1.35 at 5500K)
  //    best match the camera's ratios.
  double bbDay[3];
  blackbodyRGB(5500.0, bbDay);
  const double dayRG = bbDay[1] / bbDay[0];  // illuminant -> multiplier ratio
  const double dayBG = bbDay[1] / bbDay[2];
  bestDist = 1e30;
  bestTemp = 0;
  for (int t = 2000; t <= 12000; t += 25) {
    double bb[3];
    blackbodyRGB(t, bb);
    double predRG = 1.9 * (bb[1] / bb[0]) / dayRG;
    double predBG = 1.35 * (bb[1] / bb[2]) / dayBG;
    double dR = std::log(camRG) - std::log(predRG);
    double dB = std::log(camBG) - std::log(predBG);
    double dist = dR * dR + dB * dB;
    if (dist < bestDist) {
      bestDist = dist;
      bestTemp = t;
    }
  }
  return bestTemp;
}

// Fill params.user_mul for a target temperature/tint. Caller must have
// use_camera_wb/use_auto_wb cleared (LibRaw's scale_colors() would
// otherwise override user_mul with camera WB).
void setUserMul(LibRaw& raw, float tempK, float tint) {
  float mul[4];
  if (camMulValid(raw) && !raw.imgdata.color.as_shot_wb_applied) {
    const float* m = raw.imgdata.color.cam_mul;
    mul[0] = m[0];
    mul[1] = m[1];
    mul[2] = m[2];
    mul[3] = (m[3] > 0.01f) ? m[3] : m[1];
    if (tempK > 0.0f) {
      int asShot = estimateAsShotTempK(raw);
      double fromK = (asShot > 0) ? asShot : 5500.0;
      double bbFrom[3], bbTo[3];
      blackbodyRGB(fromK, bbFrom);
      blackbodyRGB(clampf(tempK, 2000.0f, 12000.0f), bbTo);
      // Multiplier ~ 1/illuminant, normalised so green stays put.
      double rScale = (bbFrom[0] / bbTo[0]) / (bbFrom[1] / bbTo[1]);
      double bScale = (bbFrom[2] / bbTo[2]) / (bbFrom[1] / bbTo[1]);
      mul[0] = static_cast<float>(mul[0] * rScale);
      mul[2] = static_cast<float>(mul[2] * bScale);
    }
  } else {
    // No usable camera WB: absolute multipliers from the generic anchor.
    double bbDay[3], bbTo[3];
    blackbodyRGB(5500.0, bbDay);
    blackbodyRGB(tempK > 0.0f ? clampf(tempK, 2000.0f, 12000.0f) : 5500.0,
                 bbTo);
    mul[0] = static_cast<float>(1.9 * (bbTo[1] / bbTo[0]) /
                                (bbDay[1] / bbDay[0]));
    mul[1] = 1.0f;
    mul[2] = static_cast<float>(1.35 * (bbTo[1] / bbTo[2]) /
                                (bbDay[1] / bbDay[2]));
    mul[3] = 1.0f;
  }
  // Tint -100 (green) .. +100 (magenta): scale green multipliers.
  float gScale = std::pow(2.0f, -clampf(tint, -100.0f, 100.0f) / 200.0f);
  mul[1] *= gScale;
  mul[3] *= gScale;
  for (int i = 0; i < 4; i++) raw.imgdata.params.user_mul[i] = mul[i];
}

jbyteArray toByteArray(JNIEnv* env, const unsigned char* data, size_t len) {
  if (len > 0x7fffffffu) return nullptr;
  jbyteArray arr = env->NewByteArray(static_cast<jsize>(len));
  if (!arr) return nullptr;
  env->SetByteArrayRegion(arr, 0, static_cast<jsize>(len),
                          reinterpret_cast<const jbyte*>(data));
  return arr;
}

}  // namespace

extern "C" {

// ------------------------------------------------------------------ version

JNIEXPORT jstring JNICALL
Java_com_bishalaryal_lumagallery_data_RawNative_nativeVersion(JNIEnv* env,
                                                              jobject /*thiz*/) {
  const char* v = LibRaw::version();
  return env->NewStringUTF(v ? v : "");
}

// -------------------------------------------------------------------- probe
// "1|width|height|make|model|lens|iso|aperture|shutter|focal|asShotTempK"
// on success (empty fields allowed), "0|<error>" on failure.
// width/height are the oriented output dimensions (flip applied).
// shutter is in seconds, aperture is f-number, focal is mm.

JNIEXPORT jstring JNICALL
Java_com_bishalaryal_lumagallery_data_RawNative_nativeProbe(JNIEnv* env,
                                                            jobject /*thiz*/,
                                                            jstring path) {
  JString p(env, path);
  if (!p.ok()) return env->NewStringUTF("0|empty path");

  LibRaw raw;
  int rc = raw.open_file(p.chars);
  if (rc != LIBRAW_SUCCESS) {
    std::string msg = "0|";
    msg += sanitizeField(LibRaw::strerror(rc));
    return env->NewStringUTF(msg.c_str());
  }

  const auto& sizes = raw.imgdata.sizes;
  int width = sizes.iwidth ? sizes.iwidth : sizes.width;
  int height = sizes.iheight ? sizes.iheight : sizes.height;

  std::string make = sanitizeField(raw.imgdata.idata.make);
  if (make.empty()) make = sanitizeField(raw.imgdata.idata.normalized_make);
  std::string model = sanitizeField(raw.imgdata.idata.model);
  if (model.empty()) model = sanitizeField(raw.imgdata.idata.normalized_model);
  std::string lens = sanitizeField(raw.imgdata.lens.Lens);
  if (lens.empty()) lens = sanitizeField(raw.imgdata.lens.makernotes.Lens);

  int tempK = estimateAsShotTempK(raw);

  char head[64];
  std::snprintf(head, sizeof(head), "1|%d|%d|", width, height);
  std::string out(head);
  out += make;
  out += '|';
  out += model;
  out += '|';
  out += lens;
  out += '|';
  out += fmtFloat(raw.imgdata.other.iso_speed);
  out += '|';
  out += fmtFloat(raw.imgdata.other.aperture);
  out += '|';
  out += fmtFloat(raw.imgdata.other.shutter);
  out += '|';
  out += fmtFloat(raw.imgdata.other.focal_len);
  out += '|';
  if (tempK > 0) out += std::to_string(tempK);
  return env->NewStringUTF(out.c_str());
}

// ------------------------------------------------------------------- decode
// Returns: 4-byte big-endian width, 4-byte big-endian height, then
// width*height*3 bytes of RGB888 row-major sRGB. Null on failure.
// tempK <= 0 means as-shot white balance. quality 0 = fast (linear
// interpolation), 1 = quality (AHD + light FBDD noise reduction).

JNIEXPORT jbyteArray JNICALL
Java_com_bishalaryal_lumagallery_data_RawNative_nativeDecode(
    JNIEnv* env, jobject /*thiz*/, jstring path, jfloat tempK, jfloat tint,
    jfloat exposureEV, jboolean halfSize, jint quality,
    jboolean highlightRecovery) {
  JString p(env, path);
  if (!p.ok()) return nullptr;

  LibRaw raw;
  if (raw.open_file(p.chars) != LIBRAW_SUCCESS) return nullptr;

  const int64_t pixels = static_cast<int64_t>(raw.imgdata.sizes.width) *
                         static_cast<int64_t>(raw.imgdata.sizes.height);
  if (pixels <= 0) return nullptr;
  // Memory guard: full-size decode above 60 MP is refused; caller should
  // retry with halfSize = true.
  if (!halfSize && pixels > 60LL * 1000 * 1000) return nullptr;

  auto& params = raw.imgdata.params;
  params.half_size = halfSize ? 1 : 0;
  params.output_color = 1;  // sRGB
  params.output_bps = 8;
  params.output_tiff = 0;
  params.user_flip = -1;  // honour camera orientation
  params.use_fuji_rotate = 1;
  params.no_auto_bright = 1;  // exposure must be exactly bright = 2^EV
  params.bright = std::pow(2.0f, clampf(exposureEV, -6.0f, 6.0f));
  params.highlight = highlightRecovery ? 2 : 0;  // 2 = blend, 0 = clip
  params.user_qual = (quality >= 1) ? 3 : 0;     // 3 = AHD, 0 = linear
  params.fbdd_noiserd = (quality >= 1) ? 1 : 0;  // light FBDD, Bayer only

  if (tempK <= 0.0f && tint == 0.0f) {
    params.use_camera_wb = 1;  // falls back to auto WB inside LibRaw if
    params.use_auto_wb = 0;    // the file carries no camera WB
    params.user_mul[0] = 0.0f;
  } else if (tempK <= 0.0f && !camMulValid(raw)) {
    // Tint-only request but no camera WB to anchor to: auto WB, tint lost.
    params.use_camera_wb = 0;
    params.use_auto_wb = 1;
    params.user_mul[0] = 0.0f;
  } else {
    params.use_camera_wb = 0;
    params.use_auto_wb = 0;
    setUserMul(raw, tempK, tint);
  }

  if (raw.unpack() != LIBRAW_SUCCESS) return nullptr;
  if (raw.dcraw_process() != LIBRAW_SUCCESS) return nullptr;

  int err = 0;
  libraw_processed_image_t* img = raw.dcraw_make_mem_image(&err);
  if (!img) return nullptr;

  jbyteArray result = nullptr;
  if (img->type == LIBRAW_IMAGE_BITMAP && img->colors == 3 &&
      img->bits == 8 && img->width > 0 && img->height > 0) {
    const size_t rgbLen =
        static_cast<size_t>(img->width) * img->height * 3u;
    if (rgbLen <= img->data_size && rgbLen + 8 <= 0x7fffffffu) {
      result = env->NewByteArray(static_cast<jsize>(rgbLen + 8));
      if (result) {
        unsigned char header[8];
        uint32_t w = img->width, h = img->height;
        header[0] = static_cast<unsigned char>(w >> 24);
        header[1] = static_cast<unsigned char>(w >> 16);
        header[2] = static_cast<unsigned char>(w >> 8);
        header[3] = static_cast<unsigned char>(w);
        header[4] = static_cast<unsigned char>(h >> 24);
        header[5] = static_cast<unsigned char>(h >> 16);
        header[6] = static_cast<unsigned char>(h >> 8);
        header[7] = static_cast<unsigned char>(h);
        env->SetByteArrayRegion(result, 0, 8,
                                reinterpret_cast<const jbyte*>(header));
        env->SetByteArrayRegion(
            result, 8, static_cast<jsize>(rgbLen),
            reinterpret_cast<const jbyte*>(img->data));
      }
    }
  }
  LibRaw::dcraw_clear_mem(img);
  return result;
}

// ---------------------------------------------------------------- thumbnail
// Embedded preview JPEG bytes exactly as stored in the RAW file, or null
// when the file has no JPEG preview (bitmap-only previews return null).

JNIEXPORT jbyteArray JNICALL
Java_com_bishalaryal_lumagallery_data_RawNative_nativeThumbnail(
    JNIEnv* env, jobject /*thiz*/, jstring path) {
  JString p(env, path);
  if (!p.ok()) return nullptr;

  LibRaw raw;
  if (raw.open_file(p.chars) != LIBRAW_SUCCESS) return nullptr;
  if (raw.unpack_thumb() != LIBRAW_SUCCESS) return nullptr;

  int err = 0;
  libraw_processed_image_t* thumb = raw.dcraw_make_mem_thumb(&err);
  if (!thumb) return nullptr;

  jbyteArray result = nullptr;
  if (thumb->type == LIBRAW_IMAGE_JPEG && thumb->data_size > 0) {
    result = toByteArray(env, thumb->data, thumb->data_size);
  }
  LibRaw::dcraw_clear_mem(thumb);
  return result;
}

}  // extern "C"
