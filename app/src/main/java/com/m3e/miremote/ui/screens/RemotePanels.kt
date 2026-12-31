package com.m3e.miremote.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.BrightnessLow
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Input
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WindPower
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.m3e.miremote.data.RemoteCatalog
import com.m3e.miremote.data.RemoteStore
import com.m3e.miremote.ir.IrEngine
import com.m3e.miremote.ui.components.MorphRemoteButton
import com.m3e.miremote.ui.theme.LocalRemoteExtras
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * Full-screen Remote Panel host with zero noisy toast popups (subtle LED flash indicator instead),
 * quick Config/Protocol switcher, and small leading icons beside EVERY feature button!
 */
@Composable
fun RemotePanelHost(
    initialRemote: RemoteStore.SavedRemote,
    ir: IrEngine,
    haptics: Boolean,
    onBack: () -> Unit,
    onRemoteChanged: (RemoteStore.SavedRemote) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val cat = RemoteCatalog.getCategory(initialRemote.categoryId)
    val sets = remember(initialRemote.categoryId, initialRemote.brand) {
        RemoteCatalog.getCodeSets(initialRemote.categoryId, initialRemote.brand)
    }

    var remote by remember(initialRemote.id) { mutableStateOf(initialRemote.snapshot()) }
    var txPulse by remember { mutableIntStateOf(0) }
    var ledLit by remember { mutableStateOf(false) }

    LaunchedEffect(txPulse) {
        if (txPulse > 0) {
            ledLit = true
            delay(100)
            ledLit = false
        }
    }
    val ledColor by animateColorAsState(if (ledLit) cs.primary else cs.outlineVariant.copy(alpha = 0.45f), label = "txLed")

    val curSet = sets[remote.codeSetIndex.coerceIn(sets.indices)]

    fun fireKey(key: String) {
        ir.sendCommand(curSet.protocol, curSet.address, curSet.cmd(key))
        txPulse++
    }

    fun updateState(block: (RemoteStore.SavedRemote) -> RemoteStore.SavedRemote) {
        val next = block(remote)
        remote = next
        onRemoteChanged(next)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header Bar with silent IR LED pulse
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    remote.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${remote.brand} · ${curSet.name} (${remote.codeSetIndex + 1}/${sets.size})",
                    style = MaterialTheme.typography.labelSmall,
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(ledColor))
            Spacer(Modifier.width(6.dp))
            if (sets.size > 1) {
                IconButton(onClick = {
                    updateState { it.copy(codeSetIndex = (it.codeSetIndex - 1 + sets.size) % sets.size) }
                }) { Icon(Icons.Rounded.ChevronLeft, contentDescription = "Prev config") }
                IconButton(onClick = {
                    updateState { it.copy(codeSetIndex = (it.codeSetIndex + 1) % sets.size) }
                }) { Icon(Icons.Rounded.ChevronRight, contentDescription = "Next config") }
            }
        }

        // Body Panel
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (cat.panelType) {
                "ac" -> AcRemotePanel(
                    remote = remote,
                    curSet = curSet,
                    ir = ir,
                    haptics = haptics,
                    onPulse = { txPulse++ },
                    onUpdate = { updateState(it) }
                )
                "fan" -> FanRemotePanel(haptics, ::fireKey)
                "media" -> MediaRemotePanel(haptics, ::fireKey)
                "camera" -> CameraRemotePanel(haptics, ::fireKey)
                "light" -> RgbLightPanel(haptics, ::fireKey)
                "heater" -> HeaterRemotePanel(haptics, ::fireKey)
                "vacuum" -> VacuumRemotePanel(haptics, ::fireKey)
                "plug" -> SmartPlugPanel(haptics, ::fireKey)
                "custom" -> CustomRemotePanel(
                    remote = remote,
                    ir = ir,
                    haptics = haptics,
                    onPulse = { txPulse++ },
                    onUpdate = { updateState(it) }
                )
                else -> TvRemotePanel(haptics, ::fireKey)
            }
        }
    }
}

// =========================================================================
// 1. Complete Midea / Smart AC Panel (ALL features with small leading icons)
// =========================================================================
@Composable
private fun AcRemotePanel(
    remote: RemoteStore.SavedRemote,
    curSet: RemoteCatalog.CodeSet,
    ir: IrEngine,
    haptics: Boolean,
    onPulse: () -> Unit,
    onUpdate: ((RemoteStore.SavedRemote) -> RemoteStore.SavedRemote) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val ex = LocalRemoteExtras.current
    val modes = listOf(
        "Auto" to Icons.Rounded.AutoMode,
        "Cool" to Icons.Rounded.AcUnit,
        "Dry" to Icons.Rounded.WaterDrop,
        "Fan" to Icons.Rounded.WindPower,
        "Heat" to Icons.Rounded.WbSunny
    )
    val fanLabels = listOf("Auto", "Low", "Med", "High")
    val dirLabels = listOf("Auto", "Up", "Mid", "Down", "Fixed")
    val isMideaFamily = curSet.protocol.startsWith("MIDEA") || curSet.protocol == "COOLIX_M2"

    fun sendState(r: RemoteStore.SavedRemote) {
        ir.sendAcByProtocol(
            curSet.protocol, r.brand, r.acPower, r.acTemp, r.acMode, r.acFan,
            r.acSwing, r.acHSwing, r.acDir, r.acTurbo, r.acEco, r.acSleep,
            r.acFresh, r.acLedOff
        )
        onPulse()
    }

    fun sendSpecial(feature: String, r: RemoteStore.SavedRemote) {
        if (isMideaFamily) ir.sendMideaSpecial(curSet.protocol, feature)
        else sendState(r)
        onPulse()
    }

    val shownTemp = if (remote.acFahrenheit) "${(remote.acTemp * 9.0 / 5.0 + 32).roundToInt()}°F" else "${remote.acTemp}°C"

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // LCD Status Display Card
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = if (remote.acPower) cs.primaryContainer else cs.surfaceContainerHigh),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(modes[remote.acMode.coerceIn(0, 4)].second, contentDescription = null, modifier = Modifier.size(18.dp),
                            tint = if (remote.acPower) cs.onPrimaryContainer else cs.onSurfaceVariant)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (remote.acPower) "${modes[remote.acMode.coerceIn(0, 4)].first} · Fan ${fanLabels[remote.acFan.coerceIn(0, 3)]}" else "Standby (OFF)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (remote.acPower) cs.onPrimaryContainer else cs.onSurfaceVariant
                        )
                    }
                    Text(
                        if (remote.acFahrenheit) "°F" else "°C",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = cs.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(cs.surfaceContainerLowest.copy(alpha = 0.7f))
                            .clickable { onUpdate { it.copy(acFahrenheit = !it.acFahrenheit) } }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = if (remote.acPower) shownTemp else "--°",
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (remote.acPower) cs.onPrimaryContainer else cs.onSurfaceVariant.copy(alpha = 0.4f)
                    )
                    MorphRemoteButton(
                        modifier = Modifier.size(64.dp),
                        bgColor = if (remote.acPower) ex.powerRed else cs.surfaceContainerLowest,
                        fgColor = if (remote.acPower) Color.White else ex.powerRed,
                        icon = Icons.Rounded.PowerSettingsNew,
                        iconSize = 30.dp,
                        restRadius = 32.dp,
                        pressedRadius = 16.dp,
                        haptics = haptics,
                        onClick = {
                            onUpdate {
                                val next = it.copy(acPower = !it.acPower)
                                sendState(next)
                                next
                            }
                        }
                    )
                }
                if (remote.acTimerHrs > 0) {
                    Spacer(Modifier.height(4.dp))
                    Text("Timer: ${remote.acTimerHrs}h", style = MaterialTheme.typography.labelSmall, color = cs.primary)
                }
            }
        }

        // Temp - / +
        Row(modifier = Modifier.fillMaxWidth().height(56.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MorphRemoteButton(
                modifier = Modifier.weight(1f).height(56.dp),
                bgColor = cs.secondaryContainer, fgColor = cs.onSecondaryContainer,
                icon = Icons.Rounded.Remove, label = "Cooler", fontSize = 15.sp,
                haptics = haptics,
                onClick = {
                    onUpdate {
                        val next = it.copy(acPower = true, acTemp = (it.acTemp - 1).coerceAtLeast(16))
                        sendState(next)
                        next
                    }
                }
            )
            MorphRemoteButton(
                modifier = Modifier.weight(1f).height(56.dp),
                bgColor = cs.secondaryContainer, fgColor = cs.onSecondaryContainer,
                icon = Icons.Rounded.Add, label = "Warmer", fontSize = 15.sp,
                haptics = haptics,
                onClick = {
                    onUpdate {
                        val next = it.copy(acPower = true, acTemp = (it.acTemp + 1).coerceAtMost(30))
                        sendState(next)
                        next
                    }
                }
            )
        }

        // Mode row (with leading icons!)
        Row(modifier = Modifier.fillMaxWidth().height(46.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            modes.forEachIndexed { idx, (label, icon) ->
                val active = remote.acPower && remote.acMode == idx
                MorphRemoteButton(
                    modifier = Modifier.weight(1f).height(46.dp),
                    bgColor = if (active) cs.primary else cs.surfaceContainerHigh,
                    fgColor = if (active) cs.onPrimary else cs.onSurface,
                    icon = icon, label = label, iconSize = 15.dp, fontSize = 11.sp,
                    restRadius = 20.dp, pressedRadius = 10.dp, haptics = haptics,
                    onClick = {
                        onUpdate {
                            val next = it.copy(acPower = true, acMode = idx)
                            sendState(next)
                            next
                        }
                    }
                )
            }
        }

        // Fan Speed + Direction
        Row(modifier = Modifier.fillMaxWidth().height(48.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MorphRemoteButton(
                modifier = Modifier.weight(1f).height(48.dp),
                bgColor = cs.surfaceContainerHigh, fgColor = cs.onSurface,
                icon = Icons.Rounded.Air, label = "Fan: ${fanLabels[remote.acFan.coerceIn(0, 3)]}",
                haptics = haptics,
                onClick = {
                    onUpdate {
                        val next = it.copy(acPower = true, acFan = (it.acFan + 1) % 4)
                        sendState(next)
                        next
                    }
                }
            )
            MorphRemoteButton(
                modifier = Modifier.weight(1f).height(48.dp),
                bgColor = cs.surfaceContainerHigh, fgColor = cs.onSurface,
                icon = Icons.Rounded.Navigation, label = "Dir: ${dirLabels[remote.acDir.coerceIn(0, 4)]}",
                haptics = haptics,
                onClick = {
                    onUpdate {
                        val next = it.copy(acPower = true, acDir = (it.acDir + 1) % 5)
                        sendSpecial("DIR", next)
                        next
                    }
                }
            )
        }

        // V-Swing & H-Swing
        Row(modifier = Modifier.fillMaxWidth().height(48.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FeatureToggleBtn(Modifier.weight(1f), "V-Swing", Icons.Rounded.SwapVert, remote.acSwing, haptics) {
                onUpdate { val n = it.copy(acSwing = !it.acSwing); sendSpecial("SWING", n); n }
            }
            FeatureToggleBtn(Modifier.weight(1f), "H-Swing", Icons.Rounded.SwapHoriz, remote.acHSwing, haptics) {
                onUpdate { val n = it.copy(acHSwing = !it.acHSwing); sendSpecial("HSWING", n); n }
            }
        }

        // Extra Midea / Smart AC Features Grid (every button has its own leading icon!)
        Row(modifier = Modifier.fillMaxWidth().height(46.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FeatureToggleBtn(Modifier.weight(1f), "Turbo", Icons.Rounded.Bolt, remote.acTurbo, haptics) {
                onUpdate { val n = it.copy(acTurbo = !it.acTurbo); sendSpecial("TURBO", n); n }
            }
            FeatureToggleBtn(Modifier.weight(1f), "Eco", Icons.Rounded.Eco, remote.acEco, haptics) {
                onUpdate { val n = it.copy(acEco = !it.acEco); sendSpecial("ECO", n); n }
            }
            FeatureToggleBtn(Modifier.weight(1f), "Sleep", Icons.Rounded.Bedtime, remote.acSleep, haptics) {
                onUpdate { val n = it.copy(acSleep = !it.acSleep); sendSpecial("SLEEP", n); n }
            }
        }
        Row(modifier = Modifier.fillMaxWidth().height(46.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FeatureToggleBtn(Modifier.weight(1f), "Fresh", Icons.Rounded.AutoAwesome, remote.acFresh, haptics) {
                onUpdate { val n = it.copy(acFresh = !it.acFresh); sendSpecial("FRESH", n); n }
            }
            FeatureToggleBtn(Modifier.weight(1f), "Clean", Icons.Rounded.CleaningServices, false, haptics) {
                sendSpecial("CLEAN", remote)
            }
            FeatureToggleBtn(Modifier.weight(1f), "LED", Icons.Rounded.VisibilityOff, remote.acLedOff, haptics) {
                onUpdate { val n = it.copy(acLedOff = !it.acLedOff); sendSpecial("LED", n); n }
            }
        }
        Row(modifier = Modifier.fillMaxWidth().height(46.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FeatureToggleBtn(Modifier.weight(1f), "Breeze", Icons.Rounded.WindPower, remote.acBreeze, haptics) {
                onUpdate { val n = it.copy(acBreeze = !it.acBreeze); sendSpecial("BREEZE", n); n }
            }
            FeatureToggleBtn(Modifier.weight(1f), "Quiet", Icons.AutoMirrored.Rounded.VolumeOff, remote.acQuiet, haptics) {
                onUpdate { val n = it.copy(acQuiet = !it.acQuiet); sendSpecial("QUIET", n); n }
            }
            FeatureToggleBtn(Modifier.weight(1f), "Follow", Icons.Rounded.MyLocation, remote.acFollow, haptics) {
                onUpdate { val n = it.copy(acFollow = !it.acFollow); sendSpecial("FOLLOW", n); n }
            }
        }

        // Timer 0..24h cycle
        Row(modifier = Modifier.fillMaxWidth().height(46.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MorphRemoteButton(
                modifier = Modifier.weight(1f).height(46.dp),
                bgColor = if (remote.acTimerHrs > 0) cs.tertiaryContainer else cs.surfaceContainerHigh,
                fgColor = if (remote.acTimerHrs > 0) cs.onTertiaryContainer else cs.onSurface,
                icon = Icons.Rounded.Schedule,
                label = if (remote.acTimerHrs == 0) "Timer Off" else "Timer ${remote.acTimerHrs}h",
                haptics = haptics,
                onClick = {
                    onUpdate {
                        val nextHrs = when {
                            it.acTimerHrs < 4 -> it.acTimerHrs + 1
                            it.acTimerHrs < 24 -> it.acTimerHrs + 2
                            else -> 0
                        }
                        val n = it.copy(acTimerHrs = nextHrs)
                        sendState(n)
                        n
                    }
                }
            )
            MorphRemoteButton(
                modifier = Modifier.weight(1f).height(46.dp),
                bgColor = cs.surfaceContainerHigh, fgColor = cs.onSurface,
                icon = Icons.Rounded.Timer, label = "Reset Timer",
                haptics = haptics,
                onClick = { onUpdate { val n = it.copy(acTimerHrs = 0); sendState(n); n } }
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun FeatureToggleBtn(
    modifier: Modifier,
    label: String,
    icon: ImageVector,
    active: Boolean,
    haptics: Boolean,
    onClick: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    MorphRemoteButton(
        modifier = modifier.height(46.dp),
        bgColor = if (active) cs.tertiaryContainer else cs.surfaceContainerHigh,
        fgColor = if (active) cs.onTertiaryContainer else cs.onSurface,
        icon = icon, label = label, iconSize = 16.dp, fontSize = 12.sp,
        restRadius = 18.dp, pressedRadius = 10.dp, haptics = haptics, onClick = onClick
    )
}

// =========================================================================
// 2. TV / STB / Smart Box / Projector / Monitor Panel
// =========================================================================
@Composable
private fun TvRemotePanel(haptics: Boolean, fire: (String) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val ex = LocalRemoteExtras.current
    var showNumpad by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Power / Source / Mute
        Row(modifier = Modifier.fillMaxWidth().height(54.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MorphRemoteButton(Modifier.weight(1f).height(54.dp), cs.errorContainer, ex.powerRed, "Power", Icons.Rounded.PowerSettingsNew, haptics = haptics) { fire("POWER") }
            MorphRemoteButton(Modifier.weight(1f).height(54.dp), cs.surfaceContainerHigh, cs.onSurface, "Source", Icons.Rounded.Input, haptics = haptics) { fire("SOURCE") }
            MorphRemoteButton(Modifier.weight(1f).height(54.dp), cs.surfaceContainerHigh, cs.onSurface, "Mute", Icons.AutoMirrored.Rounded.VolumeOff, haptics = haptics) { fire("MUTE") }
        }

        // Vol + D-Pad / Channel
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(modifier = Modifier.weight(0.24f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MorphRemoteButton(Modifier.fillMaxWidth().height(64.dp), cs.secondaryContainer, cs.onSecondaryContainer, "VOL+", Icons.AutoMirrored.Rounded.VolumeUp, iconSize = 16.dp, fontSize = 11.sp, haptics = haptics) { fire("VOL_UP") }
                MorphRemoteButton(Modifier.fillMaxWidth().height(64.dp), cs.secondaryContainer, cs.onSecondaryContainer, "VOL−", Icons.AutoMirrored.Rounded.VolumeDown, iconSize = 16.dp, fontSize = 11.sp, haptics = haptics) { fire("VOL_DOWN") }
            }
            // Expressive D-pad circle
            Box(
                modifier = Modifier.size(168.dp).clip(CircleShape).background(cs.surfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                MorphRemoteButton(Modifier.align(Alignment.TopCenter).padding(top = 6.dp).size(48.dp), Color.Transparent, cs.onSurface, icon = Icons.Rounded.KeyboardArrowUp, iconSize = 28.dp, haptics = haptics) { fire("UP") }
                MorphRemoteButton(Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp).size(48.dp), Color.Transparent, cs.onSurface, icon = Icons.Rounded.KeyboardArrowDown, iconSize = 28.dp, haptics = haptics) { fire("DOWN") }
                MorphRemoteButton(Modifier.align(Alignment.CenterStart).padding(start = 6.dp).size(48.dp), Color.Transparent, cs.onSurface, icon = Icons.Rounded.KeyboardArrowLeft, iconSize = 28.dp, haptics = haptics) { fire("LEFT") }
                MorphRemoteButton(Modifier.align(Alignment.CenterEnd).padding(end = 6.dp).size(48.dp), Color.Transparent, cs.onSurface, icon = Icons.Rounded.KeyboardArrowRight, iconSize = 28.dp, haptics = haptics) { fire("RIGHT") }
                MorphRemoteButton(Modifier.size(64.dp), cs.primary, cs.onPrimary, "OK", fontSize = 16.sp, restRadius = 32.dp, haptics = haptics) { fire("OK") }
            }
            Column(modifier = Modifier.weight(0.24f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MorphRemoteButton(Modifier.fillMaxWidth().height(64.dp), cs.tertiaryContainer, cs.onTertiaryContainer, "CH+", Icons.Rounded.KeyboardArrowUp, iconSize = 16.dp, fontSize = 11.sp, haptics = haptics) { fire("CH_UP") }
                MorphRemoteButton(Modifier.fillMaxWidth().height(64.dp), cs.tertiaryContainer, cs.onTertiaryContainer, "CH−", Icons.Rounded.KeyboardArrowDown, iconSize = 16.dp, fontSize = 11.sp, haptics = haptics) { fire("CH_DOWN") }
            }
        }

        // Nav row
        Row(modifier = Modifier.fillMaxWidth().height(46.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MorphRemoteButton(Modifier.weight(1f).height(46.dp), cs.surfaceContainerHigh, cs.onSurface, "Back", Icons.AutoMirrored.Rounded.ArrowBack, haptics = haptics) { fire("BACK") }
            MorphRemoteButton(Modifier.weight(1f).height(46.dp), cs.surfaceContainerHigh, cs.onSurface, "Home", Icons.Rounded.Home, haptics = haptics) { fire("HOME") }
            MorphRemoteButton(Modifier.weight(1f).height(46.dp), cs.surfaceContainerHigh, cs.onSurface, "Menu", Icons.Rounded.Menu, haptics = haptics) { fire("MENU") }
        }

        // Media transport
        Row(modifier = Modifier.fillMaxWidth().height(46.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MorphRemoteButton(Modifier.weight(1f).height(46.dp), cs.surfaceContainer, cs.onSurface, icon = Icons.Rounded.FastRewind, haptics = haptics) { fire("REW") }
            MorphRemoteButton(Modifier.weight(1f).height(46.dp), cs.surfaceContainer, cs.onSurface, icon = Icons.Rounded.PlayArrow, haptics = haptics) { fire("PLAY") }
            MorphRemoteButton(Modifier.weight(1f).height(46.dp), cs.surfaceContainer, cs.onSurface, icon = Icons.Rounded.Pause, haptics = haptics) { fire("PAUSE") }
            MorphRemoteButton(Modifier.weight(1f).height(46.dp), cs.surfaceContainer, cs.onSurface, icon = Icons.Rounded.Stop, haptics = haptics) { fire("STOP") }
            MorphRemoteButton(Modifier.weight(1f).height(46.dp), cs.surfaceContainer, cs.onSurface, icon = Icons.Rounded.FastForward, haptics = haptics) { fire("FF") }
        }

        // Extra buttons
        Row(modifier = Modifier.fillMaxWidth().height(42.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MorphRemoteButton(Modifier.weight(1f).height(42.dp), cs.surfaceContainer, cs.onSurfaceVariant, "Info", Icons.Rounded.Info, iconSize = 15.dp, fontSize = 12.sp, haptics = haptics) { fire("INFO") }
            MorphRemoteButton(Modifier.weight(1f).height(42.dp), cs.surfaceContainer, cs.onSurfaceVariant, "Recall", Icons.Rounded.Replay, iconSize = 15.dp, fontSize = 12.sp, haptics = haptics) { fire("RECALL") }
            MorphRemoteButton(Modifier.weight(1f).height(42.dp), cs.surfaceContainer, cs.onSurfaceVariant, "Exit", Icons.Rounded.Close, iconSize = 15.dp, fontSize = 12.sp, haptics = haptics) { fire("EXIT") }
        }

        // Color keys
        Row(modifier = Modifier.fillMaxWidth().height(34.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("RED" to Color(0xFFE53935), "GREEN" to Color(0xFF43A047), "YELLOW" to Color(0xFFFBC02D), "BLUE" to Color(0xFF1E88E5)).forEach { (k, c) ->
                MorphRemoteButton(Modifier.weight(1f).height(34.dp), c.copy(alpha = 0.25f), c, k.take(1), fontSize = 11.sp, haptics = haptics) { fire(k) }
            }
        }

        // Collapsible Numpad
        OutlinedButton(onClick = { showNumpad = !showNumpad }, shape = CircleShape) {
            Text(if (showNumpad) "Hide 0–9 keypad" else "Show 0–9 keypad")
        }
        if (showNumpad) {
            val rows = listOf(listOf("1","2","3"), listOf("4","5","6"), listOf("7","8","9"), listOf("GUIDE","0","SLEEP"))
            rows.forEach { r ->
                Row(modifier = Modifier.fillMaxWidth().height(48.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    r.forEach { k ->
                        MorphRemoteButton(Modifier.weight(1f).height(48.dp), cs.surfaceContainerHigh, cs.onSurface, k, fontSize = if (k.length > 1) 11.sp else 18.sp, haptics = haptics) { fire(k) }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

// =========================================================================
// 3. Fan / Air Cooler / Air Purifier Panel
// =========================================================================
@Composable
private fun FanRemotePanel(haptics: Boolean, fire: (String) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val ex = LocalRemoteExtras.current
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        MorphRemoteButton(Modifier.size(92.dp), cs.errorContainer, ex.powerRed, icon = Icons.Rounded.PowerSettingsNew, iconSize = 40.dp, restRadius = 46.dp, haptics = haptics) { fire("POWER") }
        Row(modifier = Modifier.fillMaxWidth().height(54.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MorphRemoteButton(Modifier.weight(1f).height(54.dp), cs.secondaryContainer, cs.onSecondaryContainer, "Speed −", Icons.Rounded.Remove, haptics = haptics) { fire("SPEED_DOWN") }
            MorphRemoteButton(Modifier.weight(1f).height(54.dp), cs.secondaryContainer, cs.onSecondaryContainer, "Speed +", Icons.Rounded.Add, haptics = haptics) { fire("SPEED_UP") }
        }
        Row(modifier = Modifier.fillMaxWidth().height(48.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            (1..6).forEach { n ->
                MorphRemoteButton(Modifier.weight(1f).height(48.dp), cs.surfaceContainerHigh, cs.onSurface, "$n", fontSize = 15.sp, haptics = haptics) { fire("$n") }
            }
        }
        Row(modifier = Modifier.fillMaxWidth().height(50.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MorphRemoteButton(Modifier.weight(1f).height(50.dp), cs.surfaceContainerHigh, cs.onSurface, "Swing", Icons.Rounded.SwapHoriz, haptics = haptics) { fire("SWING") }
            MorphRemoteButton(Modifier.weight(1f).height(50.dp), cs.surfaceContainerHigh, cs.onSurface, "Boost", Icons.Rounded.Bolt, haptics = haptics) { fire("BOOST") }
        }
        Row(modifier = Modifier.fillMaxWidth().height(50.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MorphRemoteButton(Modifier.weight(1f).height(50.dp), cs.surfaceContainerHigh, cs.onSurface, "Sleep", Icons.Rounded.Bedtime, haptics = haptics) { fire("SLEEP") }
            MorphRemoteButton(Modifier.weight(1f).height(50.dp), cs.surfaceContainerHigh, cs.onSurface, "Timer", Icons.Rounded.Schedule, haptics = haptics) { fire("TIMER") }
        }
        Row(modifier = Modifier.fillMaxWidth().height(50.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MorphRemoteButton(Modifier.weight(1f).height(50.dp), cs.surfaceContainerHigh, cs.onSurface, "LED", Icons.Rounded.Lightbulb, haptics = haptics) { fire("LIGHT") }
            MorphRemoteButton(Modifier.weight(1f).height(50.dp), cs.surfaceContainerHigh, cs.onSurface, "Breeze", Icons.Rounded.WindPower, haptics = haptics) { fire("BREEZE") }
        }
        Row(modifier = Modifier.fillMaxWidth().height(50.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MorphRemoteButton(Modifier.weight(1f).height(50.dp), cs.surfaceContainerHigh, cs.onSurface, "Ion", Icons.Rounded.AutoAwesome, haptics = haptics) { fire("ION") }
            MorphRemoteButton(Modifier.weight(1f).height(50.dp), cs.surfaceContainerHigh, cs.onSurface, "Cool", Icons.Rounded.AcUnit, haptics = haptics) { fire("COOL") }
            MorphRemoteButton(Modifier.weight(1f).height(50.dp), cs.surfaceContainerHigh, cs.onSurface, "Lock", Icons.Rounded.Lock, haptics = haptics) { fire("LOCK") }
        }
    }
}

// =========================================================================
// 4. Media / DVD / Speakers / AVR / Gaming Panel
// =========================================================================
@Composable
private fun MediaRemotePanel(haptics: Boolean, fire: (String) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val ex = LocalRemoteExtras.current
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().height(54.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MorphRemoteButton(Modifier.weight(1f).height(54.dp), cs.errorContainer, ex.powerRed, "Power", Icons.Rounded.PowerSettingsNew, haptics = haptics) { fire("POWER") }
            MorphRemoteButton(Modifier.weight(1f).height(54.dp), cs.surfaceContainerHigh, cs.onSurface, "Input", Icons.Rounded.Input, haptics = haptics) { fire("SOURCE") }
            MorphRemoteButton(Modifier.weight(1f).height(54.dp), cs.surfaceContainerHigh, cs.onSurface, "Mute", Icons.AutoMirrored.Rounded.VolumeOff, haptics = haptics) { fire("MUTE") }
        }
        Row(modifier = Modifier.fillMaxWidth().height(56.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MorphRemoteButton(Modifier.weight(1f).height(56.dp), cs.secondaryContainer, cs.onSecondaryContainer, "Vol −", Icons.AutoMirrored.Rounded.VolumeDown, haptics = haptics) { fire("VOL_DOWN") }
            MorphRemoteButton(Modifier.weight(1f).height(56.dp), cs.secondaryContainer, cs.onSecondaryContainer, "Vol +", Icons.AutoMirrored.Rounded.VolumeUp, haptics = haptics) { fire("VOL_UP") }
        }
        Row(modifier = Modifier.fillMaxWidth().height(52.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MorphRemoteButton(Modifier.weight(1f).height(52.dp), cs.primaryContainer, cs.onPrimaryContainer, icon = Icons.Rounded.FastRewind, haptics = haptics) { fire("REW") }
            MorphRemoteButton(Modifier.weight(1f).height(52.dp), cs.primary, cs.onPrimary, icon = Icons.Rounded.PlayArrow, haptics = haptics) { fire("PLAY") }
            MorphRemoteButton(Modifier.weight(1f).height(52.dp), cs.primaryContainer, cs.onPrimaryContainer, icon = Icons.Rounded.Pause, haptics = haptics) { fire("PAUSE") }
            MorphRemoteButton(Modifier.weight(1f).height(52.dp), cs.primaryContainer, cs.onPrimaryContainer, icon = Icons.Rounded.Stop, haptics = haptics) { fire("STOP") }
            MorphRemoteButton(Modifier.weight(1f).height(52.dp), cs.primaryContainer, cs.onPrimaryContainer, icon = Icons.Rounded.FastForward, haptics = haptics) { fire("FF") }
        }
        Row(modifier = Modifier.fillMaxWidth().height(50.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MorphRemoteButton(Modifier.weight(1f).height(50.dp), cs.surfaceContainerHigh, cs.onSurface, "Bass −", Icons.Rounded.GraphicEq, haptics = haptics) { fire("BASS_DOWN") }
            MorphRemoteButton(Modifier.weight(1f).height(50.dp), cs.surfaceContainerHigh, cs.onSurface, "EQ", Icons.Rounded.Equalizer, haptics = haptics) { fire("EQ") }
            MorphRemoteButton(Modifier.weight(1f).height(50.dp), cs.surfaceContainerHigh, cs.onSurface, "Bass +", Icons.Rounded.GraphicEq, haptics = haptics) { fire("BASS_UP") }
        }
        Row(modifier = Modifier.fillMaxWidth().height(48.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MorphRemoteButton(Modifier.weight(1f).height(48.dp), cs.surfaceContainerHigh, cs.onSurface, "Menu", Icons.Rounded.Menu, haptics = haptics) { fire("MENU") }
            MorphRemoteButton(Modifier.weight(1f).height(48.dp), cs.surfaceContainerHigh, cs.onSurface, "Back", Icons.AutoMirrored.Rounded.ArrowBack, haptics = haptics) { fire("BACK") }
            MorphRemoteButton(Modifier.weight(1f).height(48.dp), cs.surfaceContainerHigh, cs.onSurface, "Home", Icons.Rounded.Home, haptics = haptics) { fire("HOME") }
        }
    }
}

// =========================================================================
// 5. Camera Panel
// =========================================================================
@Composable
private fun CameraRemotePanel(haptics: Boolean, fire: (String) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val ex = LocalRemoteExtras.current
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        MorphRemoteButton(Modifier.size(132.dp), cs.primary, cs.onPrimary, icon = Icons.Rounded.CameraAlt, iconSize = 52.dp, restRadius = 66.dp, haptics = haptics) { fire("SHUTTER") }
        Row(modifier = Modifier.fillMaxWidth().height(54.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MorphRemoteButton(Modifier.weight(1f).height(54.dp), cs.secondaryContainer, cs.onSecondaryContainer, "2s Timer", Icons.Rounded.Timer, haptics = haptics) { fire("DELAY2S") }
            MorphRemoteButton(Modifier.weight(1f).height(54.dp), cs.secondaryContainer, cs.onSecondaryContainer, "10s Timer", Icons.Rounded.Schedule, haptics = haptics) { fire("DELAY10S") }
        }
        Row(modifier = Modifier.fillMaxWidth().height(54.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MorphRemoteButton(Modifier.weight(1f).height(54.dp), cs.errorContainer, ex.powerRed, "Record", Icons.Rounded.FiberManualRecord, haptics = haptics) { fire("RECORD") }
            MorphRemoteButton(Modifier.weight(1f).height(54.dp), cs.surfaceContainerHigh, cs.onSurface, "Bulb", Icons.Rounded.FlashOn, haptics = haptics) { fire("BULB") }
        }
        Row(modifier = Modifier.fillMaxWidth().height(52.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MorphRemoteButton(Modifier.weight(1f).height(52.dp), cs.surfaceContainerHigh, cs.onSurface, "Zoom −", Icons.Rounded.ZoomOut, haptics = haptics) { fire("ZOOM_OUT") }
            MorphRemoteButton(Modifier.weight(1f).height(52.dp), cs.surfaceContainerHigh, cs.onSurface, "Zoom +", Icons.Rounded.ZoomIn, haptics = haptics) { fire("ZOOM_IN") }
        }
    }
}

// =========================================================================
// 6. 24-Key RGB LED Strip Panel
// =========================================================================
@Composable
private fun RgbLightPanel(haptics: Boolean, fire: (String) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val ex = LocalRemoteExtras.current
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().height(54.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MorphRemoteButton(Modifier.weight(1f).height(54.dp), cs.surfaceContainerHigh, cs.onSurface, "Dim", Icons.Rounded.BrightnessLow, haptics = haptics) { fire("BRIGHT_DOWN") }
            MorphRemoteButton(Modifier.weight(1f).height(54.dp), cs.surfaceContainerHigh, cs.onSurface, "Bright", Icons.Rounded.BrightnessHigh, haptics = haptics) { fire("BRIGHT_UP") }
            MorphRemoteButton(Modifier.weight(1f).height(54.dp), cs.surfaceContainerHigh, cs.onSurface, "OFF", Icons.Rounded.PowerSettingsNew, haptics = haptics) { fire("OFF") }
            MorphRemoteButton(Modifier.weight(1f).height(54.dp), cs.errorContainer, ex.powerRed, "ON", Icons.Rounded.LightMode, haptics = haptics) { fire("ON") }
        }
        val grid = listOf(
            listOf("R" to Color(0xFFE53935), "G" to Color(0xFF43A047), "B" to Color(0xFF1E88E5), "W" to Color(0xFFECEFF1)),
            listOf("C1" to Color(0xFFFF7043), "C2" to Color(0xFF66BB6A), "C3" to Color(0xFF5C6BC0), "FLASH" to cs.tertiaryContainer),
            listOf("C4" to Color(0xFFFFA726), "C5" to Color(0xFF26A69A), "C6" to Color(0xFF7E57C2), "STROBE" to cs.tertiaryContainer),
            listOf("C7" to Color(0xFFFFCA28), "C8" to Color(0xFF29B6F6), "C9" to Color(0xFFAB47BC), "FADE" to cs.tertiaryContainer),
            listOf("C10" to Color(0xFFFFEE58), "C11" to Color(0xFF26C6DA), "C12" to Color(0xFFEC407A), "SMOOTH" to cs.tertiaryContainer)
        )
        grid.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth().height(54.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (key, col) ->
                    val isFx = key in listOf("FLASH", "STROBE", "FADE", "SMOOTH")
                    val fg = if (isFx) cs.onTertiaryContainer else if (key in listOf("W","C7","C10")) Color.Black else Color.White
                    val lbl = if (isFx) key.lowercase().replaceFirstChar { it.uppercase() } else if (key.length == 1) key else ""
                    MorphRemoteButton(Modifier.weight(1f).height(54.dp), col, fg, lbl, fontSize = if (isFx) 11.sp else 16.sp, haptics = haptics) { fire(key) }
                }
            }
        }
    }
}

// =========================================================================
// 7. Water / Room Heater Panel
// =========================================================================
@Composable
private fun HeaterRemotePanel(haptics: Boolean, fire: (String) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val ex = LocalRemoteExtras.current
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        MorphRemoteButton(Modifier.size(92.dp), cs.errorContainer, ex.powerRed, icon = Icons.Rounded.PowerSettingsNew, iconSize = 40.dp, restRadius = 46.dp, haptics = haptics) { fire("POWER") }
        Row(modifier = Modifier.fillMaxWidth().height(58.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MorphRemoteButton(Modifier.weight(1f).height(58.dp), cs.secondaryContainer, cs.onSecondaryContainer, "Temp −", Icons.Rounded.Thermostat, haptics = haptics) { fire("TEMP_DOWN") }
            MorphRemoteButton(Modifier.weight(1f).height(58.dp), cs.secondaryContainer, cs.onSecondaryContainer, "Temp +", Icons.Rounded.Thermostat, haptics = haptics) { fire("TEMP_UP") }
        }
        Row(modifier = Modifier.fillMaxWidth().height(52.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MorphRemoteButton(Modifier.weight(1f).height(52.dp), cs.surfaceContainerHigh, cs.onSurface, "Eco", Icons.Rounded.Eco, haptics = haptics) { fire("ECO") }
            MorphRemoteButton(Modifier.weight(1f).height(52.dp), cs.surfaceContainerHigh, cs.onSurface, "Boost", Icons.Rounded.Bolt, haptics = haptics) { fire("BOOST") }
            MorphRemoteButton(Modifier.weight(1f).height(52.dp), cs.surfaceContainerHigh, cs.onSurface, "Timer", Icons.Rounded.Schedule, haptics = haptics) { fire("TIMER") }
        }
    }
}

// =========================================================================
// 8. Robot Vacuum Panel
// =========================================================================
@Composable
private fun VacuumRemotePanel(haptics: Boolean, fire: (String) -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(modifier = Modifier.fillMaxWidth().height(54.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MorphRemoteButton(Modifier.weight(1f).height(54.dp), cs.primary, cs.onPrimary, "Auto Clean", Icons.Rounded.CleaningServices, haptics = haptics) { fire("CLEAN") }
            MorphRemoteButton(Modifier.weight(1f).height(54.dp), cs.secondaryContainer, cs.onSecondaryContainer, "Dock", Icons.Rounded.Home, haptics = haptics) { fire("DOCK") }
        }
        Box(modifier = Modifier.size(180.dp).clip(CircleShape).background(cs.surfaceContainerHigh), contentAlignment = Alignment.Center) {
            MorphRemoteButton(Modifier.align(Alignment.TopCenter).padding(top = 6.dp).size(48.dp), Color.Transparent, cs.onSurface, icon = Icons.Rounded.KeyboardArrowUp, iconSize = 28.dp, haptics = haptics) { fire("UP") }
            MorphRemoteButton(Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp).size(48.dp), Color.Transparent, cs.onSurface, icon = Icons.Rounded.KeyboardArrowDown, iconSize = 28.dp, haptics = haptics) { fire("DOWN") }
            MorphRemoteButton(Modifier.align(Alignment.CenterStart).padding(start = 6.dp).size(48.dp), Color.Transparent, cs.onSurface, icon = Icons.Rounded.KeyboardArrowLeft, iconSize = 28.dp, haptics = haptics) { fire("LEFT") }
            MorphRemoteButton(Modifier.align(Alignment.CenterEnd).padding(end = 6.dp).size(48.dp), Color.Transparent, cs.onSurface, icon = Icons.Rounded.KeyboardArrowRight, iconSize = 28.dp, haptics = haptics) { fire("RIGHT") }
            MorphRemoteButton(Modifier.size(66.dp), cs.primary, cs.onPrimary, "OK", haptics = haptics) { fire("OK") }
        }
        Row(modifier = Modifier.fillMaxWidth().height(50.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MorphRemoteButton(Modifier.weight(1f).height(50.dp), cs.surfaceContainerHigh, cs.onSurface, "Spot", Icons.Rounded.MyLocation, haptics = haptics) { fire("SPOT") }
            MorphRemoteButton(Modifier.weight(1f).height(50.dp), cs.surfaceContainerHigh, cs.onSurface, "Edge", Icons.Rounded.Tune, haptics = haptics) { fire("EDGE") }
            MorphRemoteButton(Modifier.weight(1f).height(50.dp), cs.surfaceContainerHigh, cs.onSurface, "Suction", Icons.Rounded.WindPower, haptics = haptics) { fire("SUCTION") }
        }
    }
}

// =========================================================================
// 9. 4-Ch Smart Plug Panel
// =========================================================================
@Composable
private fun SmartPlugPanel(haptics: Boolean, fire: (String) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val ex = LocalRemoteExtras.current
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth().height(56.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MorphRemoteButton(Modifier.weight(1f).height(56.dp), cs.primaryContainer, cs.onPrimaryContainer, "All ON", Icons.Rounded.PowerSettingsNew, haptics = haptics) { fire("ALL_ON") }
            MorphRemoteButton(Modifier.weight(1f).height(56.dp), cs.errorContainer, ex.powerRed, "All OFF", Icons.Rounded.PowerSettingsNew, haptics = haptics) { fire("ALL_OFF") }
        }
        Row(modifier = Modifier.fillMaxWidth().height(64.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MorphRemoteButton(Modifier.weight(1f).height(64.dp), cs.surfaceContainerHigh, cs.onSurface, "Channel 1", Icons.Rounded.Bolt, haptics = haptics) { fire("CH1") }
            MorphRemoteButton(Modifier.weight(1f).height(64.dp), cs.surfaceContainerHigh, cs.onSurface, "Channel 2", Icons.Rounded.Bolt, haptics = haptics) { fire("CH2") }
        }
        Row(modifier = Modifier.fillMaxWidth().height(64.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MorphRemoteButton(Modifier.weight(1f).height(64.dp), cs.surfaceContainerHigh, cs.onSurface, "Channel 3", Icons.Rounded.Bolt, haptics = haptics) { fire("CH3") }
            MorphRemoteButton(Modifier.weight(1f).height(64.dp), cs.surfaceContainerHigh, cs.onSurface, "Channel 4", Icons.Rounded.Bolt, haptics = haptics) { fire("CH4") }
        }
        MorphRemoteButton(Modifier.fillMaxWidth().height(52.dp), cs.tertiaryContainer, cs.onTertiaryContainer, "Timer", Icons.Rounded.Schedule, haptics = haptics) { fire("TIMER") }
    }
}

// =========================================================================
// 10. Custom Pronto / Flipper RAW Builder Panel
// =========================================================================
@Composable
private fun CustomRemotePanel(
    remote: RemoteStore.SavedRemote,
    ir: IrEngine,
    haptics: Boolean,
    onPulse: () -> Unit,
    onUpdate: ((RemoteStore.SavedRemote) -> RemoteStore.SavedRemote) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    var showAdd by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(onClick = { showAdd = true }, modifier = Modifier.fillMaxWidth(), shape = CircleShape) {
            Icon(Icons.Rounded.Add, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text("Add NEC / Pronto / RAW button")
        }
        remote.customButtons.chunked(2).forEach { rowBtns ->
            Row(modifier = Modifier.fillMaxWidth().height(56.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rowBtns.forEach { btn ->
                    val bg = when (btn.tone % 3) { 0 -> cs.primaryContainer; 1 -> cs.secondaryContainer; else -> cs.tertiaryContainer }
                    val fg = when (btn.tone % 3) { 0 -> cs.onPrimaryContainer; 1 -> cs.onSecondaryContainer; else -> cs.onTertiaryContainer }
                    MorphRemoteButton(
                        modifier = Modifier.weight(1f).height(56.dp),
                        bgColor = bg, fgColor = fg,
                        label = btn.label, icon = Icons.Rounded.FlashOn, haptics = haptics
                    ) {
                        if (btn.mode == "PRONTO") ir.sendProntoOrRaw(btn.prontoHex)
                        else ir.sendCommand(btn.mode, btn.addr, btn.cmd)
                        onPulse()
                    }
                }
                if (rowBtns.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }

    if (showAdd) {
        var lbl by remember { mutableStateOf("") }
        var addrHex by remember { mutableStateOf("04") }
        var cmdHex by remember { mutableStateOf("08") }
        var pronto by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add custom button") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(lbl, { lbl = it }, label = { Text("Button label") }, singleLine = true)
                    OutlinedTextField(addrHex, { addrHex = it }, label = { Text("NEC Address (hex)") }, singleLine = true)
                    OutlinedTextField(cmdHex, { cmdHex = it }, label = { Text("NEC Command (hex)") }, singleLine = true)
                    OutlinedTextField(pronto, { pronto = it }, label = { Text("Or Pronto Hex / RAW:freq:...") }, maxLines = 3)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val isPronto = pronto.isNotBlank()
                    val btn = RemoteStore.CustomButton(
                        label = lbl.ifBlank { "Key" },
                        mode = if (isPronto) "PRONTO" else "NEC",
                        addr = addrHex.trim().toIntOrNull(16) ?: 0,
                        cmd = cmdHex.trim().toIntOrNull(16) ?: 0,
                        prontoHex = pronto.trim(),
                        tone = remote.customButtons.size % 3
                    )
                    onUpdate {
                        val copy = it.snapshot()
                        copy.customButtons.add(btn)
                        copy
                    }
                    showAdd = false
                }) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}
