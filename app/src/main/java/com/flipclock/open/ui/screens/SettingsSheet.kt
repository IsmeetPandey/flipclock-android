package com.flipclock.open.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.flipclock.open.model.AccentTheme
import com.flipclock.open.model.ClockSettings
import com.flipclock.open.model.ClockStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsSheet(
    settings: ClockSettings,
    onUpdate: (ClockSettings) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF161618),
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "FlipClock Settings",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = "Display Style",
                color = Color(0xFF9E9EA6),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ClockStyle.entries.forEach { style ->
                    FilterChip(
                        selected = settings.clockStyle == style,
                        onClick = { onUpdate(settings.copy(clockStyle = style)) },
                        label = { Text(style.label) }
                    )
                }
            }

            SettingToggleRow("Hollow Outline Font", settings.hollowFont) {
                onUpdate(settings.copy(hollowFont = it))
            }
            SettingToggleRow("24-Hour Format", settings.is24Hour) {
                onUpdate(settings.copy(is24Hour = it))
            }
            SettingToggleRow("Show Corner AM/PM", settings.showCornerBadge) {
                onUpdate(settings.copy(showCornerBadge = it))
            }
            SettingToggleRow("Show Card Corners & Box", settings.showCardBackground) {
                onUpdate(settings.copy(showCardBackground = it))
            }
            SettingToggleRow("Show Flap Divider", settings.showFlaps) {
                onUpdate(settings.copy(showFlaps = it))
            }
            SettingToggleRow("Show Seconds", settings.showSeconds) {
                onUpdate(settings.copy(showSeconds = it))
            }
            SettingToggleRow("Show Date", settings.showDate) {
                onUpdate(settings.copy(showDate = it))
            }
            SettingToggleRow("Show Battery %", settings.showBattery) {
                onUpdate(settings.copy(showBattery = it))
            }
            SettingToggleRow("Flip Sound Effects", settings.soundEffects) {
                onUpdate(settings.copy(soundEffects = it))
            }
            SettingToggleRow("Pure AMOLED Black", settings.amoledBlack) {
                onUpdate(settings.copy(amoledBlack = it))
            }
            SettingToggleRow("OLED Burn-in Pixel Shift", settings.oledBurnInProtection) {
                onUpdate(settings.copy(oledBurnInProtection = it))
            }
            SettingToggleRow("Keep Screen On", settings.keepScreenOn) {
                onUpdate(settings.copy(keepScreenOn = it))
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Clock Size (${(settings.clockScale * 100).toInt()}%)",
                color = Color(0xFF9E9EA6),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Slider(
                value = settings.clockScale,
                onValueChange = { onUpdate(settings.copy(clockScale = it)) },
                valueRange = 0.65f..1.15f
            )

            if (settings.hollowFont) {
                Text(
                    text = "Outline Thickness (${String.format(Locale.US, "%.1f", settings.outlineWidthDp)} dp)",
                    color = Color(0xFF9E9EA6),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Slider(
                    value = settings.outlineWidthDp,
                    onValueChange = { onUpdate(settings.copy(outlineWidthDp = it)) },
                    valueRange = 1.5f..8.0f
                )
            }

            if (settings.showCardBackground) {
                val cornerLabel = if (settings.cardCornerRadiusDp < 0.5f) {
                    "0 dp (Sharp / Removed)"
                } else {
                    "${settings.cardCornerRadiusDp.toInt()} dp"
                }
                Text(
                    text = "Card Corner Radius ($cornerLabel)",
                    color = Color(0xFF9E9EA6),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Slider(
                    value = settings.cardCornerRadiusDp,
                    onValueChange = { onUpdate(settings.copy(cardCornerRadiusDp = it)) },
                    valueRange = 0f..28f
                )
            }

            Text(
                text = "Corner Safe Padding (${settings.cornerPaddingDp.toInt()} dp)",
                color = Color(0xFF9E9EA6),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Slider(
                value = settings.cornerPaddingDp,
                onValueChange = { onUpdate(settings.copy(cornerPaddingDp = it)) },
                valueRange = 0f..24f
            )

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Digit Accent Theme",
                color = Color(0xFF9E9EA6),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AccentTheme.entries.forEach { theme ->
                    FilterChip(
                        selected = settings.accentTheme == theme,
                        onClick = { onUpdate(settings.copy(accentTheme = theme)) },
                        label = { Text(theme.label) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = title, color = Color.White, fontSize = 15.sp)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
