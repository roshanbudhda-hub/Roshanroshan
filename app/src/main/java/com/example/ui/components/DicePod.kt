package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.PlayerColor
import com.example.ui.theme.BrassGold
import com.example.ui.theme.IvoryBoard
import com.example.ui.theme.IvoryTileAlt
import com.example.ui.theme.darkColor
import com.example.ui.theme.primaryColor

@Composable
fun DicePod(
    value: Int,
    activeColor: PlayerColor,
    isRolling: Boolean,
    canRoll: Boolean,
    onRollClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 68.dp
) {
    val scale by animateFloatAsState(
        targetValue = when {
            isRolling -> 1.14f
            canRoll -> 1.04f
            else -> 0.96f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "diceScale"
    )

    val rotation by animateFloatAsState(
        targetValue = if (isRolling) (value * 45f) else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "diceRotation"
    )

    val shape = RoundedCornerShape(18.dp)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                rotationZ = rotation
            }
            .shadow(elevation = if (canRoll) 12.dp else 4.dp, shape = shape)
            .clip(shape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(IvoryBoard, IvoryTileAlt)
                )
            )
            .border(
                width = if (canRoll) 3.dp else 1.5.dp,
                color = if (canRoll) BrassGold else activeColor.primaryColor().copy(alpha = 0.55f),
                shape = shape
            )
            .clickable(
                enabled = canRoll,
                role = Role.Button,
                onClick = onRollClick
            )
            .testTag("dice_roll_button")
            .semantics {
                contentDescription = if (canRoll) {
                    "Roll dice for ${activeColor.displayName}, current face $value"
                } else {
                    "Dice showing $value"
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.72f)) {
            val pipColor = if (value == 6) activeColor.darkColor() else Color(0xFF1D2233)
            val r = this.size.minDimension * 0.115f
            val w = this.size.width
            val h = this.size.height

            val positions = when (value) {
                1 -> listOf(Offset(w * 0.5f, h * 0.5f))
                2 -> listOf(Offset(w * 0.25f, h * 0.25f), Offset(w * 0.75f, h * 0.75f))
                3 -> listOf(
                    Offset(w * 0.23f, h * 0.23f),
                    Offset(w * 0.5f, h * 0.5f),
                    Offset(w * 0.77f, h * 0.77f)
                )
                4 -> listOf(
                    Offset(w * 0.25f, h * 0.25f),
                    Offset(w * 0.75f, h * 0.25f),
                    Offset(w * 0.25f, h * 0.75f),
                    Offset(w * 0.75f, h * 0.75f)
                )
                5 -> listOf(
                    Offset(w * 0.23f, h * 0.23f),
                    Offset(w * 0.77f, h * 0.23f),
                    Offset(w * 0.5f, h * 0.5f),
                    Offset(w * 0.23f, h * 0.77f),
                    Offset(w * 0.77f, h * 0.77f)
                )
                else -> listOf(
                    Offset(w * 0.25f, h * 0.22f),
                    Offset(w * 0.75f, h * 0.22f),
                    Offset(w * 0.25f, h * 0.50f),
                    Offset(w * 0.75f, h * 0.50f),
                    Offset(w * 0.25f, h * 0.78f),
                    Offset(w * 0.75f, h * 0.78f)
                )
            }

            for (pos in positions) {
                drawCircle(
                    color = pipColor,
                    radius = if (value == 1) r * 1.25f else r,
                    center = pos
                )
            }
        }
    }
}
