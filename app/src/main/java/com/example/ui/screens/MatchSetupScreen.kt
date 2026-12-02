package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.UserPreferences
import com.example.model.GameVariant
import com.example.model.PlayerColor
import com.example.model.PlayerSeatConfig
import com.example.model.PlayerType
import com.example.ui.theme.BrassGold
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.MidnightCard
import com.example.ui.theme.MidnightElevated
import com.example.ui.theme.TextOnGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.primaryColor
import com.example.viewmodel.MatchSetupState

@Composable
fun MatchSetupScreen(
    setupState: MatchSetupState,
    preferences: UserPreferences,
    onBack: () -> Unit,
    onSelectVariant: (GameVariant) -> Unit,
    onSelectPlayerCount: (Int) -> Unit,
    onApplyPreset: (playerCount: Int, vsBots: Boolean) -> Unit,
    onUpdateSeatName: (PlayerColor, String) -> Unit,
    onToggleSeatType: (PlayerColor) -> Unit,
    onToggleTripleSix: (Boolean) -> Unit,
    onToggleSafeStars: (Boolean) -> Unit,
    onToggleAutoMove: (Boolean) -> Unit,
    onStartMatch: () -> Unit
) {
    Scaffold(
        containerColor = MidnightBg,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("setup_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Custom Match Setup",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                }

                // Game Variant & Player Count
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MidnightCard,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Match Format",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrassGold
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            GameVariant.entries.forEach { variant ->
                                val selected = setupState.variant == variant
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectVariant(variant) },
                                    label = {
                                        Text(
                                            text = variant.displayName,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BrassGold,
                                        selectedLabelColor = TextOnGold,
                                        containerColor = MidnightElevated,
                                        labelColor = TextPrimary
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("variant_${variant.name.lowercase()}")
                                )
                            }
                        }

                        Text(
                            text = "Players",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrassGold
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf(2, 3, 4).forEach { count ->
                                val selected = setupState.playerCount == count
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectPlayerCount(count) },
                                    label = {
                                        Text(
                                            text = "$count Players",
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BrassGold,
                                        selectedLabelColor = TextOnGold,
                                        containerColor = MidnightElevated,
                                        labelColor = TextPrimary
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("player_count_$count")
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = { onApplyPreset(setupState.playerCount, true) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("preset_vs_bots")
                            ) {
                                Text("1 Human + Bots")
                            }
                            OutlinedButton(
                                onClick = { onApplyPreset(setupState.playerCount, false) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("preset_pass_play")
                            ) {
                                Text("All Humans")
                            }
                        }
                    }
                }

                // Player Seats
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Corners & Names",
                        style = MaterialTheme.typography.titleMedium,
                        color = BrassGold
                    )
                    setupState.seats.forEach { seat ->
                        SeatConfigRow(
                            seat = seat,
                            onNameChange = { onUpdateSeatName(seat.color, it) },
                            onToggleType = { onToggleSeatType(seat.color) }
                        )
                    }
                }

                // Rules Toggles
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MidnightCard,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Table Rules",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrassGold
                        )
                        RuleToggleRow(
                            title = "Triple-6 Forfeits Turn",
                            subtitle = "Three consecutive 6s pass the turn",
                            checked = preferences.tripleSixForfeit,
                            onCheckedChange = onToggleTripleSix,
                            testTag = "toggle_triple_six"
                        )
                        RuleToggleRow(
                            title = "Safe Star Tiles",
                            subtitle = "Star squares protect tokens from capture",
                            checked = preferences.safeStarsEnabled,
                            onCheckedChange = onToggleSafeStars,
                            testTag = "toggle_safe_stars"
                        )
                        RuleToggleRow(
                            title = "Auto-Move Single Option",
                            subtitle = "Move automatically if only one token is legal",
                            checked = preferences.autoMoveSingleOption,
                            onCheckedChange = onToggleAutoMove,
                            testTag = "toggle_auto_move"
                        )
                    }
                }

                // Start Match Button
                Button(
                    onClick = onStartMatch,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrassGold,
                        contentColor = TextOnGold
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("start_match_button")
                ) {
                    Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.start_match),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun SeatConfigRow(
    seat: PlayerSeatConfig,
    onNameChange: (String) -> Unit,
    onToggleType: () -> Unit
) {
    val isActive = seat.type != PlayerType.OFF
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isActive) MidnightCard else MidnightCard.copy(alpha = 0.45f),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (isActive) seat.color.primaryColor().copy(alpha = 0.65f) else MidnightElevated,
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        if (isActive) seat.color.primaryColor()
                        else seat.color.primaryColor().copy(alpha = 0.3f)
                    )
            )

            if (isActive) {
                OutlinedTextField(
                    value = seat.name,
                    onValueChange = onNameChange,
                    singleLine = true,
                    label = { Text(seat.color.displayName) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = seat.color.primaryColor(),
                        unfocusedBorderColor = MidnightElevated,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("seat_name_${seat.color.name.lowercase()}")
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MidnightElevated,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onToggleType)
                        .testTag("seat_type_${seat.color.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (seat.type == PlayerType.BOT) Icons.Rounded.SmartToy else Icons.Rounded.Person,
                            contentDescription = null,
                            tint = BrassGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (seat.type == PlayerType.BOT) "Bot" else "Human",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                    }
                }
            } else {
                Text(
                    text = "${seat.color.displayName} — Inactive",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun RuleToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = TextOnGold,
                checkedTrackColor = BrassGold
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
