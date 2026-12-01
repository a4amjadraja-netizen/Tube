package com.drivedeck.tubedeck.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import android.app.ActivityManager
import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.Shapes
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.drivedeck.tubedeck.player.DevicePerformancePolicy
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.background
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import com.drivedeck.tubedeck.ui.components.isTvLikeNavigationDevice
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.core.view.WindowCompat

@Composable
fun TubeDeckTheme(
    fontScale: Float = 1.0f,
    accentArgb: Long = 0xFF00D2FFL,
    backgroundArgb: Long = 0xFF080B11L,
    textArgb: Long = 0xFFFFFFFFL,
    appearancePreset: String = "Glass Midnight",
    appearanceMode: String = "Preset", themeDensity: String = "Theme", themeRadiusDp: Int = -1,
    performance: String = "Auto", motion: Boolean = true, ambient: Boolean = true,
    lowResource: Boolean = false, car: Boolean = false,
    thumbnailRatio: String = "Theme", sidebar: String = "Remember", haptics: Boolean = true,
    sceneMotion: DeckSceneMotion? = null,
    interfaceMode: String = "Standard", novaIntensity: String = "Balanced",
    novaAccentArgb: Long = 0xFFCBF56BL, novaBackgroundArgb: Long = 0xFF111713L,
    axisIntensity: String = "Balanced", axisAccentArgb: Long = 0xFFFFBE55L, axisBackgroundArgb: Long = 0xFF101820L,
    auraIntensity: String = "Balanced", auraAccentArgb: Long = 0xFFE4B7D7L, auraBackgroundArgb: Long = 0xFF17121CL,
    content: @Composable () -> Unit
) {
    val nova = interfaceMode == "NOVA"
    val independent = interfaceMode == "AXIS" || interfaceMode == "AURA"
    val customInterface = nova || independent
    val independentIntensity = if(interfaceMode=="AXIS") axisIntensity else auraIntensity
    val novaLayout = NovaPolicy.layout(novaIntensity)
    val profile = if (nova) DeckThemeCatalog.nova.copy(accentArgb=novaAccentArgb,backgroundArgb=novaBackgroundArgb,cornerRadiusDp=novaLayout.radius,contentGapDp=novaLayout.gap,navigationHeightDp=novaLayout.dockHeight,navigationRailWidthDp=novaLayout.railWidth) else if(independent) IndependentInterfaces.profile(interfaceMode,independentIntensity,if(interfaceMode=="AXIS")axisAccentArgb else auraAccentArgb,if(interfaceMode=="AXIS")axisBackgroundArgb else auraBackgroundArgb) else DeckVisualPolicy.profile(DeckThemeCatalog.get(appearancePreset), themeDensity, themeRadiusDp)
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val lowRam = remember(context) { DevicePerformancePolicy.detect(context) }
    val constrained = lowRam || car || lowResource
    val effectivePerformance = if (nova) NovaPolicy.performance(novaIntensity, constrained) else if(independent) IndependentInterfaces.effects(interfaceMode,independentIntensity,constrained) else performance
    val visuals = DeckVisualPolicy.visuals(effectivePerformance, lowRam, car || profile.surfaceStyle == DeckSurfaceStyle.AUTOMOTIVE, constrained, motion, ambient).copy(thumbnailRatio = if(customInterface) "Theme" else thumbnailRatio, sidebar = sidebar, haptics = haptics && !constrained)
    val forcedDark = if (customInterface) null else when (appearanceMode) { "System" -> systemDark; "Dark" -> true; "Light" -> false; else -> null }
    val selectedBg = when (forcedDark) {
        true -> if (profile.surfaceStyle == DeckSurfaceStyle.OLED) 0xFF000000L else if (Color(profile.backgroundArgb.toInt()).luminance() < .5f) profile.backgroundArgb else if (profile.name.startsWith("YouTube")) 0xFF0F0F0FL else 0xFF151321L
        false -> if (Color(profile.backgroundArgb.toInt()).luminance() >= .5f) profile.backgroundArgb else if (profile.name.startsWith("YouTube")) 0xFFFFFFFFL else 0xFFF7F6FBL
        null -> if(customInterface) profile.backgroundArgb else backgroundArgb
    }
    // Living-room displays need readable text at a distance; leave phones/cars alone.
    val tvInputMode = isTvLikeNavigationDevice(LocalContext.current)
    val desktopReadableScale = if (profile.name == "YouTube Desktop") 0.96f else 1.0f
    val boundedFontScale = (fontScale.coerceIn(0.95f, 1.45f) *
        (if (tvInputMode) 1.18f else 1.0f) * desktopReadableScale)
        .coerceAtMost(1.60f)
    val dynamicAccent = if (profile.surfaceStyle == DeckSurfaceStyle.EXPRESSIVE &&
        android.os.Build.VERSION.SDK_INT >= 31 && appearanceMode == "System" && accentArgb == profile.accentArgb) {
        (if (systemDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)).primary.toArgb().toLong() and 0xFFFFFFFFL
    } else if(customInterface) profile.accentArgb else accentArgb
    TubeDeckRuntimeStyle.apply(
        backgroundArgb = selectedBg,
        accentArgb = dynamicAccent,
        textArgb = if (customInterface) profile.textArgb else if (forcedDark == null) textArgb else if (forcedDark) 0xFFF4F4F4L else 0xFF171717L,
        surfaceStyle = profile.surfaceStyle
    )

    val background = TubeDeckBackground
    val accent = TubeDeckAccentCyan
    val primaryText = TubeDeckTextPrimary
    val darkBackground = background.luminance() < 0.50f
    val onAccent = bestReadableText(accent)

    val scheme = if (darkBackground) {
        darkColorScheme(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = TubeDeckSurfaceVariant,
        onPrimaryContainer = primaryText,
        secondary = TubeDeckAccentMint,
        onSecondary = bestReadableText(TubeDeckAccentMint),
        secondaryContainer = TubeDeckSurfaceVariant,
        onSecondaryContainer = primaryText,
        tertiary = TubeDeckAccentAmber,
        onTertiary = bestReadableText(TubeDeckAccentAmber),
        background = background,
        onBackground = primaryText,
        surface = TubeDeckSurface,
        onSurface = primaryText,
        surfaceVariant = TubeDeckSurfaceVariant,
        onSurfaceVariant = TubeDeckTextSecondary,
        outline = TubeDeckBorder,
        error = TubeDeckError,
        onError = bestReadableText(TubeDeckError)
        )
    } else {
        lightColorScheme(
        primary = accent,
        onPrimary = onAccent,
        primaryContainer = TubeDeckSurfaceVariant,
        onPrimaryContainer = primaryText,
        secondary = TubeDeckAccentMint,
        onSecondary = bestReadableText(TubeDeckAccentMint),
        secondaryContainer = TubeDeckSurfaceVariant,
        onSecondaryContainer = primaryText,
        tertiary = TubeDeckAccentAmber,
        onTertiary = bestReadableText(TubeDeckAccentAmber),
        background = background,
        onBackground = primaryText,
        surface = TubeDeckSurface,
        onSurface = primaryText,
        surfaceVariant = TubeDeckSurfaceVariant,
        onSurfaceVariant = TubeDeckTextSecondary,
        outline = TubeDeckBorder,
        error = TubeDeckError,
        onError = bestReadableText(TubeDeckError)
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = background.toArgb()
                window.navigationBarColor = background.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkBackground
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkBackground
            }
        }
    }

    val baseDensity = LocalDensity.current
    val family = profile.fontFamily
    val typeRatio = when (profile.homeLayout) {
        DeckHomeLayout.TEXT_FIRST, DeckHomeLayout.DESKTOP_GRID -> 0.90f
        DeckHomeLayout.TV_SHELVES, DeckHomeLayout.FOCUS_SPOTLIGHT -> 1.08f
        else -> 1f
    }
    val typography = Typography(
        displayLarge = TextStyle(fontFamily = family, fontSize = (42 * typeRatio).sp, fontWeight = FontWeight.Bold),
        headlineMedium = TextStyle(fontFamily = family, fontSize = (25 * typeRatio).sp, fontWeight = FontWeight.SemiBold),
        titleLarge = TextStyle(fontFamily = family, fontSize = (23 * typeRatio).sp, fontWeight = FontWeight.Bold),
        titleMedium = TextStyle(fontFamily = family, fontSize = (18 * typeRatio).sp, fontWeight = FontWeight.SemiBold),
        bodyLarge = TextStyle(fontFamily = family, fontSize = (17 * typeRatio).sp),
        bodyMedium = TextStyle(fontFamily = family, fontSize = (15 * typeRatio).sp, lineHeight = (21 * typeRatio).sp),
        bodySmall = TextStyle(fontFamily = family, fontSize = (14 * typeRatio).sp),
        labelMedium = TextStyle(fontFamily = family, fontSize = (14 * typeRatio).sp, fontWeight = FontWeight.SemiBold)
    )
    val radius = profile.cornerRadiusDp.dp
    val shapes = Shapes(
        extraSmall = RoundedCornerShape(radius / 3),
        small = RoundedCornerShape(radius / 2),
        medium = RoundedCornerShape(radius),
        large = RoundedCornerShape(radius * 1.4f),
        extraLarge = RoundedCornerShape(radius * 1.8f)
    )
    CompositionLocalProvider(
        LocalDeckThemeProfile provides profile,
        LocalIndependentIntensity provides independentIntensity,
        LocalDeckVisuals provides visuals,
        LocalNovaDesign provides NovaDesign(novaPalette(novaAccentArgb,novaBackgroundArgb),novaLayout,effectivePerformance),
        LocalDeckSceneMotion provides sceneMotion,
        LocalDensity provides Density(
            density = baseDensity.density,
            fontScale = baseDensity.fontScale * boundedFontScale
        )
    ) {
        MaterialTheme(colorScheme = scheme, typography = typography, shapes = shapes) {
            ProvideTextStyle(typography.bodyMedium) {
                // Keep the original content composition alive: animate the palette layer, not the player.
                val tint by animateColorAsState(background, animationSpec = if (visuals.motion) tween(240) else snap(), label = "theme background")
                Box(Modifier.fillMaxSize().background(tint)) { content(); DeckSceneOverlays(sceneMotion) }
            }
        }
    }
}
