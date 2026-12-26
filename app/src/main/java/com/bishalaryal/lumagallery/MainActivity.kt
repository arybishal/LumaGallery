package com.bishalaryal.lumagallery

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.bishalaryal.lumagallery.data.Prefs
import com.bishalaryal.lumagallery.ui.elements.GlassConfig
import com.bishalaryal.lumagallery.ui.elements.LocalGlassConfig
import com.bishalaryal.lumagallery.ui.screens.GalleryApp
import com.bishalaryal.lumagallery.ui.theme.DesignTokens
import com.bishalaryal.lumagallery.ui.theme.LumaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = Prefs(this)
        setContent {
            val accent = DesignTokens.AccentOptions
                .getOrElse(prefs.accentIndex) { DesignTokens.AccentOptions[0] }.second
            val glassConfig = remember(prefs.glassEnabled, prefs.glassIntensity) {
                GlassConfig(enabled = prefs.glassEnabled, intensity = prefs.glassIntensity)
            }
            LumaTheme(themeMode = prefs.themeMode, accent = accent) {
                CompositionLocalProvider(LocalGlassConfig provides glassConfig) {
                    Surface(Modifier.fillMaxSize()) {
                        GalleryApp(prefs)
                    }
                }
            }
        }
    }
}
