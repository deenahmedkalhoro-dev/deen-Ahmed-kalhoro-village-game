package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.ui.theme.AjrakCrimsonBright
import com.example.ui.theme.AjrakIndigo
import com.example.ui.theme.AjrakIndigoDark
import com.example.ui.theme.HeritageDisplayFont
import com.example.ui.theme.IndusTealLight
import com.example.ui.theme.SandMuted
import com.example.ui.theme.SindhGold
import com.example.ui.theme.SindhGoldSoft
import com.example.ui.theme.SurfaceCardDark
import com.example.ui.theme.WheatCream
import kotlin.math.sin

@Composable
fun FinalCelebrationScreen(
    language: AppLanguage,
    progress: GameProgress,
    onReplayLevels: () -> Unit,
    onMainMenu: () -> Unit
) {
    BackHandler(onBack = onMainMenu)

    val inf = rememberInfiniteTransition(label = "celebration")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "sparks"
    )

    Box(modifier = Modifier.fillMaxSize().background(AjrakIndigoDark)) {
        Image(
            painter = painterResource(id = R.drawable.img_celebration_banner_1796703716040),
            contentDescription = stringResource(R.string.cd_celebration_banner),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            AjrakIndigoDark.copy(alpha = 0.55f),
                            AjrakIndigoDark.copy(alpha = 0.35f),
                            AjrakIndigoDark.copy(alpha = 0.92f)
                        )
                    )
                )
        )

        // Rising golden festive lantern sparks
        Canvas(modifier = Modifier.fillMaxSize()) {
            val colors = listOf(SindhGold, SindhGoldSoft, AjrakCrimsonBright, IndusTealLight)
            for (i in 0 until 28) {
                val seed = (i * 0.137f) % 1f
                val yNorm = (1f - ((phase + seed) % 1f))
                val xNorm = ((i * 0.293f) % 1f) + sin((phase + seed) * 6.28f) * 0.025f
                val radius = 3.5f + (i % 4) * 2.5f
                val alpha = (1f - kotlin.math.abs(yNorm - 0.5f) * 1.8f).coerceIn(0.15f, 0.95f)
                drawCircle(
                    color = colors[i % colors.size].copy(alpha = alpha),
                    radius = radius,
                    center = Offset(size.width * xNorm, size.height * yNorm)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCardDark.copy(alpha = 0.9f)),
                border = BorderStroke(2.dp, SindhGold),
                modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AjrakBorderStrip(height = 14.dp)
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = SindhGold,
                            modifier = Modifier.size(62.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = BilingualStrings.heroTitleTop.get(language),
                            fontFamily = if (language == AppLanguage.SINDHI) MaterialTheme.typography.displayMedium.fontFamily else HeritageDisplayFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 30.sp,
                            letterSpacing = if (language == AppLanguage.SINDHI) 0.sp else 2.2.sp,
                            color = SindhGold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = BilingualStrings.heroTitleMain.get(language),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = WheatCream,
                            textAlign = TextAlign.Center
                        )
                        if (language == AppLanguage.SINDHI) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "AHMED KALHORO — THE HERO OF HAJI JAWAN KALHORO",
                                style = MaterialTheme.typography.labelSmall,
                                color = SindhGoldSoft,
                                textAlign = TextAlign.Center
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = BilingualStrings.heroCelebrationMsg.get(language),
                            style = MaterialTheme.typography.bodyLarge,
                            color = SandMuted,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(18.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatPill("9 / 9", BilingualStrings.levelsCleared.get(language), SindhGold, Modifier.weight(1f))
                            StatPill("${progress.heroScore}", BilingualStrings.scoreEarned.get(language), IndusTealLight, Modifier.weight(1f))
                        }

                        Spacer(Modifier.height(20.dp))
                        Button(
                            onClick = onReplayLevels,
                            modifier = Modifier.fillMaxWidth().height(54.dp).testTag("btn_celebration_levels"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SindhGold, contentColor = AjrakIndigoDark)
                        ) {
                            Icon(Icons.Filled.GridView, null)
                            Spacer(Modifier.width(8.dp))
                            Text(BilingualStrings.playFreeExplore.get(language), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onMainMenu,
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("btn_celebration_menu"),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, SindhGold.copy(alpha = 0.6f))
                        ) {
                            Icon(Icons.Filled.Home, null, tint = WheatCream)
                            Spacer(Modifier.width(8.dp))
                            Text(BilingualStrings.mainMenu.get(language), color = WheatCream)
                        }
                    }
                    AjrakBorderStrip(height = 12.dp)
                }
            }
        }
    }
}

@Composable
private fun StatPill(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = AjrakIndigo,
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = color)
            Text(label, style = MaterialTheme.typography.labelSmall, color = SandMuted, textAlign = TextAlign.Center)
        }
    }
}
