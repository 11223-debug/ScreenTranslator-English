package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.model.OverlaySettings
import com.example.core.model.OverlayThemePreset
import com.example.ui.components.TerminalDotMatrixBox
import com.example.ui.components.TerminalFieldsetCard
import com.example.ui.components.TerminalStippledDivider
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StyleSettingsScreen(
    settings: OverlaySettings,
    onUpdateSettings: ((OverlaySettings) -> OverlaySettings) -> Unit
) {
    TerminalDotMatrixBox(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .testTag("style_settings_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                SeamlessInPlacePreviewCard(settings = settings)
            }

            item {
                TerminalFieldsetCard(
                    title = "Text replacement style"
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        TerminalToggleRow(
                            title = "Automatically match original style",
                            subtitle = "Detect background and text colors, font size and weight from the screen without drawing boxes",
                            checked = settings.seamlessMatchOriginal,
                            onCheckedChange = { checked ->
                                onUpdateSettings { it.copy(seamlessMatchOriginal = checked) }
                            },
                            testTag = "switch_seamless_match"
                        )

                        AnimatedVisibility(visible = !settings.seamlessMatchOriginal) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                TerminalStippledDivider()
                                Text(
                                    text = "Manual background and text colors:",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OverlayThemePreset.entries.forEach { preset ->
                                        val isSelected = settings.themePreset == preset
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Color(preset.bgColorInt))
                                                .border(
                                                    width = if (isSelected) 2.2.dp else 1.2.dp,
                                                    color = Color.White,
                                                    shape = RoundedCornerShape(10.dp)
                                                )
                                                .clickable {
                                                    onUpdateSettings { it.copy(themePreset = preset) }
                                                }
                                                .padding(horizontal = 12.dp, vertical = 9.dp)
                                                .testTag("preset_${preset.id}")
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(9.dp)
                                                        .clip(CircleShape)
                                                        .background(Color(preset.textColorInt))
                                                )
                                                Text(
                                                    text = preset.titleRu,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = Color(preset.textColorInt)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                TerminalFieldsetCard(
                    title = "Font and background calibration"
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SettingSliderItem(
                            label = "Font scale:",
                            valueText = "${(settings.fontScale * 100).roundToInt()}%",
                            value = settings.fontScale,
                            // Диапазон совпадает с coerceIn(0.85f, 1.8f) в репозитории.
                            // Раньше слайдер ограничивался 0.9..1.75, а сохранённое значение
                            // могло быть 1.8 — UI показывал одно, а применялось другое.
                            valueRange = 0.85f..1.8f,
                            onValueChange = { scale ->
                                onUpdateSettings { it.copy(fontScale = scale) }
                            },
                            testTag = "slider_font_scale"
                        )

                        SettingSliderItem(
                            label = "Overlay opacity:",
                            valueText = "${(settings.backgroundAlpha * 100).roundToInt()}%",
                            value = settings.backgroundAlpha,
                            valueRange = 0.75f..1.0f,
                            onValueChange = { alpha ->
                                onUpdateSettings { it.copy(backgroundAlpha = alpha) }
                            },
                            testTag = "slider_alpha"
                        )

                        SettingSliderItem(
                            label = "Refresh delay:",
                            valueText = "${settings.scanIntervalMs} ms",
                            value = settings.scanIntervalMs.toFloat(),
                            valueRange = 1000f..4000f,
                            onValueChange = { ms ->
                                onUpdateSettings { it.copy(scanIntervalMs = ms.toLong()) }
                            },
                            testTag = "slider_scan_interval"
                        )

                        AnimatedVisibility(visible = !settings.seamlessMatchOriginal) {
                            SettingSliderItem(
                                label = "Preset corner radius:",
                                valueText = "${settings.cornerRadiusDp.roundToInt()} dp",
                                value = settings.cornerRadiusDp,
                                valueRange = 0f..20f,
                                onValueChange = { radius ->
                                    onUpdateSettings { it.copy(cornerRadiusDp = radius) }
                                },
                                testTag = "slider_corner_radius"
                            )
                        }
                    }
                }
            }

            item {
                TerminalFieldsetCard(
                    title = "Smart text filter",
                    showGearCursorIcon = true
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TerminalStippledDivider()

                        TerminalToggleRow(
                            title = "Skip headings and titles",
                            subtitle = "Skip large/bold post headings, section headers and app names",
                            checked = settings.skipHeadersAndTitles,
                            onCheckedChange = { checked ->
                                onUpdateSettings { it.copy(skipHeadersAndTitles = checked) }
                            },
                            testTag = "switch_skip_headers"
                        )

                        TerminalToggleRow(
                            title = "Skip author names and usernames",
                            subtitle = "Skip usernames (u/..., @...), author names, post times and buttons",
                            checked = settings.skipAuthorsAndMeta,
                            onCheckedChange = { checked ->
                                onUpdateSettings { it.copy(skipAuthorsAndMeta = checked) }
                            },
                            testTag = "switch_skip_authors"
                        )

                        HorizontalDivider(color = Color.White.copy(alpha = 0.35f))

                        TerminalToggleRow(
                            title = "Hide translation while scrolling",
                            subtitle = "Restore the original immediately while scrolling and translate when scrolling stops",
                            checked = settings.hideOnScroll,
                            onCheckedChange = { checked ->
                                onUpdateSettings { it.copy(hideOnScroll = checked) }
                            },
                            testTag = "switch_hide_on_scroll"
                        )

                        TerminalToggleRow(
                            title = "Save translations to history",
                            subtitle = "Automatically save new phrases to local history (excluded from cloud backup)",
                            checked = settings.saveToHistory,
                            onCheckedChange = { checked ->
                                onUpdateSettings { it.copy(saveToHistory = checked) }
                            },
                            testTag = "switch_save_history"
                        )

                        HorizontalDivider(color = Color.White.copy(alpha = 0.35f))

                        TerminalToggleRow(
                            title = "Offline translation only (Private ML Kit)",
                            subtitle = if (settings.offlineOnlyMode) {
                                "Offline mode is active: recognized screen text is translated locally with ML Kit and is never sent over the network"
                            } else {
                                "In online mode, uncached text is sent to translate.googleapis.com for fast batch translation"
                            },
                            checked = settings.offlineOnlyMode,
                            onCheckedChange = { checked ->
                                onUpdateSettings { it.copy(offlineOnlyMode = checked) }
                            },
                            testTag = "switch_offline_only"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TerminalToggleRow(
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
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFD4D4D8)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = Color.White,
                checkedBorderColor = Color.White,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color.Black,
                uncheckedBorderColor = Color.White
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun SeamlessInPlacePreviewCard(settings: OverlaySettings) {
    val scale = settings.fontScale.coerceIn(0.8f, 1.35f)
    val pageBg = if (settings.seamlessMatchOriginal) {
        Color(0xFF0E1113)
    } else {
        Color(settings.themePreset.bgColorInt)
    }
    val bodyColor = if (settings.seamlessMatchOriginal) {
        Color.White
    } else {
        Color(settings.themePreset.textColorInt)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(Color.Black)
            .border(1.8.dp, Color.White, RoundedCornerShape(26.dp))
            .padding(18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = ">_ TEXT REPLACEMENT PREVIEW",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(pageBg.copy(alpha = settings.backgroundAlpha))
                    .border(1.2.dp, Color.White, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (settings.skipAuthorsAndMeta) {
                    Text(
                        text = "u/NordicScholar_99 • 3h ago (author is not translated)",
                        color = Color(0xFFA1A1AA),
                        fontSize = 11.sp
                    )
                }
                if (settings.skipHeadersAndTitles) {
                    Text(
                        text = "What is a subtle sign of intelligence? (heading is not translated)",
                        color = bodyColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "The translated paragraph is placed exactly where the original text was. The background is sampled from pixels around the letters, while the text color and size match the original.",
                    color = bodyColor,
                    fontSize = (13.5f * scale).sp,
                    lineHeight = (19f * scale).sp,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun SettingSliderItem(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    testTag: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )
            Box(
                modifier = Modifier
                    .border(1.2.dp, Color.White, RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Color.White,
                inactiveTrackColor = Color(0xFF3F3F46)
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
