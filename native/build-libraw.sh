#!/usr/bin/env bash
# build-libraw.sh — cross-compile LibRaw (static) + JNI wrapper into
# app/src/main/jniLibs/arm64-v8a/liblumaraw.so for Luma Gallery.
#
# LibRaw source is NOT vendored in this repo (see NOTICE). This script
# downloads it (and the Android NDK, if missing) into a tools directory
# outside the repo and statically links it into liblumaraw.so.
#
# Environment overrides:
#   LUMA_TOOLS_DIR   tools/download dir   (default: ~/workspace/tools)
#   ANDROID_NDK_HOME existing NDK r26/r27 (default: $LUMA_TOOLS_DIR/android-ndk-r27c)
#   LIBRAW_SRC       existing LibRaw tree (default: $LUMA_TOOLS_DIR/libraw-src)
#   LIBRAW_VERSION   LibRaw release tag   (default: 0.21.2)
#   API_LEVEL        min Android API      (default: 26)
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
TOOLS_DIR="${LUMA_TOOLS_DIR:-$HOME/workspace/tools}"
LIBRAW_VERSION="${LIBRAW_VERSION:-0.21.2}"
API_LEVEL="${API_LEVEL:-26}"
NDK_DIR="${ANDROID_NDK_HOME:-$TOOLS_DIR/android-ndk-r27c}"
LIBRAW_SRC="${LIBRAW_SRC:-$TOOLS_DIR/libraw-src}"
BUILD_DIR="$TOOLS_DIR/libraw-build-arm64"
OUT_SO="$REPO_DIR/app/src/main/jniLibs/arm64-v8a/liblumaraw.so"

mkdir -p "$TOOLS_DIR/dl" "$BUILD_DIR/obj" "$(dirname "$OUT_SO")"

# ------------------------------------------------------------------ downloads
if [ ! -x "$NDK_DIR/toolchains/llvm/prebuilt/linux-x86_64/bin/clang++" ]; then
  echo ">> Downloading Android NDK r27c ..."
  curl -fL --retry 3 -o "$TOOLS_DIR/dl/android-ndk-r27c-linux.zip" \
    https://dl.google.com/android/repository/android-ndk-r27c-linux.zip
  unzip -q -o "$TOOLS_DIR/dl/android-ndk-r27c-linux.zip" -d "$TOOLS_DIR"
fi

if [ ! -f "$LIBRAW_SRC/libraw/libraw.h" ]; then
  echo ">> Downloading LibRaw $LIBRAW_VERSION ..."
  curl -fL --retry 3 -o "$TOOLS_DIR/dl/LibRaw-$LIBRAW_VERSION.tar.gz" \
    "https://github.com/LibRaw/LibRaw/archive/refs/tags/$LIBRAW_VERSION.tar.gz"
  rm -rf "$LIBRAW_SRC"
  mkdir -p "$LIBRAW_SRC"
  tar xzf "$TOOLS_DIR/dl/LibRaw-$LIBRAW_VERSION.tar.gz" \
    -C "$LIBRAW_SRC" --strip-components=1
fi

# ------------------------------------------------------------------ toolchain
TOOLCHAIN="$NDK_DIR/toolchains/llvm/prebuilt/linux-x86_64"
CXX="$TOOLCHAIN/bin/aarch64-linux-android${API_LEVEL}-clang++"
STRIP="$TOOLCHAIN/bin/llvm-strip"
READELF="$TOOLCHAIN/bin/llvm-readelf"
NM="$TOOLCHAIN/bin/llvm-nm"
[ -x "$CXX" ] || { echo "ERROR: $CXX not found" >&2; exit 1; }
echo ">> NDK:    $NDK_DIR"
echo ">> LibRaw: $LIBRAW_SRC ($LIBRAW_VERSION)"
"$CXX" --version | head -1

# USE_ZLIB: Android ships libz; enables deflate-compressed (FP) DNG.
# No USE_JPEG: the NDK sysroot has no libjpeg, so lossy-JPEG DNG and
# Kodak JPEG-compressed RAW cannot be decoded (embedded JPEG preview
# extraction in nativeThumbnail is unaffected — it copies stored bytes).
# No RawSpeed/DNG-SDK/LCMS/Jasper: not bundled, LibRaw's own decoders used.
CXXFLAGS=(
  -O3 -fPIC -std=gnu++17
  -ffunction-sections -fdata-sections
  -fvisibility=hidden
  -DUSE_ZLIB
  -I"$LIBRAW_SRC"
)

# ------------------------------------------------------------- compile LibRaw
export CXX BUILD_DIR LIBRAW_SRC
export CXXFLAGS_STR="${CXXFLAGS[*]}"
echo ">> Compiling LibRaw sources ..."
# *_ph.cpp are placeholder stubs duplicating real implementations; the
# upstream Makefile.devel object list excludes them, and so do we.
find "$BUILD_DIR/obj" -name '*_ph.cpp.o' -delete
find "$LIBRAW_SRC/src" -name '*.cpp' ! -name '*_ph.cpp' -print0 |
  xargs -0 -P "$(nproc)" -I{} sh -c '
    src="$1"
    obj="$BUILD_DIR/obj/$(echo "${src#$LIBRAW_SRC/}" | tr "/" "_").o"
    if [ ! -f "$obj" ] || [ "$src" -nt "$obj" ]; then
      # shellcheck disable=SC2086
      "$CXX" $CXXFLAGS_STR -w -c "$src" -o "$obj" || exit 1
    fi
  ' _ {}

echo ">> Compiling JNI wrapper ..."
# shellcheck disable=SC2086
"$CXX" "${CXXFLAGS[@]}" -Wall -Wextra \
  -c "$SCRIPT_DIR/lumaraw_jni.cpp" -o "$BUILD_DIR/lumaraw_jni.o"

# ----------------------------------------------------------------------- link
echo ">> Linking $OUT_SO ..."
# Export only the JNI entry points; LibRaw symbols stay local.
cat > "$BUILD_DIR/liblumaraw.map" <<'EOF'
{
  global:
    Java_*;
  local:
    *;
};
EOF
# shellcheck disable=SC2046
"$CXX" -shared \
  -o "$OUT_SO" \
  "$BUILD_DIR/lumaraw_jni.o" \
  $(find "$BUILD_DIR/obj" -name '*.o' | sort) \
  -static-libstdc++ \
  -Wl,--gc-sections \
  -Wl,--version-script="$BUILD_DIR/liblumaraw.map" \
  -Wl,-z,max-page-size=16384 \
  -Wl,-soname,liblumaraw.so \
  -lz -lm

"$STRIP" --strip-unneeded "$OUT_SO"

# --------------------------------------------------------------------- verify
echo ">> Verifying ..."
"$READELF" -h "$OUT_SO" | grep -E 'Class:|Machine:'
echo "-- dynamic dependencies:"
"$READELF" -d "$OUT_SO" | grep NEEDED || true
echo "-- exported JNI symbols:"
"$NM" -D --defined-only "$OUT_SO" | grep ' Java_' || {
  echo "ERROR: no JNI symbols exported" >&2; exit 1; }
ls -lh "$OUT_SO"
echo ">> Done: $OUT_SO"
