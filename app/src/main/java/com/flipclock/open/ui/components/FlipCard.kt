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
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun FlipCard(
    value: String,
    modifier: Modifier = Modifier,
    cardColor: Color = Color(0xFF18181A),
    digitColor: Color = Color(0xFFEBEBEB),
    hingeColor: Color = Color.Black,
    showFlaps: Boolean = true,
    cornerBadge: String? = null,
    cornerRadius: Dp = 20.dp,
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

    val effectiveCardColor = if (showFlaps) cardColor else Color.Transparent

    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(effectiveCardColor)
    ) {
        val density = LocalDensity.current
        val fontSize = with(density) { (minOf(maxWidth, maxHeight) * 0.62f).toSp() }
        val angle = rotation.value
        val cameraDist = 14f * density.density

        // 1. Static top half: shows NEW value
        HalfCard(
            text = currentValue,
            isTop = true,
            fontSize = fontSize,
            cardColor = effectiveCardColor,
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
            fontSize = fontSize,
            cardColor = effectiveCardColor,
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
                    fontSize = fontSize,
                    cardColor = effectiveCardColor,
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
                    fontSize = fontSize,
                    cardColor = effectiveCardColor,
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
        if (showFlaps) {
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
    fontSize: TextUnit,
    cardColor: Color,
    digitColor: Color,
    cornerBadge: String?,
    modifier: Modifier = Modifier
) {
    val gradient = if (isTop) {
        Brush.verticalGradient(listOf(cardColor.copy(alpha = 0.96f), cardColor))
    } else {
        Brush.verticalGradient(listOf(cardColor.copy(alpha = 0.88f), cardColor))
    }

    Box(
        modifier = modifier
            .background(gradient)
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
                fontSize = fontSize,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false
            )
        }

        if (isTop && !cornerBadge.isNullOrBlank()) {
            Text(
                text = cornerBadge,
                color = digitColor.copy(alpha = 0.72f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 12.dp, top = 10.dp)
            )
        }
    }
}
