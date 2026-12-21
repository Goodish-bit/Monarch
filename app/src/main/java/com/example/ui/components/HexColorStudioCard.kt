package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.BoardHexUtils
import com.example.ui.theme.LocalGlassTokens

@Composable
fun HexColorStudioCard(
    enabled: Boolean,
    lightHex: String,
    darkHex: String,
    onToggleEnabled: (Boolean) -> Unit,
    onUpdateColors: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    var editingLight by remember { mutableStateOf(true) }

    val activeHex = if (editingLight) lightHex else darkHex
    val activeColor = BoardHexUtils.parseHexColor(activeHex, if (editingLight) Color(0xFFD6E6E0) else Color(0xFF28594A))
    val lightColor = BoardHexUtils.parseHexColor(lightHex, Color(0xFFD6E6E0))
    val darkColor = BoardHexUtils.parseHexColor(darkHex, Color(0xFF28594A))

    GlassCard(modifier = modifier.fillMaxWidth().testTag("hex_color_studio_card")) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Custom Hex Board Studio", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text("Invent your own square colors", style = MaterialTheme.typography.bodySmall, color = tokens.subtleText)
                    }
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = onToggleEnabled,
                    modifier = Modifier.testTag("hex_studio_toggle")
                )
            }

            // Live 4×2 mini preview board
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, tokens.borderTop, RoundedCornerShape(10.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxWidth().height(64.dp)) {
                    val cols = 8
                    val rows = 2
                    val cw = size.width / cols
                    val ch = size.height / rows
                    for (r in 0 until rows) {
                        for (c in 0 until cols) {
                            drawRect(
                                color = if ((r + c) % 2 == 0) lightColor else darkColor,
                                topLeft = Offset(c * cw, r * ch),
                                size = Size(cw, ch)
                            )
                        }
                    }
                }
            }

            // Choose Light or Dark square target
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(true to "Light ($lightHex)", false to "Dark ($darkHex)").forEach { (isLight, label) ->
                    val selected = editingLight == isLight
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant)
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else tokens.borderTop,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 10.dp)
                            .let { mod ->
                                mod.background(Color.Transparent)
                            }
                            .testTag(if (isLight) "hex_pick_light" else "hex_pick_dark"),
                        contentAlignment = Alignment.Center
                    ) {
                        TextButton(
                            onClick = { editingLight = isLight },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (isLight) lightColor else darkColor)
                                    .border(1.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // RGB Sliders
            RgbSliderRow("R", activeColor.red, Color(0xFFEF4444)) { newR ->
                val updated = BoardHexUtils.toHexRgb(activeColor.copy(red = newR))
                if (editingLight) onUpdateColors(updated, darkHex) else onUpdateColors(lightHex, updated)
                if (!enabled) onToggleEnabled(true)
            }
            RgbSliderRow("G", activeColor.green, Color(0xFF22C55E)) { newG ->
                val updated = BoardHexUtils.toHexRgb(activeColor.copy(green = newG))
                if (editingLight) onUpdateColors(updated, darkHex) else onUpdateColors(lightHex, updated)
                if (!enabled) onToggleEnabled(true)
            }
            RgbSliderRow("B", activeColor.blue, Color(0xFF3B82F6)) { newB ->
                val updated = BoardHexUtils.toHexRgb(activeColor.copy(blue = newB))
                if (editingLight) onUpdateColors(updated, darkHex) else onUpdateColors(lightHex, updated)
                if (!enabled) onToggleEnabled(true)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (enabled) "Custom palette active" else "Using preset theme",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.subtleText
                )
                TextButton(
                    onClick = {
                        onUpdateColors("#E2E8F0", "#1E293B")
                        onToggleEnabled(false)
                    },
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Outlined.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reset")
                }
            }
        }
    }
}

@Composable
private fun RgbSliderRow(
    channel: String,
    value: Float,
    tint: Color,
    onChange: (Float) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = channel,
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold),
            color = tint,
            modifier = Modifier.width(16.dp)
        )
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = 0f..1f,
            modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(thumbColor = tint, activeTrackColor = tint)
        )
        Text(
            text = (value * 255f).toInt().toString(),
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
            modifier = Modifier.width(28.dp)
        )
    }
}
