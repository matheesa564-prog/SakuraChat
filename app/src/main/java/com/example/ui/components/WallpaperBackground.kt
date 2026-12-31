package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.data.AppWallpaper
import com.example.ui.theme.LocalSakuraColors

@Composable
fun AnimeWallpaperBackground(
    wallpaperId: String,
    dimAlpha: Float = 0.42f,
    petalsEnabled: Boolean = true,
    petalCount: Int = 14,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val wallpaper = AppWallpaper.fromId(wallpaperId)
    val extended = LocalSakuraColors.current
    val previewPainter = if (LocalInspectionMode.current && wallpaper.drawableRes != null) {
        painterResource(wallpaper.drawableRes)
    } else null

    Box(modifier = modifier.fillMaxSize()) {
        when {
            wallpaper.drawableRes != null -> {
                AsyncImage(
                    model = wallpaper.drawableRes,
                    contentDescription = wallpaper.label,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (extended.isDark) Color(0xFF0A0714).copy(alpha = dimAlpha)
                            else Color(0xFFFFF5FA).copy(alpha = (dimAlpha * 0.65f).coerceAtLeast(0.28f))
                        )
                )
            }
            wallpaper == AppWallpaper.GRADIENT_VELVET -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (extended.isDark) {
                                Brush.verticalGradient(
                                    listOf(Color(0xFF1F1135), Color(0xFF311642), Color(0xFF11182F))
                                )
                            } else {
                                Brush.verticalGradient(
                                    listOf(Color(0xFFFFE5F0), Color(0xFFF3E4FF), Color(0xFFDDF5FF))
                                )
                            }
                        )
                )
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (extended.isDark) Color(0xFF0E0B1A) else Color(0xFFFFF8FB)
                        )
                )
            }
        }
        if (petalsEnabled) {
            FloatingSakuraPetals(petalCount = petalCount)
        }
        content()
    }
}
