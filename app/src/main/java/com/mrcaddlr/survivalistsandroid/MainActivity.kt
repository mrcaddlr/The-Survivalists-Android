package com.mrcaddlr.survivalistsandroid

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val Canvas = Color(0xFFF4F6F1)
private val Ink = Color(0xFF20342C)
private val Muted = Color(0xFF718078)
private val Leaf = Color(0xFF327A63)
private val PaleLeaf = Color(0xFFE2EEE6)
private val Sand = Color(0xFFF0E6D2)
private const val PREFS = "survivalists_launcher"
private const val FOLDER_KEY = "pc_install_uri"
private const val WINLATOR_PACKAGE = "com.winlator"
private const val WINLATOR_RELEASES = "https://github.com/brunodev85/winlator/releases"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LauncherScreen() }
    }
}

@Composable
private fun LauncherScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    var folder by remember { mutableStateOf(prefs.getString(FOLDER_KEY, null)?.let(Uri::parse)) }
    var folderName by remember { mutableStateOf<String?>(null) }
    var scan by remember { mutableStateOf<InstallScan?>(null) }
    var scanning by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var showMapping by remember { mutableStateOf(false) }

    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            folder = uri
            prefs.edit().putString(FOLDER_KEY, uri.toString()).apply()
        }
    }
    val profileSaver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri, "wt")!!.use { out ->
                    context.assets.open("The Survivalists.icp").use { it.copyTo(out) }
                }
            }.onSuccess {
                Toast.makeText(context, "Profile saved. Import it in Winlator Input Controls.", Toast.LENGTH_LONG).show()
                openWinlatorControls(context)
            }.onFailure {
                Toast.makeText(context, it.localizedMessage ?: "Could not save profile.", Toast.LENGTH_LONG).show()
            }
        }
    }

    LaunchedEffect(folder) {
        scan = null
        error = null
        folderName = null
        val uri = folder ?: return@LaunchedEffect
        scanning = true
        try {
            val result = withContext(Dispatchers.IO) {
                val root = DocumentFile.fromTreeUri(context, uri)
                (root?.name ?: "Selected folder") to inspect(root)
            }
            folderName = result.first
            scan = result.second
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (e: Exception) {
            error = e.localizedMessage ?: "Could not inspect this folder."
        } finally {
            scanning = false
        }
    }

    MaterialTheme(colorScheme = lightColorScheme(
        primary = Leaf, onPrimary = Color.White, background = Canvas, surface = Color.White,
        onSurface = Ink, secondary = Color(0xFFC48A52), outline = Color(0xFFDCE4DC)
    )) {
        Scaffold(containerColor = Canvas) { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(Modifier.height(24.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(46.dp).background(PaleLeaf, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Forest, null, tint = Leaf, modifier = Modifier.size(27.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("THE SURVIVALISTS", color = Muted, fontSize = 10.sp, letterSpacing = 1.8.sp, fontWeight = FontWeight.Bold)
                        Text("Island launcher", color = Ink, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
                Spacer(Modifier.height(20.dp))
                Box(Modifier.fillMaxWidth().height(154.dp).background(Sand, RoundedCornerShape(24.dp)).padding(18.dp)) {
                    Column(Modifier.align(Alignment.BottomStart)) {
                        Text("YOUR ISLAND IS CALLING", color = Color(0xFF6E5638), fontSize = 10.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
                        Text("Survive. Build.\nBring the monkeys.", color = Color(0xFF4A3D2E), fontSize = 24.sp, lineHeight = 27.sp, fontWeight = FontWeight.Bold)
                    }
                    Icon(Icons.Rounded.Park, null, tint = Color(0xFF8E9B70), modifier = Modifier.align(Alignment.TopEnd).size(68.dp))
                }
                Spacer(Modifier.height(16.dp))
                Surface(color = Color.White, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(17.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(if (scan?.ready == true) Icons.Rounded.CheckCircle else Icons.Rounded.FolderOpen,
                                null, tint = if (scan?.ready == true) Leaf else Color(0xFFB17C42))
                            Spacer(Modifier.width(9.dp))
                            Column(Modifier.weight(1f)) {
                                Text(folderName ?: "Choose your PC game folder", color = Ink, fontWeight = FontWeight.Bold)
                                Text(
                                    when {
                                        scanning -> "Checking Windows game files…"
                                        error != null -> error!!
                                        scan?.ready == true -> "Windows installation found"
                                        scan != null -> "Some required game files are missing"
                                        else -> "Select the installed Windows edition"
                                    }, color = Muted, fontSize = 12.sp
                                )
                            }
                        }
                        if (scanning) {
                            Spacer(Modifier.height(12.dp))
                            LinearProgressIndicator(Modifier.fillMaxWidth(), color = Leaf)
                        }
                        scan?.let {
                            Spacer(Modifier.height(9.dp))
                            Text("EXE  ${mark(it.exe)}     UNITY  ${mark(it.unity)}     IL2CPP  ${mark(it.assembly)}     DATA  ${mark(it.data)}",
                                color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(14.dp))
                        OutlinedButton(
                            onClick = { folderPicker.launch(folder) },
                            enabled = !scanning,
                            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(13.dp)
                        ) {
                            Icon(Icons.Rounded.FolderOpen, null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (folderName == null) "Select game folder" else "Change game folder")
                        }
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { openWinlator(context) },
                            enabled = scan?.ready == true,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(13.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, null)
                            Spacer(Modifier.width(8.dp))
                            Text("OPEN IN WINLATOR", fontWeight = FontWeight.Bold)
                        }
                        Text("Create a TheSurvivalists.exe shortcut in your Winlator container once, then launch it there.",
                            color = Muted, fontSize = 11.sp, lineHeight = 15.sp)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Surface(color = Color.White, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(17.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.SportsEsports, null, tint = Leaf, modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(9.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Touch controls", color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                Text("Apple Arcade-inspired, PC-keyboard powered", color = Muted, fontSize = 11.sp)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        ControlPreview()
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { profileSaver.launch("The Survivalists.icp") },
                            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(13.dp)) {
                            Icon(Icons.Rounded.Download, null)
                            Spacer(Modifier.width(8.dp))
                            Text("EXPORT WINLATOR CONTROL PROFILE")
                        }
                        Text("Save the .icp file, then import it from Winlator's Input Controls screen and assign it to your game container.",
                            color = Muted, fontSize = 11.sp, lineHeight = 15.sp)
                        TextButton(onClick = { showMapping = true }, contentPadding = PaddingValues(0.dp)) {
                            Text("View button mappings")
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text("Windows PC edition only · Requires Winlator · No Apple Arcade game files",
                    color = Muted, fontSize = 11.sp)
                Spacer(Modifier.height(24.dp))
            }
        }
        if (showMapping) {
            AlertDialog(
                onDismissRequest = { showMapping = false },
                title = { Text("Control mapping") },
                text = { Text("Movement: WASD\nInteract: Space\nSprint: Left Shift\nCraft: C\nBuild: R\nMonkey command: Q\nJournal: Tab\nMap: M\nCancel: F\n\nBindings can be changed in Winlator to match your game's keyboard settings.") },
                confirmButton = { TextButton(onClick = { showMapping = false }) { Text("Close") } }
            )
        }
    }
}

private fun mark(value: Boolean) = if (value) "OK" else "—"

@Composable
private fun ControlPreview() {
    Surface(color = Color(0xFFF0F4EF), shape = RoundedCornerShape(15.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(11.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(0.9f), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(64.dp).background(Color(0xFFDDE8DE), CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Gamepad, null, tint = Leaf, modifier = Modifier.size(34.dp))
                }
                Text("MOVE", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
            Column(Modifier.weight(1.5f), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Chip("CRAFT"); Chip("BUILD"); Chip("MONKEY")
                }
                Spacer(Modifier.height(9.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Chip("INTERACT"); Chip("SPRINT")
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Chip("JOURNAL"); Chip("MAP"); Chip("CANCEL")
                }
            }
        }
    }
}

@Composable
private fun Chip(label: String) {
    Surface(color = Color.White, shape = RoundedCornerShape(8.dp)) {
        Text(label, color = Ink, fontSize = 8.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp))
    }
}

private fun openWinlator(context: Context) {
    val intent = Intent(Intent.ACTION_MAIN).apply {
        setClassName(WINLATOR_PACKAGE, "$WINLATOR_PACKAGE.MainActivity")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "Winlator is not installed. Opening its releases page.", Toast.LENGTH_LONG).show()
        openUrl(context, WINLATOR_RELEASES)
    } catch (_: SecurityException) {
        Toast.makeText(context, "Could not open Winlator.", Toast.LENGTH_LONG).show()
    }
}

private fun openWinlatorControls(context: Context) {
    val intent = Intent(Intent.ACTION_MAIN).apply {
        setClassName(WINLATOR_PACKAGE, "$WINLATOR_PACKAGE.MainActivity")
        putExtra("edit_input_controls", true)
        putExtra("selected_profile_id", 0)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "Install Winlator, then import the saved .icp profile from Input Controls.", Toast.LENGTH_LONG).show()
        openUrl(context, WINLATOR_RELEASES)
    } catch (_: SecurityException) {
        Toast.makeText(context, "Import the saved .icp profile manually from Winlator.", Toast.LENGTH_LONG).show()
    }
}

private fun openUrl(context: Context, url: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
}

private data class InstallScan(
    val exe: Boolean,
    val unity: Boolean,
    val assembly: Boolean,
    val data: Boolean
) {
    val ready get() = exe && unity && assembly && data
}

private data class Pending(val folder: DocumentFile, val depth: Int)

private fun inspect(root: DocumentFile?): InstallScan {
    if (root == null || !root.isDirectory) return InstallScan(false, false, false, false)
    val queue = ArrayDeque<Pending>()
    queue.add(Pending(root, 0))
    var count = 0
    var exe = false
    var unity = false
    var assembly = false
    var data = false
    while (queue.isNotEmpty() && count < 75000) {
        val current = queue.removeFirst()
        val children = runCatching { current.folder.listFiles().toList() }.getOrDefault(emptyList())
        for (child in children) {
            if (++count > 75000) break
            val name = child.name.orEmpty()
            if (child.isDirectory) {
                if (name.equals("TheSurvivalists_Data", true) || name.equals("The Survivalists_Data", true)) data = true
                if (current.depth < 48) queue.add(Pending(child, current.depth + 1))
            } else {
                if (name.equals("TheSurvivalists.exe", true) || name.equals("The Survivalists.exe", true)) exe = true
                if (name.equals("UnityPlayer.dll", true)) unity = true
                if (name.equals("GameAssembly.dll", true)) assembly = true
            }
        }
    }
    return InstallScan(exe, unity, assembly, data)
}
