package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.BilingualStrings
import com.example.data.GameProgress
import com.example.ui.components.AjrakBorderStrip
import com.example.ui.theme.AjrakCrimson
import com.example.ui.theme.AjrakCrimsonBright
import com.example.ui.theme.AjrakIndigo
import com.example.ui.theme.AjrakIndigoDark
import com.example.ui.theme.HeritageDisplayFont
import com.example.ui.theme.IndusTealLight
import com.example.ui.theme.SandMuted
import com.example.ui.theme.SindhGold
import com.example.ui.theme.SindhGoldSoft
import com.example.ui.theme.SindhiScriptFont
import com.example.ui.theme.SurfaceCardDark
import com.example.ui.theme.WheatCream

@Composable
fun LanguageSelectScreen(
    onSelectLanguage: (AppLanguage) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(AjrakIndigoDark)) {
        Image(
            painter = painterResource(id = R.drawable.img_village_hero_1796703717169),
            contentDescription = stringResource(R.string.cd_hero_banner),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        // Rich atmospheric vignette keeping sunset visible at center-top
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to AjrakIndigoDark.copy(alpha = 0.62f),
                            0.38f to AjrakIndigoDark.copy(alpha = 0.35f),
                            0.72f to AjrakIndigoDark.copy(alpha = 0.88f),
                            1.0f to AjrakIndigoDark.copy(alpha = 0.98f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Heritage Title Crest
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.widthIn(max = 580.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = AjrakCrimson.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, SindhGold.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = "LARKANA • SINDH • 3D ADVENTURE",
                        color = WheatCream,
                        style = MaterialTheme.typography.labelSmall,
                        letterSpacing = 2.sp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "HAJI JAWAN KALHORO",
                    fontFamily = HeritageDisplayFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp,
                    lineHeight = 38.sp,
                    letterSpacing = 2.sp,
                    color = SindhGold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "حاجي جوان ڪلهوڙو",
                    fontFamily = SindhiScriptFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    color = WheatCream,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "A VILLAGE. A STORY. NINE ADVENTURES.",
                    color = SindhGoldSoft,
                    style = MaterialTheme.typography.labelMedium,
                    letterSpacing = 1.6.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(28.dp))

            // Bottom Language Choice Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCardDark.copy(alpha = 0.92f)),
                border = BorderStroke(1.5.dp, SindhGold.copy(alpha = 0.55f))
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AjrakBorderStrip(height = 12.dp)
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Language,
                                contentDescription = null,
                                tint = SindhGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Choose Language  •  ٻولي چونڊيو",
                                color = SandMuted,
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        Spacer(Modifier.height(16.dp))

                        // Option 1: SINDHI
                        Button(
                            onClick = { onSelectLanguage(AppLanguage.SINDHI) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(62.dp)
                                .testTag("btn_lang_sindhi"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AjrakCrimsonBright,
                                contentColor = WheatCream
                            ),
                            border = BorderStroke(1.5.dp, SindhGold)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = BilingualStrings.playInSindhi,
                                    fontFamily = SindhiScriptFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 21.sp
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        // Option 2: ENGLISH
                        Button(
                            onClick = { onSelectLanguage(AppLanguage.ENGLISH) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .testTag("btn_lang_english"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SindhGold,
                                contentColor = AjrakIndigoDark
                            )
                        ) {
                            Text(
                                text = BilingualStrings.playInEnglish,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                            )
                        }

                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Menus, missions & character voices adapt to your choice",
                            color = SandMuted.copy(alpha = 0.8f),
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center
                        )
                    }
                    AjrakBorderStrip(height = 10.dp)
                }
            }
        }
    }
}

@Composable
fun MainMenuScreen(
    language: AppLanguage,
    progress: GameProgress,
    onContinue: () -> Unit,
    onStartNew: () -> Unit,
    onSelectLevel: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleLanguage: () -> Unit
) {
    val hasProgress = progress.completedLevels.isNotEmpty() || progress.lastPlayedLevel > 1

    Box(modifier = Modifier.fillMaxSize().background(AjrakIndigoDark)) {
        Image(
            painter = painterResource(id = R.drawable.img_village_hero_1796703717169),
            contentDescription = stringResource(R.string.cd_hero_banner),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            AjrakIndigoDark.copy(alpha = 0.90f),
                            AjrakIndigoDark.copy(alpha = 0.52f),
                            AjrakIndigoDark.copy(alpha = 0.72f)
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            AjrakIndigoDark.copy(alpha = 0.55f),
                            Color.Transparent,
                            AjrakIndigoDark.copy(alpha = 0.94f)
                        )
                    )
                )
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            val isWide = maxWidth > 680.dp

            Column(modifier = Modifier.fillMaxSize()) {
                // Top quick bar: Language pill + Score + Settings
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onToggleLanguage,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("btn_menu_language"),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, SindhGold.copy(alpha = 0.75f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = AjrakIndigo.copy(alpha = 0.75f),
                            contentColor = WheatCream
                        )
                    ) {
                        Icon(Icons.Filled.Language, null, tint = SindhGold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (language == AppLanguage.SINDHI) "English" else "سنڌي",
                            fontFamily = if (language == AppLanguage.SINDHI) MaterialTheme.typography.labelLarge.fontFamily else SindhiScriptFont,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (progress.heroScore > 0) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = AjrakIndigo.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, SindhGold.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Star, null, tint = SindhGold, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "${progress.heroScore}",
                                        color = SindhGoldSoft,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = onOpenSettings,
                            shape = CircleShape,
                            color = AjrakIndigo.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, SindhGold.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("btn_menu_settings")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Settings,
                                    contentDescription = stringResource(R.string.cd_settings_button),
                                    tint = SindhGold
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        MenuHeroTitleBlock(
                            language = language,
                            progress = progress,
                            modifier = Modifier.weight(1.1f).padding(end = 24.dp)
                        )
                        MenuActionColumn(
                            language = language,
                            hasProgress = hasProgress,
                            progress = progress,
                            onContinue = onContinue,
                            onStartNew = onStartNew,
                            onSelectLevel = onSelectLevel,
                            onOpenGuide = onOpenGuide,
                            onOpenSettings = onOpenSettings,
                            modifier = Modifier.width(340.dp)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        MenuHeroTitleBlock(
                            language = language,
                            progress = progress,
                            centered = true,
                            modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp)
                        )
                        Spacer(Modifier.height(22.dp))
                        MenuActionColumn(
                            language = language,
                            hasProgress = hasProgress,
                            progress = progress,
                            onContinue = onContinue,
                            onStartNew = onStartNew,
                            onSelectLevel = onSelectLevel,
                            onOpenGuide = onOpenGuide,
                            onOpenSettings = onOpenSettings,
                            modifier = Modifier.fillMaxWidth().widthIn(max = 460.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun MenuHeroTitleBlock(
    language: AppLanguage,
    progress: GameProgress,
    modifier: Modifier = Modifier,
    centered: Boolean = false
) {
    val align = if (centered) Alignment.CenterHorizontally else Alignment.Start
    val textAlign = if (centered) TextAlign.Center else TextAlign.Start
    val cleared = progress.completedLevels.size

    Column(modifier = modifier, horizontalAlignment = align) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = AjrakCrimson.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, SindhGold.copy(alpha = 0.65f))
        ) {
            Text(
                text = BilingualStrings.gameSubtitle.get(language),
                color = WheatCream,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = BilingualStrings.gameTitle.get(language),
            style = MaterialTheme.typography.displayLarge,
            color = SindhGold,
            textAlign = textAlign
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = BilingualStrings.tagline.get(language),
            style = MaterialTheme.typography.titleSmall,
            color = WheatCream.copy(alpha = 0.92f),
            letterSpacing = if (language == AppLanguage.SINDHI) 0.sp else 1.2.sp,
            textAlign = textAlign
        )
        Spacer(Modifier.height(14.dp))

        // Compact progress bar chip
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = SurfaceCardDark.copy(alpha = 0.82f),
            border = BorderStroke(1.dp, SindhGold.copy(alpha = 0.4f)),
            modifier = Modifier.widthIn(max = 320.dp).fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = BilingualStrings.progressLabel.get(language),
                        style = MaterialTheme.typography.labelMedium,
                        color = SandMuted
                    )
                    Text(
                        text = "$cleared / 9",
                        style = MaterialTheme.typography.labelLarge,
                        color = SindhGold
                    )
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { cleared / 9f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50)),
                    color = SindhGold,
                    trackColor = AjrakIndigo
                )
            }
        }
    }
}

@Composable
private fun MenuActionColumn(
    language: AppLanguage,
    hasProgress: Boolean,
    progress: GameProgress,
    onContinue: () -> Unit,
    onStartNew: () -> Unit,
    onSelectLevel: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (hasProgress) {
            Button(
                onClick = onContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .testTag("btn_continue_game"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SindhGold,
                    contentColor = AjrakIndigoDark
                )
            ) {
                Icon(Icons.Filled.PlayArrow, null, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${BilingualStrings.continueGame.get(language)} (${BilingualStrings.levelLabel.get(language)} ${progress.lastPlayedLevel})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }

        Button(
            onClick = if (hasProgress) onStartNew else onContinue,
            modifier = Modifier
                .fillMaxWidth()
                .height(if (hasProgress) 52.dp else 60.dp)
                .testTag("btn_start_game"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (hasProgress) AjrakCrimsonBright else SindhGold,
                contentColor = if (hasProgress) WheatCream else AjrakIndigoDark
            ),
            border = if (hasProgress) BorderStroke(1.dp, SindhGold.copy(alpha = 0.65f)) else null
        ) {
            Icon(if (hasProgress) Icons.Filled.Refresh else Icons.Filled.Explore, null, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = BilingualStrings.startGame.get(language),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SecondaryMenuTile(
                icon = Icons.Filled.GridView,
                label = BilingualStrings.selectLevel.get(language),
                accent = SindhGold,
                onClick = onSelectLevel,
                modifier = Modifier.weight(1f).testTag("btn_nine_levels")
            )
            SecondaryMenuTile(
                icon = Icons.Filled.MenuBook,
                label = BilingualStrings.villageGuide.get(language),
                accent = IndusTealLight,
                onClick = onOpenGuide,
                modifier = Modifier.weight(1f).testTag("btn_village_guide")
            )
        }

        FilledTonalButton(
            onClick = onOpenSettings,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("btn_settings_row"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = SurfaceCardDark.copy(alpha = 0.88f),
                contentColor = WheatCream
            ),
            border = BorderStroke(1.dp, SindhGold.copy(alpha = 0.3f))
        ) {
            Icon(Icons.Filled.Settings, null, tint = SindhGold, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(BilingualStrings.settings.get(language), style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun SecondaryMenuTile(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCardDark.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier.height(64.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .border(1.dp, accent.copy(alpha = 0.5f), CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = accent, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                color = WheatCream,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 2
            )
        }
    }
}
