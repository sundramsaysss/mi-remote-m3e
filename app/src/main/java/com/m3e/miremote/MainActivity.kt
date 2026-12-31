package com.m3e.miremote

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.m3e.miremote.data.RemoteCatalog
import com.m3e.miremote.data.RemoteStore
import com.m3e.miremote.ir.FlipperIrImporter
import com.m3e.miremote.ir.IrEngine
import com.m3e.miremote.ui.screens.BrandPickerScreen
import com.m3e.miremote.ui.screens.CategoryPickerScreen
import com.m3e.miremote.ui.screens.HomeScreen
import com.m3e.miremote.ui.screens.PairRemoteScreen
import com.m3e.miremote.ui.screens.RemotePanelHost
import com.m3e.miremote.ui.theme.MiRemoteM3ETheme
import com.m3e.miremote.ui.theme.PAL_CORAL
import com.m3e.miremote.ui.theme.PAL_DYNAMIC
import com.m3e.miremote.ui.theme.PAL_INDIGO
import com.m3e.miremote.ui.theme.PAL_MI_BLUE
import com.m3e.miremote.ui.theme.PAL_TEAL

private sealed interface ScreenRoute {
    data object Home : ScreenRoute
    data object Categories : ScreenRoute
    data class Brands(val category: RemoteCatalog.CategoryDef) : ScreenRoute
    data class Pair(val category: RemoteCatalog.CategoryDef, val brand: String) : ScreenRoute
    data class Panel(val remote: RemoteStore.SavedRemote) : ScreenRoute
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = RemoteStore(this)
        val ir = IrEngine(this)
        setContent {
            MiRemoteApp(store = store, ir = ir) { keep ->
                if (keep) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun MiRemoteApp(
    store: RemoteStore,
    ir: IrEngine,
    onKeepScreenOnChanged: (Boolean) -> Unit
) {
    val ctx = LocalContext.current

    var themeMode by remember { mutableIntStateOf(store.getThemeMode()) }
    var palette by remember { mutableIntStateOf(store.getPalette()) }
    var haptics by remember { mutableStateOf(store.isHaptics()) }
    var keepScreenOn by remember { mutableStateOf(store.isKeepScreenOn()) }
    var remotes by remember { mutableStateOf(store.loadRemotes().toList()) }
    var route by remember { mutableStateOf<ScreenRoute>(ScreenRoute.Home) }
    var showSettings by remember { mutableStateOf(false) }

    val irSummary = remember { ir.carrierSummary() }
    val hasIr = remember { ir.hasEmitter() }

    LaunchedEffect(keepScreenOn) { onKeepScreenOnChanged(keepScreenOn) }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        try {
            val content = ctx.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            val fallbackName = uri.lastPathSegment?.substringAfterLast('/')?.removeSuffix(".ir") ?: "Imported Remote"
            val parsed = FlipperIrImporter.parse(fallbackName, "Living Room", content)
            if (parsed != null) {
                store.addRemote(parsed)
                remotes = store.loadRemotes().toList()
                Toast.makeText(ctx, "Imported ${parsed.customButtons.size} keys", Toast.LENGTH_SHORT).show()
                route = ScreenRoute.Panel(parsed)
            } else {
                Toast.makeText(ctx, "No valid IR keys found in file", Toast.LENGTH_SHORT).show()
            }
        } catch (_: Exception) {
            Toast.makeText(ctx, "Failed to read .ir file", Toast.LENGTH_SHORT).show()
        }
    }

    BackHandler(enabled = route !is ScreenRoute.Home) {
        route = when (val r = route) {
            is ScreenRoute.Pair -> ScreenRoute.Brands(r.category)
            is ScreenRoute.Brands -> ScreenRoute.Categories
            else -> ScreenRoute.Home
        }
    }

    MiRemoteM3ETheme(themeMode = themeMode, palette = palette) {
        val cs = MaterialTheme.colorScheme
        Surface(
            modifier = Modifier.fillMaxSize().background(cs.background),
            color = cs.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                AnimatedContent(
                    targetState = route,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "route"
                ) { cur ->
                    when (cur) {
                        is ScreenRoute.Home -> HomeScreen(
                            remotes = remotes,
                            irSummary = irSummary,
                            hasIr = hasIr,
                            ir = ir,
                            haptics = haptics,
                            onOpenRemote = { route = ScreenRoute.Panel(it) },
                            onAddClick = { route = ScreenRoute.Categories },
                            onImportClick = { importLauncher.launch(arrayOf("*/*")) },
                            onSettingsClick = { showSettings = true },
                            onRename = { target, newName, newRoom ->
                                store.updateRemote(target.copy(name = newName, room = newRoom))
                                remotes = store.loadRemotes().toList()
                            },
                            onDelete = { target ->
                                store.deleteRemote(target.id)
                                remotes = store.loadRemotes().toList()
                            },
                            onQuickPowerSent = { updated ->
                                store.updateRemote(updated)
                                remotes = store.loadRemotes().toList()
                            }
                        )
                        is ScreenRoute.Categories -> CategoryPickerScreen(
                            onBack = { route = ScreenRoute.Home },
                            onSelectCategory = { route = ScreenRoute.Brands(it) },
                            onImportIr = { importLauncher.launch(arrayOf("*/*")) }
                        )
                        is ScreenRoute.Brands -> BrandPickerScreen(
                            category = cur.category,
                            onBack = { route = ScreenRoute.Categories },
                            onSelectBrand = { brand -> route = ScreenRoute.Pair(cur.category, brand) }
                        )
                        is ScreenRoute.Pair -> PairRemoteScreen(
                            category = cur.category,
                            brand = cur.brand,
                            ir = ir,
                            haptics = haptics,
                            onBack = { route = ScreenRoute.Brands(cur.category) },
                            onPaired = { created ->
                                store.addRemote(created)
                                remotes = store.loadRemotes().toList()
                                route = ScreenRoute.Panel(created)
                            }
                        )
                        is ScreenRoute.Panel -> RemotePanelHost(
                            initialRemote = cur.remote,
                            ir = ir,
                            haptics = haptics,
                            onBack = {
                                remotes = store.loadRemotes().toList()
                                route = ScreenRoute.Home
                            },
                            onRemoteChanged = { updated ->
                                store.updateRemote(updated)
                            }
                        )
                    }
                }
            }
        }

        if (showSettings) {
            ModalBottomSheet(
                onDismissRequest = { showSettings = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Appearance & Controls", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

                    Text("Theme", style = MaterialTheme.typography.labelLarge, color = cs.primary)
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        listOf(0 to "System", 1 to "Light", 2 to "Dark").forEachIndexed { i, (m, lbl) ->
                            SegmentedButton(
                                selected = themeMode == m,
                                onClick = { themeMode = m; store.setThemeMode(m) },
                                shape = SegmentedButtonDefaults.itemShape(i, 3)
                            ) { Text(lbl) }
                        }
                    }

                    Text("Color palette", style = MaterialTheme.typography.labelLarge, color = cs.primary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            PAL_DYNAMIC to "Dynamic You",
                            PAL_MI_BLUE to "Mi Blue",
                            PAL_TEAL to "Teal",
                            PAL_CORAL to "Coral",
                            PAL_INDIGO to "Indigo"
                        ).forEach { (p, lbl) ->
                            FilterChip(selected = palette == p, onClick = { palette = p; store.setPalette(p) }, label = { Text(lbl) })
                        }
                    }

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { haptics = !haptics; store.setHaptics(haptics) }.padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Haptic feedback", style = MaterialTheme.typography.bodyLarge)
                        Switch(checked = haptics, onCheckedChange = { haptics = it; store.setHaptics(it) })
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { keepScreenOn = !keepScreenOn; store.setKeepScreenOn(keepScreenOn) }.padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Keep screen awake", style = MaterialTheme.typography.bodyLarge)
                        Switch(checked = keepScreenOn, onCheckedChange = { keepScreenOn = it; store.setKeepScreenOn(it) })
                    }
                }
            }
        }
    }
}
