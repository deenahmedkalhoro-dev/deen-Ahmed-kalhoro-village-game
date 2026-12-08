package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.AppLanguage
import com.example.data.BilingualStrings
import com.example.data.GameSettings
import com.example.data.GraphicsQuality
import com.example.data.LevelCatalog
import com.example.data.LevelCompleteInfo
import com.example.data.WeatherMode
import com.example.ui.theme.AjrakCrimsonBright
import com.example.ui.theme.AjrakIndigo
import com.example.ui.theme.AjrakIndigoDark
import com.example.ui.theme.HealthGreen
import com.example.ui.theme.HealthLowRed
import com.example.ui.theme.IndusTealLight
import com.example.ui.theme.SandMuted
import com.example.ui.theme.SindhGold
import com.example.ui.theme.SindhGoldSoft
import com.example.ui.theme.SurfaceCardDark
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.WheatCream

@Composable
fun SettingsDialog(
    language: AppLanguage,
    settings: GameSettings,
    onSelectLanguage: (AppLanguage) -> Unit,
    onUpdateSettings: ((GameSettings) -> GameSettings) -> Unit,
    onResetProgress: () -> Unit,
    onDismiss: () -> Unit
) {
    var confirmReset by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCardDark),
            border = BorderStroke(1.5.dp, SindhGold.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth().heightIn(max = 620.dp)
        ) {
            Column {
                AjrakBorderStrip(height = 10.dp)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Settings, null, tint = SindhGold)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = BilingualStrings.settings.get(language),
                            style = MaterialTheme.typography.titleLarge,
                            color = SindhGold
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp).testTag("btn_settings_close")) {
                        Icon(Icons.Filled.Close, BilingualStrings.close.get(language), tint = WheatCream)
                    }
                }
                HorizontalDivider(color = SindhGold.copy(alpha = 0.25f))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Language selector
                    Text(BilingualStrings.language.get(language), style = MaterialTheme.typography.labelLarge, color = SindhGoldSoft)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = language == AppLanguage.SINDHI,
                            onClick = { onSelectLanguage(AppLanguage.SINDHI) },
                            label = { Text("سنڌي (Sindhi)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AjrakCrimsonBright,
                                selectedLabelColor = WheatCream
                            ),
                            modifier = Modifier.testTag("chip_lang_sd")
                        )
                        FilterChip(
                            selected = language == AppLanguage.ENGLISH,
                            onClick = { onSelectLanguage(AppLanguage.ENGLISH) },
                            label = { Text("English") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SindhGold,
                                selectedLabelColor = AjrakIndigoDark
                            ),
                            modifier = Modifier.testTag("chip_lang_en")
                        )
                    }

                    HorizontalDivider(color = WheatCream.copy(alpha = 0.1f))

                    // Sound Controls
                    SettingToggleRow(
                        label = BilingualStrings.soundMaster.get(language),
                        checked = settings.masterSound,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(masterSound = v) } },
                        tag = "switch_master_sound"
                    )
                    SettingSliderRow(
                        label = BilingualStrings.musicVol.get(language),
                        value = settings.musicVolume,
                        enabled = settings.masterSound,
                        onValueChange = { v -> onUpdateSettings { it.copy(musicVolume = v) } }
                    )
                    SettingSliderRow(
                        label = BilingualStrings.sfxVol.get(language),
                        value = settings.sfxVolume,
                        enabled = settings.masterSound,
                        onValueChange = { v -> onUpdateSettings { it.copy(sfxVolume = v) } }
                    )
                    SettingSliderRow(
                        label = BilingualStrings.voiceVol.get(language),
                        value = settings.voiceVolume,
                        enabled = settings.masterSound,
                        onValueChange = { v -> onUpdateSettings { it.copy(voiceVolume = v) } }
                    )
                    SettingToggleRow(
                        label = BilingualStrings.subtitles.get(language),
                        checked = settings.showSubtitles,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(showSubtitles = v) } },
                        tag = "switch_subtitles"
                    )
                    SettingToggleRow(
                        label = BilingualStrings.voiceFallback.get(language),
                        checked = settings.fallbackVoiceChime,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(fallbackVoiceChime = v) } },
                        tag = "switch_voice_fallback"
                    )

                    HorizontalDivider(color = WheatCream.copy(alpha = 0.1f))

                    // Graphics Quality
                    Text(BilingualStrings.graphicsQuality.get(language), style = MaterialTheme.typography.labelLarge, color = SindhGoldSoft)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            GraphicsQuality.LOW to BilingualStrings.qualityLow.get(language),
                            GraphicsQuality.MEDIUM to BilingualStrings.qualityMed.get(language),
                            GraphicsQuality.HIGH to BilingualStrings.qualityHigh.get(language)
                        ).forEach { (q, lbl) ->
                            FilterChip(
                                selected = settings.graphicsQuality == q,
                                onClick = { onUpdateSettings { it.copy(graphicsQuality = q) } },
                                label = { Text(lbl, style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = IndusTealLight,
                                    selectedLabelColor = AjrakIndigoDark
                                ),
                                modifier = Modifier.testTag("chip_gfx_${q.id}")
                            )
                        }
                    }

                    SettingToggleRow(
                        label = BilingualStrings.dayNight.get(language),
                        checked = settings.dayNightCycle,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(dayNightCycle = v) } },
                        tag = "switch_day_night"
                    )

                    // Weather
                    Text(BilingualStrings.weather.get(language), style = MaterialTheme.typography.labelLarge, color = SindhGoldSoft)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            WeatherMode.CLEAR to BilingualStrings.weatherClear.get(language),
                            WeatherMode.BREEZE to BilingualStrings.weatherBreeze.get(language),
                            WeatherMode.RAIN to BilingualStrings.weatherRain.get(language)
                        ).forEach { (w, lbl) ->
                            FilterChip(
                                selected = settings.weatherMode == w,
                                onClick = { onUpdateSettings { it.copy(weatherMode = w) } },
                                label = { Text(lbl, style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SindhGold,
                                    selectedLabelColor = AjrakIndigoDark
                                ),
                                modifier = Modifier.testTag("chip_weather_${w.id}")
                            )
                        }
                    }

                    HorizontalDivider(color = WheatCream.copy(alpha = 0.1f))

                    Text(
                        text = BilingualStrings.voiceNoticeSd.get(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = SandMuted
                    )

                    OutlinedButton(
                        onClick = { confirmReset = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = HealthLowRed),
                        border = BorderStroke(1.dp, HealthLowRed.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_reset_progress")
                    ) {
                        Icon(Icons.Filled.DeleteForever, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(BilingualStrings.resetProgress.get(language))
                    }
                }
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = SurfaceCardElevated,
            icon = { Icon(Icons.Filled.Warning, null, tint = HealthLowRed) },
            title = { Text(BilingualStrings.resetConfirmTitle.get(language), color = WheatCream) },
            text = { Text(BilingualStrings.resetConfirmBody.get(language), color = SandMuted) },
            confirmButton = {
                Button(
                    onClick = { confirmReset = false; onResetProgress() },
                    colors = ButtonDefaults.buttonColors(containerColor = HealthLowRed),
                    modifier = Modifier.testTag("btn_confirm_reset")
                ) {
                    Text(BilingualStrings.confirm.get(language))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) {
                    Text(BilingualStrings.cancel.get(language), color = SindhGold)
                }
            }
        )
    }
}

@Composable
private fun SettingToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = WheatCream, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = AjrakIndigoDark,
                checkedTrackColor = SindhGold
            ),
            modifier = Modifier.testTag(tag)
        )
    }
}

@Composable
private fun SettingSliderRow(
    label: String,
    value: Float,
    enabled: Boolean,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = SandMuted)
            Text("${(value * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = SindhGold)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            colors = SliderDefaults.colors(thumbColor = SindhGold, activeTrackColor = SindhGold)
        )
    }
}

@Composable
fun LibraryBookDialog(
    language: AppLanguage,
    onDismiss: () -> Unit
) {
    var bookIdx by remember { mutableIntStateOf(0) }
    var pageIdx by remember { mutableIntStateOf(0) }
    val books = LevelCatalog.libraryBooks
    val book = books[bookIdx]
    val pageText = book.pages[pageIdx.coerceIn(0, book.pages.lastIndex)].get(language)

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCardDark),
            border = BorderStroke(1.5.dp, SindhGold),
            modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp)
        ) {
            Column {
                AjrakBorderStrip(height = 10.dp)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.MenuBook, null, tint = SindhGold)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(BilingualStrings.libraryTitle.get(language), style = MaterialTheme.typography.titleMedium, color = SindhGold)
                            Text(BilingualStrings.librarySubtitle.get(language), style = MaterialTheme.typography.bodySmall, color = SandMuted)
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp).testTag("btn_library_close")) {
                        Icon(Icons.Filled.Close, BilingualStrings.close.get(language), tint = WheatCream)
                    }
                }

                // Book shelf selector chips
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    books.forEachIndexed { idx, _ ->
                        FilterChip(
                            selected = bookIdx == idx,
                            onClick = { bookIdx = idx; pageIdx = 0 },
                            label = { Text("#${idx + 1}") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AjrakCrimsonBright,
                                selectedLabelColor = WheatCream
                            ),
                            modifier = Modifier.weight(1f).testTag("btn_book_$idx")
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AjrakIndigo.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, SindhGold.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .heightIn(min = 190.dp, max = 280.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        Text(book.title.get(language), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = SindhGold)
                        Text(book.author.get(language), style = MaterialTheme.typography.labelSmall, color = IndusTealLight)
                        Spacer(Modifier.height(10.dp))
                        Text(pageText, style = MaterialTheme.typography.bodyLarge, color = WheatCream)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${BilingualStrings.pageLabel.get(language)} ${pageIdx + 1}/${book.pages.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = SandMuted
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (book.pages.size > 1) {
                            OutlinedButton(
                                onClick = { pageIdx = (pageIdx + 1) % book.pages.size },
                                modifier = Modifier.height(44.dp)
                            ) {
                                Text(BilingualStrings.next.get(language), color = SindhGold)
                            }
                        }
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = SindhGold, contentColor = AjrakIndigoDark),
                            modifier = Modifier.height(44.dp)
                        ) {
                            Text(BilingualStrings.close.get(language))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PauseDialog(
    language: AppLanguage,
    levelNumber: Int,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onSettings: () -> Unit,
    onMainMenu: () -> Unit
) {
    Dialog(onDismissRequest = onResume) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCardDark),
            border = BorderStroke(1.5.dp, SindhGold)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AjrakBorderStrip(height = 10.dp)
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(BilingualStrings.paused.get(language), style = MaterialTheme.typography.headlineMedium, color = SindhGold)
                    Text("${BilingualStrings.levelLabel.get(language)} $levelNumber", style = MaterialTheme.typography.labelLarge, color = SandMuted)
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = onResume,
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("btn_pause_resume"),
                        colors = ButtonDefaults.buttonColors(containerColor = SindhGold, contentColor = AjrakIndigoDark)
                    ) {
                        Icon(Icons.Filled.PlayArrow, null)
                        Spacer(Modifier.width(6.dp))
                        Text(BilingualStrings.resume.get(language))
                    }
                    OutlinedButton(
                        onClick = onRestart,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_pause_restart"),
                        border = BorderStroke(1.dp, SindhGold.copy(alpha = 0.5f))
                    ) {
                        Icon(Icons.Filled.Refresh, null, tint = WheatCream)
                        Spacer(Modifier.width(6.dp))
                        Text(BilingualStrings.restartLevel.get(language), color = WheatCream)
                    }
                    OutlinedButton(
                        onClick = onSettings,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_pause_settings"),
                        border = BorderStroke(1.dp, IndusTealLight.copy(alpha = 0.5f))
                    ) {
                        Icon(Icons.Filled.Settings, null, tint = IndusTealLight)
                        Spacer(Modifier.width(6.dp))
                        Text(BilingualStrings.settings.get(language), color = WheatCream)
                    }
                    TextButton(
                        onClick = onMainMenu,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_pause_menu")
                    ) {
                        Text(BilingualStrings.mainMenu.get(language), color = SandMuted)
                    }
                }
            }
        }
    }
}

@Composable
fun LevelCompleteDialog(
    language: AppLanguage,
    info: LevelCompleteInfo,
    onNextLevel: () -> Unit,
    onLevelSelect: () -> Unit
) {
    val def = LevelCatalog.levels.getOrNull(info.levelNumber - 1)
    Dialog(onDismissRequest = {}) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCardDark),
            border = BorderStroke(2.dp, SindhGold)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AjrakBorderStrip(height = 12.dp)
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(HealthGreen.copy(alpha = 0.18f), RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.EmojiEvents, null, tint = SindhGold, modifier = Modifier.size(38.dp))
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(BilingualStrings.levelComplete.get(language), style = MaterialTheme.typography.headlineMedium, color = SindhGold, textAlign = TextAlign.Center)
                    if (def != null) {
                        Text(def.title.get(language), style = MaterialTheme.typography.titleMedium, color = WheatCream, textAlign = TextAlign.Center)
                    }
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = AjrakIndigo,
                        border = BorderStroke(1.dp, SindhGold.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = "+${info.scoreEarned} ${BilingualStrings.scoreEarned.get(language)}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = HealthGreen,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                        )
                    }
                    Spacer(Modifier.height(18.dp))
                    if (info.hasNextLevel) {
                        Button(
                            onClick = onNextLevel,
                            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("btn_next_level"),
                            colors = ButtonDefaults.buttonColors(containerColor = SindhGold, contentColor = AjrakIndigoDark)
                        ) {
                            Text("${BilingualStrings.nextLevel.get(language)} (${info.levelNumber + 1})", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    OutlinedButton(
                        onClick = onLevelSelect,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_complete_levels")
                    ) {
                        Text(BilingualStrings.selectLevel.get(language), color = WheatCream)
                    }
                }
            }
        }
    }
}

@Composable
fun PlayerDownDialog(
    language: AppLanguage,
    onRetry: () -> Unit,
    onMainMenu: () -> Unit
) {
    Dialog(onDismissRequest = {}) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCardDark),
            border = BorderStroke(2.dp, HealthLowRed)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(BilingualStrings.ahmedDownTitle.get(language), style = MaterialTheme.typography.headlineMedium, color = HealthLowRed, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text(BilingualStrings.ahmedDownBody.get(language), style = MaterialTheme.typography.bodyMedium, color = SandMuted, textAlign = TextAlign.Center)
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = onRetry,
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("btn_retry_level"),
                    colors = ButtonDefaults.buttonColors(containerColor = SindhGold, contentColor = AjrakIndigoDark)
                ) {
                    Text(BilingualStrings.retry.get(language), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onMainMenu, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Text(BilingualStrings.mainMenu.get(language), color = SandMuted)
                }
            }
        }
    }
}
