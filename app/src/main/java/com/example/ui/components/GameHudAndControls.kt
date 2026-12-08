package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsMma
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.BilingualStrings
import com.example.data.DialogueLine
import com.example.data.HudSnapshot
import com.example.data.InventoryState
import com.example.data.VehicleMode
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
import com.example.ui.theme.StaminaAmber
import com.example.ui.theme.SurfaceHudDark
import com.example.ui.theme.WheatCream
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Multi-touch virtual thumb joystick kept in LTR geometry for universal left-thumb feel.
 */
@Composable
fun VirtualJoystick(
    modifier: Modifier = Modifier,
    size: Dp = 128.dp,
    onMove: (x: Float, y: Float) -> Unit
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    var active by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(size)
            .testTag("virtual_joystick")
            .pointerInput(Unit) {
                val maxR = this.size.width * 0.36f
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    active = true
                    val center = Offset(this.size.width / 2f, this.size.height / 2f)

                    fun emit(pos: Offset) {
                        val dx = pos.x - center.x
                        val dy = pos.y - center.y
                        val dist = sqrt(dx * dx + dy * dy)
                        val clamped = min(dist, maxR)
                        val nx = if (dist > 0.001f) (dx / dist) * clamped else 0f
                        val ny = if (dist > 0.001f) (dy / dist) * clamped else 0f
                        knobOffset = Offset(nx, ny)
                        onMove((nx / maxR).coerceIn(-1f, 1f), (-ny / maxR).coerceIn(-1f, 1f))
                    }

                    emit(down.position)
                    var ptrId = down.id
                    while (true) {
                        val ev = awaitPointerEvent()
                        val change = ev.changes.firstOrNull { it.id == ptrId } ?: break
                        if (!change.pressed) break
                        change.consume()
                        emit(change.position)
                    }
                    active = false
                    knobOffset = Offset.Zero
                    onMove(0f, 0f)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            val outerR = this.size.width * 0.46f
            drawCircle(color = SurfaceHudDark.copy(alpha = if (active) 0.8f else 0.56f), radius = outerR, center = c)
            drawCircle(color = SindhGold.copy(alpha = if (active) 0.85f else 0.45f), radius = outerR, center = c, style = Stroke(width = 3f))
            // Cardinal hints
            val tickR = outerR * 0.72f
            drawCircle(WheatCream.copy(alpha = 0.25f), 4f, Offset(c.x, c.y - tickR))
            drawCircle(WheatCream.copy(alpha = 0.25f), 4f, Offset(c.x, c.y + tickR))
            drawCircle(WheatCream.copy(alpha = 0.25f), 4f, Offset(c.x - tickR, c.y))
            drawCircle(WheatCream.copy(alpha = 0.25f), 4f, Offset(c.x + tickR, c.y))
            // Thumb knob
            val kc = Offset(c.x + knobOffset.x, c.y + knobOffset.y)
            drawCircle(color = AjrakIndigo.copy(alpha = 0.9f), radius = outerR * 0.42f, center = kc)
            drawCircle(color = SindhGold, radius = outerR * 0.36f, center = kc)
        }
    }
}

/**
 * Live rotating circular village mini-map showing roads, canal, 6 landmarks, vehicles, enemies & objective beacon.
 */
@Composable
fun VillageMiniMap(
    hud: HudSnapshot,
    modifier: Modifier = Modifier,
    size: Dp = 88.dp
) {
    Surface(
        shape = CircleShape,
        color = SurfaceHudDark,
        border = BorderStroke(2.dp, SindhGold.copy(alpha = 0.75f)),
        modifier = modifier.size(size).testTag("hud_minimap")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            val r = this.size.width / 2f - 4f
            val scale = r / 68f
            val cosA = cos(hud.cameraYaw)
            val sinA = sin(hud.cameraYaw)

            fun toMap(wx: Float, wz: Float): Offset {
                val dx = (wx - hud.playerX) * scale
                val dz = (wz - hud.playerZ) * scale
                val rx = dx * cosA - dz * sinA
                val ry = dx * sinA + dz * cosA
                return Offset(c.x + rx, c.y + ry)
            }

            // Canal strip & main crossroad indicators
            drawLine(
                color = Color(0xFF28969C).copy(alpha = 0.65f),
                start = toMap(54f, -80f),
                end = toMap(54f, 80f),
                strokeWidth = 6f
            )
            drawLine(
                color = Color(0xFFCBA877).copy(alpha = 0.45f),
                start = toMap(0f, -65f),
                end = toMap(0f, 65f),
                strokeWidth = 4f
            )
            drawLine(
                color = Color(0xFFCBA877).copy(alpha = 0.45f),
                start = toMap(-65f, 0f),
                end = toMap(72f, 0f),
                strokeWidth = 4f
            )

            // Blips clamped to circular edge
            hud.blips.forEach { b ->
                val raw = toMap(b.x, b.z)
                val vx = raw.x - c.x
                val vy = raw.y - c.y
                val d = sqrt(vx * vx + vy * vy)
                val pos = if (d > r - 4f && d > 0.01f) {
                    Offset(c.x + (vx / d) * (r - 4f), c.y + (vy / d) * (r - 4f))
                } else raw

                when (b.type) {
                    "target" -> {
                        drawCircle(SindhGold.copy(alpha = 0.35f), 8.5f, pos)
                        drawCircle(SindhGold, 4.8f, pos)
                    }
                    "enemy" -> drawCircle(HealthLowRed, 4.5f, pos)
                    "vehicle" -> drawCircle(IndusTealLight, 3.6f, pos)
                    else -> drawCircle(WheatCream.copy(alpha = 0.75f), 3.0f, pos)
                }
            }

            // Ahmed's directional triangle at center
            val arrow = Path().apply {
                moveTo(c.x, c.y - 7f)
                lineTo(c.x + 5.5f, c.y + 6f)
                lineTo(c.x, c.y + 3f)
                lineTo(c.x - 5.5f, c.y + 6f)
                close()
            }
            drawPath(arrow, color = AjrakCrimsonBright)
            drawPath(arrow, color = WheatCream, style = Stroke(width = 1.2f))
        }
    }
}

@Composable
fun TopGameHud(
    language: AppLanguage,
    hud: HudSnapshot,
    masterSound: Boolean,
    showInventory: Boolean,
    onToggleInventory: () -> Unit,
    onCycleCamera: () -> Unit,
    onCycleTime: () -> Unit,
    onCycleWeather: () -> Unit,
    onToggleSound: () -> Unit,
    onPause: () -> Unit,
    onUseMedkit: () -> Unit,
    modifier: Modifier = Modifier
) {
    var objectivesExpanded by remember { mutableStateOf(true) }
    val zoneName = if (language == AppLanguage.SINDHI) hud.currentZoneSd else hud.currentZoneEn
    val hpFrac = (hud.health / hud.maxHealth.toFloat()).coerceIn(0f, 1f)
    val stFrac = (hud.stamina / hud.maxStamina.toFloat()).coerceIn(0f, 1f)

    Column(modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // Left: Health, Stamina & Mission Tracker
            Column(
                modifier = Modifier.weight(1f, fill = false).widthIn(max = 260.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceHudDark,
                    border = BorderStroke(1.dp, SindhGold.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "L${hud.levelNumber} • $zoneName",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = SindhGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${hud.score}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SindhGoldSoft
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        // HP bar
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(BilingualStrings.health.get(language), style = MaterialTheme.typography.labelSmall, color = WheatCream, modifier = Modifier.width(24.dp))
                            LinearProgressIndicator(
                                progress = { hpFrac },
                                modifier = Modifier.weight(1f).height(7.dp).clip(RoundedCornerShape(50)),
                                color = if (hpFrac > 0.3f) HealthGreen else HealthLowRed,
                                trackColor = Color(0x44FFFFFF)
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        // Stamina bar
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(BilingualStrings.stamina.get(language), style = MaterialTheme.typography.labelSmall, color = SandMuted, modifier = Modifier.width(24.dp))
                            LinearProgressIndicator(
                                progress = { stFrac },
                                modifier = Modifier.weight(1f).height(5.dp).clip(RoundedCornerShape(50)),
                                color = StaminaAmber,
                                trackColor = Color(0x33FFFFFF)
                            )
                        }
                    }
                }

                // Compact collapsible Mission Objectives card with compass distance
                if (hud.objectives.isNotEmpty()) {
                    val doneCount = hud.objectives.count { it.completed }
                    Surface(
                        onClick = { objectivesExpanded = !objectivesExpanded },
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceHudDark,
                        border = BorderStroke(1.dp, SindhGold.copy(alpha = 0.35f)),
                        modifier = Modifier.testTag("hud_objectives_card")
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (hud.targetAngleRad != null) {
                                        Icon(
                                            imageVector = Icons.Filled.Navigation,
                                            contentDescription = null,
                                            tint = SindhGold,
                                            modifier = Modifier
                                                .size(15.dp)
                                                .rotate((hud.targetAngleRad * 180f / PI.toFloat()))
                                        )
                                        Spacer(Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = "${BilingualStrings.objectives.get(language)} ($doneCount/${hud.objectives.size})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SindhGoldSoft
                                    )
                                    if (hud.targetDistanceM != null) {
                                        Text(
                                            text = " • ${hud.targetDistanceM}m",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = IndusTealLight
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = if (objectivesExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = SandMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            AnimatedVisibility(visible = objectivesExpanded) {
                                Column(
                                    modifier = Modifier.padding(top = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    hud.objectives.forEach { obj ->
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = if (obj.completed) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                                contentDescription = null,
                                                tint = if (obj.completed) HealthGreen else SindhGold,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(Modifier.width(5.dp))
                                            val suffix = if (obj.target > 1) " (${obj.current}/${obj.target})" else ""
                                            Text(
                                                text = obj.label(language) + suffix,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (obj.completed) SandMuted.copy(alpha = 0.6f) else WheatCream,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.width(8.dp))

            // Right: Mini-map + Compact Action Icons
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    HudIconChip(
                        icon = Icons.Filled.WbSunny,
                        cd = stringResource(R.string.cd_time_cycle),
                        label = BilingualStrings.timeOfDay(hud.timeHour, language),
                        onClick = onCycleTime,
                        tag = "btn_hud_time"
                    )
                    HudIconButton(
                        icon = Icons.Filled.Cloud,
                        cd = stringResource(R.string.cd_weather_cycle),
                        tint = if (hud.weatherMode == WeatherMode.CLEAR) SandMuted else IndusTealLight,
                        onClick = onCycleWeather,
                        tag = "btn_hud_weather"
                    )
                    HudIconButton(
                        icon = Icons.Filled.CameraAlt,
                        cd = stringResource(R.string.cd_camera_mode),
                        onClick = onCycleCamera,
                        tag = "btn_hud_camera"
                    )
                    HudIconButton(
                        icon = Icons.Filled.Backpack,
                        cd = stringResource(R.string.cd_inventory_toggle),
                        tint = if (showInventory) SindhGold else WheatCream,
                        onClick = onToggleInventory,
                        tag = "btn_hud_inventory"
                    )
                    HudIconButton(
                        icon = if (masterSound) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                        cd = stringResource(R.string.cd_audio_mute),
                        onClick = onToggleSound,
                        tag = "btn_hud_mute"
                    )
                    HudIconButton(
                        icon = Icons.Filled.Pause,
                        cd = stringResource(R.string.cd_pause_button),
                        tint = SindhGold,
                        onClick = onPause,
                        tag = "btn_hud_pause"
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (hud.vehicleMode != VehicleMode.FOOT) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceHudDark,
                            border = BorderStroke(1.dp, IndusTealLight.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.DirectionsBike, null, tint = IndusTealLight, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("${hud.speedKmh} km/h", style = MaterialTheme.typography.labelMedium, color = WheatCream)
                            }
                        }
                    }
                    VillageMiniMap(hud = hud, size = 80.dp)
                }
            }
        }

        // Expandable Inventory Bar
        AnimatedVisibility(visible = showInventory) {
            InventoryStrip(
                language = language,
                inv = hud.inventory,
                canHeal = hud.health < hud.maxHealth && hud.inventory.medkits > 0,
                onUseMedkit = onUseMedkit,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        // Dynamic toast notification banner
        val toastText = if (language == AppLanguage.SINDHI) hud.toastSd else hud.toastEn
        AnimatedVisibility(visible = toastText.isNotBlank()) {
            Box(modifier = Modifier.fillMaxWidth().padding(top = 6.dp), contentAlignment = Alignment.Center) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = AjrakIndigo.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, SindhGold)
                ) {
                    Text(
                        text = toastText,
                        style = MaterialTheme.typography.labelLarge,
                        color = SindhGoldSoft,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun InventoryStrip(
    language: AppLanguage,
    inv: InventoryState,
    canHeal: Boolean,
    onUseMedkit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceHudDark,
        border = BorderStroke(1.dp, SindhGold.copy(alpha = 0.5f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            InvBadge(BilingualStrings.itemWheat.get(language), inv.wheat, SindhGold)
            InvBadge(BilingualStrings.itemSeeds.get(language), inv.seeds, HealthGreen)
            InvBadge(BilingualStrings.itemFeed.get(language), inv.goatFeed, Color(0xFFD99B52))
            InvBadge(BilingualStrings.itemMilk.get(language), inv.milk, WheatCream)
            Surface(
                onClick = { if (canHeal) onUseMedkit() },
                shape = RoundedCornerShape(10.dp),
                color = if (canHeal) HealthGreen.copy(alpha = 0.25f) else Color.Transparent,
                border = if (canHeal) BorderStroke(1.dp, HealthGreen) else null,
                modifier = Modifier.testTag("btn_use_medkit")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.LocalHospital, null, tint = if (canHeal) HealthGreen else HealthLowRed, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("${inv.medkits}", style = MaterialTheme.typography.labelLarge, color = WheatCream)
                }
            }
        }
    }
}

@Composable
private fun InvBadge(label: String, count: Int, tint: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("$count", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = tint)
        Text(label, style = MaterialTheme.typography.labelSmall, color = SandMuted)
    }
}

@Composable
private fun HudIconButton(
    icon: ImageVector,
    cd: String,
    tint: Color = WheatCream,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = SurfaceHudDark,
        border = BorderStroke(1.dp, SindhGold.copy(alpha = 0.4f)),
        modifier = Modifier.size(40.dp).testTag(tag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, cd, tint = tint, modifier = Modifier.size(19.dp))
        }
    }
}

@Composable
private fun HudIconChip(
    icon: ImageVector,
    cd: String,
    label: String,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = SurfaceHudDark,
        border = BorderStroke(1.dp, SindhGold.copy(alpha = 0.4f)),
        modifier = Modifier.height(40.dp).testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, cd, tint = SindhGold, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = WheatCream)
        }
    }
}

@Composable
fun BottomTouchControls(
    language: AppLanguage,
    hud: HudSnapshot,
    isRunActive: Boolean,
    onJoystick: (Float, Float) -> Unit,
    onToggleRun: () -> Unit,
    onJump: () -> Unit,
    onInteract: () -> Unit,
    onPunch: () -> Unit,
    onKick: () -> Unit,
    onBlockChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val prompt = if (language == AppLanguage.SINDHI) hud.interactPromptSd else hud.interactPromptEn
    val inVehicle = hud.vehicleMode != VehicleMode.FOOT

    // Force LTR layout for gamepad muscle memory (joystick always left, actions always right)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            // Left thumb joystick + Run toggle pill
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    onClick = onToggleRun,
                    shape = RoundedCornerShape(50),
                    color = if (isRunActive) SindhGold else SurfaceHudDark,
                    border = BorderStroke(1.5.dp, if (isRunActive) WheatCream else SindhGold.copy(alpha = 0.55f)),
                    modifier = Modifier.height(40.dp).testTag("btn_ctrl_run")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.DirectionsRun,
                            contentDescription = null,
                            tint = if (isRunActive) AjrakIndigoDark else SindhGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (inVehicle) BilingualStrings.boost.get(language) else BilingualStrings.run.get(language),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isRunActive) AjrakIndigoDark else WheatCream
                        )
                    }
                }
                VirtualJoystick(size = 126.dp, onMove = onJoystick)
            }

            // Right-side action & combat cluster
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Dynamic context Interact button when near NPC, house, vehicle, farm plot, goat, library or bed
                AnimatedVisibility(visible = prompt.isNotBlank()) {
                    Button(
                        onClick = onInteract,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SindhGold,
                            contentColor = AjrakIndigoDark
                        ),
                        border = BorderStroke(2.dp, WheatCream),
                        modifier = Modifier.height(50.dp).testTag("btn_ctrl_interact_prompt")
                    ) {
                        Icon(Icons.Filled.TouchApp, null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(prompt, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }
                }

                if (!inVehicle) {
                    // Upper row: Block (hold) & Kick
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(if (hud.isBlocking) IndusTealLight else SurfaceHudDark)
                                .border(1.5.dp, IndusTealLight, CircleShape)
                                .testTag("btn_ctrl_block")
                                .pointerInput(Unit) {
                                    awaitEachGesture {
                                        awaitFirstDown()
                                        onBlockChange(true)
                                        waitForUpOrCancellation()
                                        onBlockChange(false)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Filled.Shield, BilingualStrings.block.get(language), tint = if (hud.isBlocking) AjrakIndigoDark else IndusTealLight, modifier = Modifier.size(18.dp))
                                Text(BilingualStrings.block.get(language), fontSize = 8.sp, fontWeight = FontWeight.Bold, color = if (hud.isBlocking) AjrakIndigoDark else WheatCream)
                            }
                        }

                        RoundActionBtn(
                            label = BilingualStrings.kick.get(language),
                            icon = Icons.Filled.SportsMma,
                            bg = AjrakCrimsonBright.copy(alpha = 0.88f),
                            border = SindhGold,
                            onClick = onKick,
                            size = 54.dp,
                            tag = "btn_ctrl_kick"
                        )
                    }
                    // Lower row: Punch & Jump
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        RoundActionBtn(
                            label = BilingualStrings.punch.get(language),
                            icon = Icons.Filled.SportsMma,
                            bg = AjrakCrimsonBright,
                            border = WheatCream,
                            onClick = onPunch,
                            size = 62.dp,
                            tag = "btn_ctrl_punch"
                        )
                        RoundActionBtn(
                            label = BilingualStrings.jump.get(language),
                            icon = Icons.Filled.KeyboardArrowUp,
                            bg = SurfaceHudDark,
                            border = SindhGold,
                            onClick = onJump,
                            size = 56.dp,
                            tag = "btn_ctrl_jump"
                        )
                    }
                } else {
                    // Vehicle controls: Horn/Jump & Dismount
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        RoundActionBtn(
                            label = if (hud.vehicleMode == VehicleMode.HORSE) BilingualStrings.jump.get(language) else BilingualStrings.horn.get(language),
                            icon = if (hud.vehicleMode == VehicleMode.HORSE) Icons.Filled.KeyboardArrowUp else Icons.Filled.NotificationsActive,
                            bg = SurfaceHudDark,
                            border = IndusTealLight,
                            onClick = onJump,
                            size = 58.dp,
                            tag = "btn_ctrl_vehicle_horn"
                        )
                        RoundActionBtn(
                            label = BilingualStrings.dismount.get(language),
                            icon = Icons.Filled.TouchApp,
                            bg = AjrakCrimsonBright,
                            border = SindhGold,
                            onClick = onInteract,
                            size = 60.dp,
                            tag = "btn_ctrl_dismount"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoundActionBtn(
    label: String,
    icon: ImageVector,
    bg: Color,
    border: Color,
    onClick: () -> Unit,
    size: Dp,
    tag: String
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = bg,
        border = BorderStroke(1.8.dp, border),
        modifier = Modifier.size(size).testTag(tag)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, label, tint = WheatCream, modifier = Modifier.size(20.dp))
            Text(label, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = WheatCream, maxLines = 1)
        }
    }
}

@Composable
fun DialogueSubtitleCard(
    language: AppLanguage,
    line: DialogueLine,
    remainingCount: Int,
    onReplay: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = speakerAccentColor(line.speakerId)
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = AjrakIndigoDark.copy(alpha = 0.94f),
        border = BorderStroke(1.8.dp, accent),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("dialogue_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = accent.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, accent)
                ) {
                    Text(
                        text = line.speaker(language),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = accent,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = onReplay,
                        shape = RoundedCornerShape(50),
                        color = AjrakIndigo,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
                        modifier = Modifier.height(40.dp).testTag("btn_dialogue_replay")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VolumeUp,
                                contentDescription = stringResource(R.string.cd_voice_replay),
                                tint = accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(BilingualStrings.replayVoice.get(language), style = MaterialTheme.typography.labelSmall, color = WheatCream)
                        }
                    }

                    Button(
                        onClick = onNext,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SindhGold, contentColor = AjrakIndigoDark),
                        modifier = Modifier.height(40.dp).testTag("btn_dialogue_next")
                    ) {
                        Text(
                            text = if (remainingCount > 1) BilingualStrings.next.get(language) else BilingualStrings.close.get(language),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = line.text(language),
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium, fontSize = 17.sp),
                color = WheatCream
            )
        }
    }
}
