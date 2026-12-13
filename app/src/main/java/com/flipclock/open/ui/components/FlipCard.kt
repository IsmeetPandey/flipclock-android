package com.flipclock.open.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipclock.open.model.ClockLayoutCalculator
import com.flipclock.open.model.FlipCardMetrics

fun clockDigitTextStyle(
    fontSize: TextUnit,
    digitFontDp: Float,
    density: Density,
    hollowFont: Boolean,
    outlineWidthDp: Float,
    fontWeight: FontWeight = if (hollowFont) FontWeight.Bold else FontWeight.Light
): TextStyle {
    val strokeWidthPx = with(density) {
        minOf(outlineWidthDp.coerceIn(1f, 8f).dp.toPx(), digitFontDp.dp.toPx() * 0.085f)
    }
    return TextStyle(
        fontSize = fontSize,
        fontWeight = fontWeight,
        fontFamily = FontFamily.SansSerif,
        fontFeatureSettings = "tnum",
        textAlign = TextAlign.Center,
        drawStyle = if (hollowFont) {
            Stroke(
                width = strokeWidthPx,
                join = StrokeJoin.Round,
                cap = StrokeCap.Round
            )
        } else {
            Fill
        }
    )
}

@Composable
fun FlipCard(
    value: String,
    modifier: Modifier = Modifier,
    cardColor: Color = Color(0xFF18181A),
    backdropColor: Color = Color.Black,
    digitColor: Color = Color(0xFFEBEBEB),
    hingeColor: Color = Color.Black,
    showFlaps: Boolean = true,
    showCardBackground: Boolean = true,
    hollowFont: Boolean = false,
    outlineWidthDp: Float = 3.0f,
    cornerPaddingDp: Float = 12f,
    cornerBadge: String? = null,
    cornerRadius: Dp = 16.dp,
    onFlip: (() -> Unit)? = null
) {
    var previousValue by remember { mutableStateOf(value) }
    var currentValue by remember { mutableStateOf(value) }
    val rotation = remember { Animatable(180f) }

    LaunchedEffect(value) {
        if (value != currentValue) {
            previousValue = currentValue
            currentValue = value
            onFlip?.invoke()
            rotation.snapTo(0f)
            rotation.animateTo(
                targetValue = 180f,
                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
            )
        }
    }

    val angle = rotation.value
    val isFlipping = angle < 180f
    val showSurface = showCardBackground
    val showHinge = showCardBackground && showFlaps
    val effectiveRadiusDp = if (showSurface) cornerRadius.value else 0f
    val effectiveCardColor = when {
        showSurface -> cardColor
        isFlipping -> backdropColor
        else -> Color.Transparent
    }

    BoxWithConstraints(
        modifier = modifier
            .let {
                if (effectiveRadiusDp > 0.5f) {
                    it.clip(RoundedCornerShape(effectiveRadiusDp.dp))
                } else {
                    it
                }
            }
            .background(effectiveCardColor)
    ) {
        val density = LocalDensity.current
        val metrics = ClockLayoutCalculator.computeCardMetrics(
            cardWidthDp = maxWidth.value,
            cardHeightDp = maxHeight.value,
            digitCount = maxOf(previousValue.length, currentValue.length).coerceAtLeast(2),
            cornerRadiusDp = effectiveRadiusDp,
            cornerPaddingDp = cornerPaddingDp,
            outlineWidthDp = outlineWidthDp,
            hollowFont = hollowFont,
            hasCornerBadge = !cornerBadge.isNullOrBlank()
        )
        val fontSize = with(density) { metrics.digitFontDp.dp.toSp() }
        val badgeFontSize = with(density) { metrics.badgeFontSp.dp.toSp() }
        val digitStyle = clockDigitTextStyle(
            fontSize = fontSize,
            digitFontDp = metrics.digitFontDp,
            density = density,
            hollowFont = hollowFont,
            outlineWidthDp = outlineWidthDp,
            fontWeight = FontWeight.Bold
        )
        val cameraDist = 14f * density.density

        // 1. Static top half: shows NEW value
        HalfCard(
            text = currentValue,
            isTop = true,
            digitStyle = digitStyle,
            badgeFontSize = badgeFontSize,
            metrics = metrics,
            cardColor = effectiveCardColor,
            useShading = showHinge,
            digitColor = digitColor,
            cornerBadge = cornerBadge,
            modifier = Modifier
                .fillMaxWidth()
                .height(maxHeight / 2)
                .align(Alignment.TopCenter)
        )

        // 2. Static bottom half: shows OLD value while top flap falls, then NEW value
        HalfCard(
            text = if (angle < 90f) previousValue else currentValue,
            isTop = false,
            digitStyle = digitStyle,
            badgeFontSize = badgeFontSize,
            metrics = metrics,
            cardColor = effectiveCardColor,
            useShading = showHinge,
            digitColor = digitColor,
            cornerBadge = null,
            modifier = Modifier
                .fillMaxWidth()
                .height(maxHeight / 2)
                .align(Alignment.BottomCenter)
        )

        // 3. Animated folding flap
        if (angle < 180f) {
            if (angle <= 90f) {
                HalfCard(
                    text = previousValue,
                    isTop = true,
                    digitStyle = digitStyle,
                    badgeFontSize = badgeFontSize,
                    metrics = metrics,
                    cardColor = effectiveCardColor,
                    useShading = showHinge,
                    digitColor = digitColor,
                    cornerBadge = cornerBadge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(maxHeight / 2)
                        .align(Alignment.TopCenter)
                        .graphicsLayer {
                            rotationX = -angle
                            transformOrigin = TransformOrigin(0.5f, 1f)
                            cameraDistance = cameraDist
                        }
                )
            } else {
                HalfCard(
                    text = currentValue,
                    isTop = false,
                    digitStyle = digitStyle,
                    badgeFontSize = badgeFontSize,
                    metrics = metrics,
                    cardColor = effectiveCardColor,
                    useShading = showHinge,
                    digitColor = digitColor,
                    cornerBadge = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(maxHeight / 2)
                        .align(Alignment.BottomCenter)
                        .graphicsLayer {
                            rotationX = 180f - angle
                            transformOrigin = TransformOrigin(0.5f, 0f)
                            cameraDistance = cameraDist
                        }
                )
            }
        }

        // 4. Center horizontal split-flap hinge line
        if (showHinge) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .align(Alignment.Center)
                    .background(hingeColor)
            )
        }
    }
}

@Composable
private fun HalfCard(
    text: String,
    isTop: Boolean,
    digitStyle: TextStyle,
    badgeFontSize: TextUnit,
    metrics: FlipCardMetrics,
    cardColor: Color,
    useShading: Boolean,
    digitColor: Color,
    cornerBadge: String?,
    modifier: Modifier = Modifier
) {
    val backgroundModifier = if (useShading) {
        val gradient = if (isTop) {
            Brush.verticalGradient(listOf(cardColor.copy(alpha = 0.96f), cardColor))
        } else {
            Brush.verticalGradient(listOf(cardColor.copy(alpha = 0.88f), cardColor))
        }
        Modifier.background(gradient)
    } else {
        Modifier.background(cardColor)
    }

    Box(
        modifier = modifier
            .then(backgroundModifier)
            .clipToBounds()
    ) {
        // Place full-card text vertically shifted so only top or bottom half is visible
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleY = 1f
                    translationY = if (isTop) size.height / 2f else -size.height / 2f
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = digitColor,
                style = digitStyle,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.wrapContentSize(unbounded = true)
            )
        }

        if (isTop && !cornerBadge.isNullOrBlank()) {
            Text(
                text = cornerBadge,
                color = digitColor.copy(alpha = 0.72f),
                fontSize = badgeFontSize,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(
                        start = metrics.badgeStartPaddingDp.dp,
                        top = metrics.badgeTopPaddingDp.dp
                    )
            )
        }
    }
}
