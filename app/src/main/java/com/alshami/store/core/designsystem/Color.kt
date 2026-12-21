package com.alshami.store.core.designsystem

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// الألوان الرئيسية لهوية الشامي ستور
val AlShamiTeal = Color(0xFF1F7F80)
val AlShamiTealDark = Color(0xFF0F3F40)
val AlShamiTealLight = Color(0xFFEAF4F4)
val AlShamiGold = Color(0xFFC9A96A)
val AlShamiGoldLight = Color(0xFFF8F3E9)
val AlShamiWine = Color(0xFF7A2E3F)
val AlShamiWineLight = Color(0xFFFDF2F4)

// خلفيات وأسطح
val AlShamiBgLight = Color(0xFFFAF6EE)
val AlShamiSurfaceLight = Color(0xFFFFFFFF)
val AlShamiBgDark = Color(0xFF0F1A1B)
val AlShamiSurfaceDark = Color(0xFF182627)

// نصوص
val TextPrimaryLight = Color(0xFF1A1A1A)
val TextSecondaryLight = Color(0xFF6B7280)
val TextPrimaryDark = Color(0xFFFFFFFF)
val TextSecondaryDark = Color(0xFFA0AEC0)

// خطوط وفاصلات
val BorderLight = Color(0xFFE5E7EB)
val BorderDark = Color(0xFF2D3748)

// نظام الألوان للوضع النهاري (Light)
val LightColorScheme = lightColorScheme(
    primary = AlShamiTeal,
    onPrimary = Color.White,
    primaryContainer = AlShamiTealLight,
    onPrimaryContainer = AlShamiTealDark,
    secondary = AlShamiGold,
    onSecondary = Color.White,
    secondaryContainer = AlShamiGoldLight,
    onSecondaryContainer = Color(0xFF5A4418),
    tertiary = AlShamiWine,
    onTertiary = Color.White,
    background = AlShamiBgLight,
    onBackground = TextPrimaryLight,
    surface = AlShamiSurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = Color(0xFFF3EFE6),
    onSurfaceVariant = TextSecondaryLight,
    outline = BorderLight
)

// نظام الألوان للوضع الليلي (Dark)
val DarkColorScheme = darkColorScheme(
    primary = AlShamiTeal,
    onPrimary = Color.White,
    primaryContainer = AlShamiTealDark,
    onPrimaryContainer = AlShamiTealLight,
    secondary = AlShamiGold,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF3D2F14),
    onSecondaryContainer = AlShamiGoldLight,
    tertiary = AlShamiWine,
    onTertiary = Color.White,
    background = AlShamiBgDark,
    onBackground = TextPrimaryDark,
    surface = AlShamiSurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = Color(0xFF233233),
    onSurfaceVariant = TextSecondaryDark,
    outline = BorderDark
)
