package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsMma
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.BilingualStrings
import com.example.data.GameProgress
import com.example.data.LevelCatalog
import com.example.data.LevelDefinition
import com.example.ui.components.AjrakBorderStrip
import com.example.ui.theme.AjrakCrimsonBright
import com.example.ui.theme.AjrakIndigo
import com.example.ui.theme.AjrakIndigoDark
import com.example.ui.theme.HealthGreen
import com.example.ui.theme.IndusTealLight
import com.example.ui.theme.SandMuted
import com.example.ui.theme.SindhGold
import com.example.ui.theme.SindhGoldSoft
import com.example.ui.theme.SurfaceCardDark
import com.example.ui.theme.SurfaceCardElevated
import com.example.ui.theme.WheatCream

private fun iconForLevel(key: String): ImageVector = when (key) {
    "home" -> Icons.Filled.Home
    "library" -> Icons.Filled.MenuBook
    "pets" -> Icons.Filled.Pets
    "agriculture" -> Icons.Filled.Agriculture
    "bike" -> Icons.Filled.TwoWheeler
    "horse" -> Icons.Filled.Explore
    "fight" -> Icons.Filled.SportsMma
    "hospital" -> Icons.Filled.LocalHospital
    "trophy" -> Icons.Filled.EmojiEvents
    else -> Icons.Filled.Explore
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LevelSelectScreen(
    language: AppLanguage,
    progress: GameProgress,
    snackbarMessage: String?,
    onClearSnackbar: () -> Unit,
    onSelectLevel: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        if (!snackbarMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(snackbarMessage)
            onClearSnackbar()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = AjrakIndigoDark,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = AjrakIndigo,
                        titleContentColor = SindhGold
                    ),
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.size(48.dp).testTag("btn_levels_back")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back_button),
                                tint = WheatCream
                            )
                        }
                    },
                    title = {
                        Column {
                            Text(
                                text = BilingualStrings.selectLevel.get(language),
                                style = MaterialTheme.typography.titleLarge,
                                color = SindhGold
                            )
                            Text(
                                text = "${progress.completedLevels.size} / 9 ${BilingualStrings.levelsCleared.get(language)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SandMuted
                            )
                        }
                    }
                )
                AjrakBorderStrip(height = 9.dp)
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(
                    Brush.verticalGradient(
                        listOf(AjrakIndigoDark, Color(0xFF0E1D34), AjrakIndigoDark)
                    )
                )
        ) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 300.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(LevelCatalog.levels, key = { it.number }) { level ->
                    val isCompleted = progress.completedLevels.contains(level.number)
                    val isUnlocked = level.number <= progress.highestUnlockedLevel
                    val isCurrent = level.number == progress.highestUnlockedLevel && !isCompleted
                    LevelCard(
                        level = level,
                        language = language,
                        isUnlocked = isUnlocked,
                        isCompleted = isCompleted,
                        isCurrent = isCurrent,
                        onClick = { onSelectLevel(level.number) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LevelCard(
    level: LevelDefinition,
    language: AppLanguage,
    isUnlocked: Boolean,
    isCompleted: Boolean,
    isCurrent: Boolean,
    onClick: () -> Unit
) {
    val borderColor = when {
        isCurrent -> SindhGold
        isCompleted -> HealthGreen.copy(alpha = 0.7f)
        isUnlocked -> IndusTealLight.copy(alpha = 0.5f)
        else -> SandMuted.copy(alpha = 0.2f)
    }

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) SurfaceCardDark else SurfaceCardDark.copy(alpha = 0.55f)
        ),
        border = BorderStroke(if (isCurrent) 2.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isUnlocked) 1f else 0.7f)
            .testTag("level_card_${level.number}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                when {
                                    isCompleted -> HealthGreen.copy(alpha = 0.18f)
                                    isCurrent -> SindhGold.copy(alpha = 0.2f)
                                    isUnlocked -> IndusTealLight.copy(alpha = 0.16f)
                                    else -> AjrakIndigo
                                }
                            )
                            .border(1.dp, borderColor, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isUnlocked) iconForLevel(level.iconKey) else Icons.Filled.Lock,
                            contentDescription = null,
                            tint = when {
                                isCompleted -> HealthGreen
                                isCurrent -> SindhGold
                                isUnlocked -> IndusTealLight
                                else -> SandMuted
                            },
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "${BilingualStrings.levelLabel.get(language)} ${level.number}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isUnlocked) SindhGold else SandMuted
                        )
                        Text(
                            text = level.locationFocus.get(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = SandMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Status badge
                Surface(
                    shape = RoundedCornerShape(50),
                    color = when {
                        isCompleted -> HealthGreen.copy(alpha = 0.18f)
                        isCurrent -> AjrakCrimsonBright.copy(alpha = 0.85f)
                        isUnlocked -> IndusTealLight.copy(alpha = 0.18f)
                        else -> AjrakIndigo
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isCompleted) {
                            Icon(Icons.Filled.CheckCircle, null, tint = HealthGreen, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                        } else if (!isUnlocked) {
                            Icon(Icons.Filled.Lock, null, tint = SandMuted, modifier = Modifier.size(12.dp))
                            Spacer(Modifier.width(4.dp))
                        }
                        Text(
                            text = when {
                                isCompleted -> BilingualStrings.completed.get(language)
                                isUnlocked -> BilingualStrings.unlocked.get(language)
                                else -> BilingualStrings.locked.get(language)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = when {
                                isCompleted -> HealthGreen
                                isCurrent -> WheatCream
                                isUnlocked -> IndusTealLight
                                else -> SandMuted
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = level.title.get(language),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (isUnlocked) WheatCream else SandMuted
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = level.description.get(language),
                style = MaterialTheme.typography.bodyMedium,
                color = SandMuted,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isUnlocked) {
                        "${BilingualStrings.rewardLabel.get(language)}: ${level.unlockReward.get(language)}"
                    } else {
                        BilingualStrings.unlockHint.get(language)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isUnlocked) SindhGoldSoft else SandMuted.copy(alpha = 0.75f),
                    modifier = Modifier.weight(1f)
                )
                if (isUnlocked) {
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = onClick,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isCurrent) SindhGold else SurfaceCardElevated,
                            contentColor = if (isCurrent) AjrakIndigoDark else SindhGold
                        ),
                        modifier = Modifier.height(40.dp).testTag("btn_play_level_${level.number}")
                    ) {
                        Icon(Icons.Filled.PlayArrow, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (language == AppLanguage.SINDHI) "کيڏو" else "Play",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VillageGuideScreen(
    language: AppLanguage,
    onSpeakSample: (speakerId: String, text: String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        BilingualStrings.tabCharacters.get(language),
        BilingualStrings.tabLocations.get(language),
        BilingualStrings.tabControls.get(language)
    )

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = AjrakIndigoDark,
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = AjrakIndigo,
                        titleContentColor = SindhGold
                    ),
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.size(48.dp).testTag("btn_guide_back")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back_button),
                                tint = WheatCream
                            )
                        }
                    },
                    title = {
                        Text(
                            text = BilingualStrings.villageGuide.get(language),
                            style = MaterialTheme.typography.titleLarge,
                            color = SindhGold
                        )
                    }
                )
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = AjrakIndigo,
                    contentColor = SindhGold,
                    indicator = { positions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(positions[selectedTab]),
                            color = SindhGold
                        )
                    }
                ) {
                    tabs.forEachIndexed { idx, label ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = { Text(label, style = MaterialTheme.typography.labelLarge) },
                            modifier = Modifier.testTag("guide_tab_$idx")
                        )
                    }
                }
                AjrakBorderStrip(height = 8.dp)
            }
        }
    ) { padding ->
        when (selectedTab) {
            0 -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize().padding(padding)
            ) {
                items(LevelCatalog.characters, key = { it.id }) { ch ->
                    val accent = Color(ch.accentHex)
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCardDark),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(accent.copy(alpha = 0.2f))
                                        .border(1.5.dp, accent, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = ch.name.en.first().toString(),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = accent
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ch.name.get(language), style = MaterialTheme.typography.titleMedium, color = WheatCream)
                                    Text(ch.role.get(language), style = MaterialTheme.typography.labelMedium, color = accent)
                                }
                                FilledTonalButton(
                                    onClick = { onSpeakSample(ch.id, ch.sampleLine.get(language)) },
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = accent.copy(alpha = 0.18f),
                                        contentColor = accent
                                    ),
                                    modifier = Modifier.height(48.dp).testTag("btn_voice_${ch.id}")
                                ) {
                                    Icon(Icons.Filled.VolumeUp, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(BilingualStrings.hearVoice.get(language))
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(ch.bio.get(language), style = MaterialTheme.typography.bodyMedium, color = SandMuted)
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = AjrakIndigo.copy(alpha = 0.7f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "“${ch.sampleLine.get(language)}”",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = SindhGoldSoft,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            1 -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize().padding(padding)
            ) {
                items(LevelCatalog.landmarks, key = { it.id }) { lm ->
                    val col = Color(lm.colorHex)
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCardDark),
                        border = BorderStroke(1.dp, col.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(col.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.LocationOn, null, tint = col)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(lm.name.get(language), style = MaterialTheme.typography.titleMedium, color = WheatCream)
                                Spacer(Modifier.height(2.dp))
                                Text(lm.description.get(language), style = MaterialTheme.typography.bodyMedium, color = SandMuted)
                            }
                        }
                    }
                }
            }

            else -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize().padding(padding)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCardDark),
                        border = BorderStroke(1.dp, SindhGold.copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Gamepad, null, tint = SindhGold)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (language == AppLanguage.SINDHI) "موبائل ٽچ ڪنٽرول" else "Android Touch Controls",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SindhGold
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = BilingualStrings.controlsMobile.get(language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = WheatCream
                            )
                        }
                    }
                }
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCardDark),
                        border = BorderStroke(1.dp, IndusTealLight.copy(alpha = 0.45f))
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Keyboard, null, tint = IndusTealLight)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (language == AppLanguage.SINDHI) "ڪي بورڊ ۽ مائوس ڪنٽرول" else "Keyboard & Mouse Support",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = IndusTealLight
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = BilingualStrings.controlsDesktop.get(language),
                                style = MaterialTheme.typography.bodyMedium,
                                color = WheatCream
                            )
                        }
                    }
                }
            }
        }
    }
}
