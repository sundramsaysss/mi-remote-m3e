package com.m3e.miremote.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.m3e.miremote.data.RemoteCatalog
import com.m3e.miremote.data.RemoteStore
import com.m3e.miremote.ir.IrEngine
import com.m3e.miremote.ui.components.MorphRemoteButton
import com.m3e.miremote.ui.theme.LocalRemoteExtras
import kotlinx.coroutines.delay
import java.util.UUID

@Composable
fun CategoryPickerScreen(
    onBack: () -> Unit,
    onSelectCategory: (RemoteCatalog.CategoryDef) -> Unit,
    onImportIr: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
            Text(
                "Add Remote (${RemoteCatalog.CATEGORIES.size} categories)",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            IconButton(onClick = onImportIr) { Icon(Icons.Rounded.FileOpen, contentDescription = "Import .ir") }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(RemoteCatalog.CATEGORIES, key = { it.id }) { cat ->
                val bg = when (cat.tone) {
                    0 -> cs.primaryContainer
                    1 -> cs.secondaryContainer
                    else -> cs.tertiaryContainer
                }
                val fg = when (cat.tone) {
                    0 -> cs.onPrimaryContainer
                    1 -> cs.onSecondaryContainer
                    else -> cs.onTertiaryContainer
                }
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = cs.surfaceContainerLow),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectCategory(cat) }
                ) {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 6.dp)) {
                        if (cat.missingInMi) {
                            Text(
                                text = "NEW",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = cs.onPrimary,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(cs.primary)
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier.size(46.dp).clip(CircleShape).background(bg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(categoryIcon(cat.id), contentDescription = cat.name, tint = fg, modifier = Modifier.size(22.dp))
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = cat.name,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "${cat.brands.size} brands",
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BrandPickerScreen(
    category: RemoteCatalog.CategoryDef,
    onBack: () -> Unit,
    onSelectBrand: (String) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    var query by remember { mutableStateOf("") }
    val filtered = remember(query, category) {
        if (query.isBlank()) category.brands
        else category.brands.filter { it.contains(query, ignoreCase = true) }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
            Text(
                "${category.name} · ${category.brands.size} brands",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            placeholder = { Text("Search or type any brand name...") },
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (query.isNotBlank() && filtered.none { it.equals(query.trim(), ignoreCase = true) }) {
                item(key = "__custom_add__") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(cs.primaryContainer)
                            .clickable { onSelectBrand(query.trim()) }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = cs.onPrimaryContainer)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Add \"${query.trim()}\"",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = cs.onPrimaryContainer
                        )
                    }
                }
            }
            items(filtered, key = { it }) { brand ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(cs.surfaceContainerLow)
                        .clickable { onSelectBrand(brand) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = brand,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = cs.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = cs.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun PairRemoteScreen(
    category: RemoteCatalog.CategoryDef,
    brand: String,
    ir: IrEngine,
    haptics: Boolean,
    onBack: () -> Unit,
    onPaired: (RemoteStore.SavedRemote) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val ex = LocalRemoteExtras.current
    val sets = remember(category.id, brand) { RemoteCatalog.getCodeSets(category.id, brand) }
    var idx by remember { mutableIntStateOf(0) }
    var selectedRoom by remember { mutableStateOf("Living Room") }
    var pulseCount by remember { mutableIntStateOf(0) }
    var ledActive by remember { mutableStateOf(false) }

    LaunchedEffect(pulseCount) {
        if (pulseCount > 0) {
            ledActive = true
            delay(140)
            ledActive = false
        }
    }
    val ledColor by animateColorAsState(if (ledActive) cs.primary else cs.outlineVariant.copy(alpha = 0.5f), label = "pairLed")
    val curSet = sets[idx.coerceIn(sets.indices)]

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
            Text("Pair $brand", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(ledColor))
        }

        Spacer(Modifier.height(16.dp))
        Text("Point your phone at the ${category.name} and tap Power to test", style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            "Config ${idx + 1} of ${sets.size} · ${curSet.name}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = cs.primary
        )

        Spacer(Modifier.height(28.dp))

        MorphRemoteButton(
            modifier = Modifier.size(124.dp),
            bgColor = cs.errorContainer,
            fgColor = ex.powerRed,
            icon = Icons.Rounded.PowerSettingsNew,
            iconSize = 48.dp,
            restRadius = 62.dp,
            pressedRadius = 28.dp,
            haptics = haptics,
            onClick = {
                if (category.id == "ac") {
                    ir.sendAcByProtocol(curSet.protocol, brand, true, 24, 1, 0, false, false, 0, false, false, false, false, false)
                } else {
                    ir.sendCommand(curSet.protocol, curSet.address, curSet.cmd("POWER"))
                }
                pulseCount++
            }
        )

        Spacer(Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { idx = (idx - 1 + sets.size) % sets.size }) {
                Icon(Icons.Rounded.ChevronLeft, contentDescription = null)
                Text("Prev")
            }
            OutlinedButton(onClick = { idx = (idx + 1) % sets.size }) {
                Text("Next")
                Icon(Icons.Rounded.ChevronRight, contentDescription = null)
            }
        }

        Spacer(Modifier.height(24.dp))
        Text("Room", style = MaterialTheme.typography.labelLarge, color = cs.onSurfaceVariant)
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RemoteStore.ROOMS.forEach { rm ->
                FilterChip(selected = selectedRoom == rm, onClick = { selectedRoom = rm }, label = { Text(rm) })
            }
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = {
                val created = RemoteStore.SavedRemote(
                    id = UUID.randomUUID().toString(),
                    name = "$brand ${category.name}",
                    categoryId = category.id,
                    brand = brand,
                    room = selectedRoom,
                    codeSetIndex = idx
                )
                onPaired(created)
            },
            modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp).height(54.dp),
            shape = RoundedCornerShape(28.dp)
        ) {
            Icon(Icons.Rounded.Check, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("It responds! Save remote")
        }
    }
}
