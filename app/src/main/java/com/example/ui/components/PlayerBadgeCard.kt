package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.PlayerReaction
import com.example.model.PlayerState
import com.example.model.PlayerType
import com.example.ui.theme.BrassGold
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.MidnightElevated
import com.example.ui.theme.TextOnGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.primaryColor

@Composable
fun PlayerBadgeCard(
    player: PlayerState,
    isCurrentTurn: Boolean,
    reaction: PlayerReaction? = null,
    modifier: Modifier = Modifier
) {
    val borderColor by animateColorAsState(
        targetValue = if (isCurrentTurn) BrassGold else player.color.primaryColor().copy(alpha = 0.35f),
        label = "playerBorder"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isCurrentTurn) MidnightElevated else MidnightCard,
        label = "playerBg"
    )

    Box(modifier = modifier) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = if (isCurrentTurn) 2.dp else 1.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(16.dp)
                )
                .testTag("player_card_${player.color.name.lowercase()}"),
            shape = RoundedCornerShape(16.dp),
            color = bgColor,
            tonalElevation = if (isCurrentTurn) 6.dp else 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(player.color.primaryColor()),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (player.type == PlayerType.BOT) {
                                    Icons.Rounded.SmartToy
                                } else {
                                    Icons.Rounded.Person
                                },
                                contentDescription = if (player.type == PlayerType.BOT) "AI Bot" else "Human Player",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = player.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (player.finishRank != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = "Finished rank ${player.finishRank}",
                                tint = BrassGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "#${player.finishRank}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = BrassGold
                            )
                        }
                    } else if (isCurrentTurn) {
                        Text(
                            text = "TURN",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = BrassGold
                        )
                    }
                }

                // Dynamic Token Status Pips (2 in Quick Ludo, 4 in Classic)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    player.tokens.forEach { token ->
                        val pipColor = when {
                            token.isFinished -> BrassGold
                            token.isInYard -> TextSecondary.copy(alpha = 0.28f)
                            else -> player.color.primaryColor()
                        }
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(pipColor)
                                .border(
                                    width = 1.dp,
                                    color = if (token.isFinished) Color.White else player.color.primaryColor().copy(alpha = 0.6f),
                                    shape = CircleShape
                                )
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "${player.finishedCount}/${player.tokens.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }

        // Animated Quick Reaction Pill
        AnimatedVisibility(
            visible = reaction != null && reaction.color == player.color,
            enter = fadeIn() + scaleIn(),
            exit = fadeOut() + scaleOut(),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 4.dp, end = 6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = BrassGold,
                shadowElevation = 6.dp
            ) {
                Text(
                    text = reaction?.label.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextOnGold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
