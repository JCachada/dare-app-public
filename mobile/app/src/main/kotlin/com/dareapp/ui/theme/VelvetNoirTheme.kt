// ABOUTME: VelvetNoir dark theme system for Material 3 Compose
// ABOUTME: Luxurious dark design language with merlot accents and gold highlights
package com.dareapp.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// VelvetNoir Color Palette
object NoirColors {
    val Base = Color(0xFF0D0B0C) // Deep black base
    val Surface = Color(0xFF141214) // Dark surface
    val Surface2 = Color(0xFF1B181B) // Elevated surface
    val Text = Color(0xFFF0ECEC) // Light text
    val TextMuted = Color(0xFFC2B9BC) // Muted text
    val Accent = Color(0xFF6E2133) // Merlot accent
    val Gold = Color(0xFFBBA27D) // Gold highlights
    val Outline = Color(0xFF2A2427) // Subtle outline
    val Error = Color(0xFF7A1F2B) // Merlot error
    val Glow = Color(0x386E2133) // Merlot glow (22% alpha)

    // Status tints with satin finish
    val SuccessTint = Color(0x422F5E52) // Success satin tint (26% alpha)
    val SuccessFg = Color(0xFFCFE5DF) // Success foreground
    val WarningTint = Color(0x388A5A2B) // Warning satin tint (22% alpha)
    val WarningFg = Color(0xFFECDDCB) // Warning foreground
    val ErrorTint = Color(0x427A1F2B) // Error satin tint (26% alpha)
    val ErrorFg = Color(0xFFF0D2D7) // Error foreground
    val InfoTint = Color(0x3D2F3F63) // Info satin tint (24% alpha)
    val InfoFg = Color(0xFFD5DBE9) // Info foreground

    // Secondary component satin tints
    val SecondaryTint = Color(0x1A6E2133) // Merlot 10% alpha for secondary buttons
    val GoldTint = Color(0x1ABBA27D) // Gold 10% alpha for badges/chips

    // Border colors
    val BorderPrimary = Accent // Merlot for primary borders
    val BorderSecondary = Gold // Gold for secondary borders
    val BorderSubtle = Outline // Subtle outline for minimal borders
}

// Material 3 Color Scheme mapping
private val NoirColorScheme =
    darkColorScheme(
        primary = NoirColors.Accent, // Merlot for primary actions
        onPrimary = NoirColors.Base, // Dark text on primary
        secondary = NoirColors.Gold, // Gold for secondary accents
        onSecondary = NoirColors.Base, // Dark text on gold
        background = NoirColors.Base, // Deep black background
        surface = NoirColors.Surface, // Dark surface
        surfaceVariant = NoirColors.Surface2, // Elevated surface variant
        outline = NoirColors.Outline, // Subtle outline
        onSurface = NoirColors.Text, // Light text on surfaces
        onSurfaceVariant = NoirColors.TextMuted, // Muted text on surface variants
        error = NoirColors.Error, // Merlot error
        onError = NoirColors.Text, // Light text on error
    )

// Typography using Inter (fallback to system fonts)
// TODO: Add Space Grotesk and Inter font resources
private val InterFontFamily = FontFamily.Default
private val SpaceGroteskFontFamily = FontFamily.Default

private val NoirTypography =
    Typography(
        // Headlines use Space Grotesk (semibold)
        headlineLarge =
            TextStyle(
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 34.sp,
                letterSpacing = 0.sp,
            ),
        headlineMedium =
            TextStyle(
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 22.sp,
                letterSpacing = (-0.2).sp,
            ),
        titleLarge =
            TextStyle(
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 22.sp,
                letterSpacing = (-0.2).sp,
            ),
        titleMedium =
            TextStyle(
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                letterSpacing = 0.sp,
            ),
        titleSmall =
            TextStyle(
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                letterSpacing = 0.sp,
            ),
        // Body text uses Inter (medium weight)
        bodyLarge =
            TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                letterSpacing = 0.sp,
            ),
        bodyMedium =
            TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                letterSpacing = 0.sp,
            ),
        bodySmall =
            TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                letterSpacing = 0.sp,
            ),
        // Labels use Inter (medium weight)
        labelLarge =
            TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                letterSpacing = 0.sp,
            ),
        labelMedium =
            TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                letterSpacing = 0.sp,
            ),
        labelSmall =
            TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 10.sp,
                letterSpacing = 0.sp,
            ),
    )

// Shapes with VelvetNoir corner radii
private val NoirShapes =
    Shapes(
        extraSmall = RoundedCornerShape(12.dp), // S = 12dp
        small = RoundedCornerShape(14.dp), // M = 14dp
        medium = RoundedCornerShape(20.dp), // L = 20dp
        large = RoundedCornerShape(24.dp), // XL = 24dp
        extraLarge = RoundedCornerShape(24.dp), // XL = 24dp
    )

// Spacing and dimension tokens
object NoirDimens {
    // Spacing tokens
    val margin = 16.dp
    val gutter = 12.dp
    val cardPad = 16.dp
    val rowGap = 12.dp

    // Accessibility
    val hitArea = 48.dp

    // Icon sizes
    val iconHeader = 18.dp
    val iconChip = 14.dp
    val iconNav = 18.dp

    // Border widths
    val borderWidth = 1.dp
    val borderWidthFocus = 2.dp

    // Icon stroke weight (for vector icons)
    val iconStrokeWeight = 1.6f

    // Elevation values for feather shadows
    val elevationCard = 8.dp
    val elevationPopover = 6.dp
}

// Motion tokens for seductive pulse animation
object NoirMotion {
    const val PRESS_SCALE_MIN = 0.98f
    const val RING_SCALE_MAX = 1.15f
    const val DURATION_MS = 600L
    const val GLOW_ALPHA = 0.22f
    const val REDUCE_MOTION_FACTOR = 0.5f // 50% amplitude for accessibility
}

// Modifier extension for seductive pulse animation
@Composable
fun Modifier.seductivePulse(
    enabled: Boolean = true,
    reduceMotion: Boolean = false,
): Modifier {
    val scale = remember { Animatable(1f) }
    val interactionSource = remember { MutableInteractionSource() }

    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    scale.animateTo(
                        targetValue =
                            if (reduceMotion) {
                                1f - (1f - NoirMotion.PRESS_SCALE_MIN) * NoirMotion.REDUCE_MOTION_FACTOR
                            } else {
                                NoirMotion.PRESS_SCALE_MIN
                            },
                        animationSpec = tween(150),
                    )
                }
                is PressInteraction.Release, is PressInteraction.Cancel -> {
                    scale.animateTo(
                        targetValue = 1f,
                        animationSpec = tween((NoirMotion.DURATION_MS * 0.7).toInt()),
                    )
                }
            }
        }
    }

    return if (enabled) {
        this
            .scale(scale.value)
            .indication(interactionSource, null)
    } else {
        this
    }
}

@Composable
fun VelvetNoirTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NoirColorScheme,
        typography = NoirTypography,
        shapes = NoirShapes,
        content = content,
    )
}
