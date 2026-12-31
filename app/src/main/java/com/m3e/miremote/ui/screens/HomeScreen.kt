package com.m3e.miremote.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.m3e.miremote.data.RemoteCatalog
import com.m3e.miremote.data.RemoteStore
import com.m3e.miremote.ir.IrEngine
import com.m3e.miremote.ui.theme.LocalRemoteExtras

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    remotes: List<RemoteStore.SavedRemote>,
    irSummary: String,
    hasIr: Boolean,
    ir: IrEngine,
    haptics: Boolean,
    onOpenRemote: (RemoteStore.SavedRemote) -> Unit,
    onAddClick: () -> Unit,
    onImportClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onRename: (RemoteStore.SavedRemote, String, String) -> Unit,
    onDelete: (RemoteStore.SavedRemote) -> Unit,
    onQuickPowerSent: (RemoteStore.SavedRemote) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val ex = LocalRemoteExtras.current
    var selectedRoom by remember { mutableStateOf("All") }
    var editingRemote by remember { mutableStateOf<RemoteStore.SavedRemote?>(null) }

    val rooms = remember(remotes) {
        val used = remotes.map { it.room }.distinct()
        listOf("All") + (RemoteStore.ROOMS.filter { it in used } + used.filter { it !in RemoteStore.ROOMS }).distinct()
    }
    val visible = remember(remotes, selectedRoom) {
        if (selectedRoom == "All") remotes else remotes.filter { it.room == selectedRoom }
    }

    Scaffold(
        containerColor = cs.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("Add remote") },
                containerColor = cs.primary,
                contentColor = cs.onPrimary
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "IR Remote",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = cs.onSurface
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (hasIr) ex.irGreen else cs.error)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = irSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(onClick = onImportClick) {
                    Icon(Icons.Rounded.FileOpen, contentDescription = "Import Flipper .ir")
                }
                IconButton(onClick = onSettingsClick) {
                    Icon(Icons.Rounded.Tune, contentDescription = "Settings")
                }
            }

            // Room Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rooms.forEach { room ->
                    FilterChip(
                        selected = selectedRoom == room,
                        onClick = { selectedRoom = room },
                        label = { Text(room, maxLines = 1) }
                    )
                }
            }

            if (visible.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Rounded.Sensors,
                            contentDescription = null,
                            tint = cs.primary.copy(alpha = 0.5f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "No remotes here yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = cs.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Tap + Add remote to browse 21 categories & 800+ brands",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(visible, key = { it.id }) { remote ->
                        val cat = RemoteCatalog.getCategory(remote.categoryId)
                        val badgeBg = when (cat.tone) {
                            0 -> cs.primaryContainer
                            1 -> cs.secondaryContainer
                            else -> cs.tertiaryContainer
                        }
                        val badgeFg = when (cat.tone) {
                            0 -> cs.onPrimaryContainer
                            1 -> cs.onSecondaryContainer
                            else -> cs.onTertiaryContainer
                        }

                        Card(
                            shape = RoundedCornerShape(26.dp),
                            colors = CardDefaults.cardColors(containerColor = cs.surfaceContainerLow),
                            modifier = Modifier
                                .fillMaxWidth()
                                .combinedClickable(
                                    onClick = { onOpenRemote(remote) },
                                    onLongClick = { editingRemote = remote }
                                )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(badgeBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = categoryIcon(remote.categoryId),
                                            contentDescription = cat.name,
                                            tint = badgeFg,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(cs.errorContainer)
                                            .combinedClickable(
                                                onClick = {
                                                    val sets = RemoteCatalog.getCodeSets(remote.categoryId, remote.brand)
                                                    val csItem = sets.getOrElse(remote.codeSetIndex) { sets.first() }
                                                    if (remote.categoryId == "ac") {
                                                        val nextPwr = !remote.acPower
                                                        ir.sendAcByProtocol(
                                                            csItem.protocol, remote.brand, nextPwr,
                                                            remote.acTemp, remote.acMode, remote.acFan,
                                                            remote.acSwing, remote.acHSwing, remote.acDir,
                                                            remote.acTurbo, remote.acEco, remote.acSleep,
                                                            remote.acFresh, remote.acLedOff
                                                        )
                                                        onQuickPowerSent(remote.copy(acPower = nextPwr))
                                                    } else if (remote.categoryId == "custom" && remote.customButtons.isNotEmpty()) {
                                                        val btn = remote.customButtons.first()
                                                        if (btn.mode == "PRONTO") ir.sendProntoOrRaw(btn.prontoHex)
                                                        else ir.sendCommand(btn.mode, btn.addr, btn.cmd)
                                                    } else {
                                                        ir.sendCommand(csItem.protocol, csItem.address, csItem.cmd("POWER"))
                                                    }
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Rounded.PowerSettingsNew,
                                            contentDescription = "Quick power",
                                            tint = ex.powerRed,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(14.dp))
                                Text(
                                    text = remote.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = cs.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${remote.brand} · ${cat.name}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = if (remote.categoryId == "ac") {
                                        val deg = if (remote.acFahrenheit) "${Math.round(remote.acTemp * 9.0 / 5.0 + 32)}°F" else "${remote.acTemp}°C"
                                        "${remote.room} · ${if (remote.acPower) "ON $deg" else "OFF"}"
                                    } else remote.room,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cs.primary,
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

    editingRemote?.let { target ->
        var newName by remember(target.id) { mutableStateOf(target.name) }
        var newRoom by remember(target.id) { mutableStateOf(target.room) }
        AlertDialog(
            onDismissRequest = { editingRemote = null },
            title = { Text("Manage remote") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Room", style = MaterialTheme.typography.labelMedium)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        RemoteStore.ROOMS.forEach { rm ->
                            FilterChip(selected = newRoom == rm, onClick = { newRoom = rm }, label = { Text(rm) })
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onRename(target, newName.ifBlank { target.name }, newRoom)
                    editingRemote = null
                }) { Text("Save") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        onDelete(target)
                        editingRemote = null
                    }) { Text("Delete", color = cs.error) }
                    TextButton(onClick = { editingRemote = null }) { Text("Cancel") }
                }
            }
        )
    }
}
