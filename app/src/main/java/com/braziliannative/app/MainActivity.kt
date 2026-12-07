package com.braziliannative.app

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { App() }
    }
}

private fun queryName(ctx: Context, uri: Uri): String =
    try {
        ctx.contentResolver.query(uri, null, null, null, null)?.use { c ->
            val i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (i >= 0 && c.moveToFirst()) c.getString(i) else null
        }
    } catch (_: Exception) {
        null
    } ?: (uri.lastPathSegment ?: "Jogo")

@Composable
fun App() {
    val ctx = LocalContext.current
    val store = remember { GameStore(ctx) }
    var games by remember { mutableStateOf(store.load()) }
    var screen by remember { mutableStateOf("home") }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                ctx.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) {
            }
            store.add(Game(queryName(ctx, uri), uri))
            games = store.load()
            screen = "library"
        }
    }

    BackHandler(enabled = screen != "home") { screen = "home" }

    Box(Modifier.fillMaxSize().background(BgDark).statusBarsPadding()) {
        when (screen) {
            "library" -> LibraryScreen(
                games = games,
                onBack = { screen = "home" },
                onPlay = {
                    Toast.makeText(ctx, "Motor de recompilação ainda não integrado", Toast.LENGTH_LONG).show()
                },
                onRemove = { store.remove(it); games = store.load() },
                onImport = { picker.launch(arrayOf("*/*")) }
            )
            "perf" -> InfoScreen("DESEMPENHO", { screen = "home" }) { PerfInfo() }
            "settings" -> InfoScreen("CONFIGURAÇÕES", { screen = "home" }) {
                Text("Em breve: drivers Vulkan, controles e cache de shaders.", color = TextDim)
            }
            else -> HomeScreen(
                onLibrary = { screen = "library" },
                onImport = { picker.launch(arrayOf("*/*")) },
                onPerf = { screen = "perf" },
                onSettings = { screen = "settings" }
            )
        }
    }
}

@Composable
fun HomeScreen(onLibrary: () -> Unit, onImport: () -> Unit, onPerf: () -> Unit, onSettings: () -> Unit) {
    val shift by rememberRgbShift()
    Column(Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(24.dp))
        Box(
            Modifier.size(96.dp).border(5.dp, rgbBrush(shift), CircleShape),
            contentAlignment = Alignment.Center
        ) { Text("▶", fontSize = 38.sp, color = Color.White) }
        Spacer(Modifier.height(14.dp))
        Text(
            "BRAZILIAN NATIVE",
            style = TextStyle(brush = rgbBrush(shift, 600f), fontSize = 26.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
        )
        Spacer(Modifier.height(24.dp))
        MenuCard("🎮", "Biblioteca", "Seus jogos importados", onLibrary)
        MenuCard("📥", "Importar jogo", "Use o seu próprio arquivo", onImport)
        MenuCard("⚡", "Desempenho", "Checa se o aparelho atende os requisitos", onPerf)
        MenuCard("⚙️", "Configurações", "Vulkan, drivers e controles", onSettings)
    }
}

@Composable
fun MenuCard(emoji: String, title: String, subtitle: String, onClick: () -> Unit) {
    val shift by rememberRgbShift()
    Row(
        Modifier.fillMaxWidth().padding(vertical = 7.dp)
            .border(2.dp, rgbBrush(shift), RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(CardDark)
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(emoji, fontSize = 28.sp)
        Spacer(Modifier.width(14.dp))
        Column {
            Text(title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = TextDim, fontSize = 12.sp)
        }
    }
}

@Composable
fun InfoScreen(title: String, onBack: () -> Unit, content: @Composable () -> Unit) {
    val shift by rememberRgbShift()
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("← Voltar", color = TextDim, modifier = Modifier.clickable { onBack() }.padding(vertical = 8.dp))
        Spacer(Modifier.height(8.dp))
        Text(title, style = TextStyle(brush = rgbBrush(shift, 600f), fontSize = 24.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp))
        Spacer(Modifier.height(16.dp))
        content()
    }
}

@Composable
fun LibraryScreen(
    games: List<Game>,
    onBack: () -> Unit,
    onPlay: (Game) -> Unit,
    onRemove: (Game) -> Unit,
    onImport: () -> Unit
) {
    InfoScreen("BIBLIOTECA", onBack) {
        if (games.isEmpty()) {
            Text("Nenhum jogo ainda. Toque em Importar para escolher o seu arquivo.", color = TextDim)
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(games) { g ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(CardDark).padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(g.name, color = Color.White, modifier = Modifier.weight(1f), maxLines = 2)
                    Text("JOGAR", color = Color(0xFF00E676), fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onPlay(g) }.padding(8.dp))
                    Text("✕", color = Color(0xFFFF0040),
                        modifier = Modifier.clickable { onRemove(g) }.padding(8.dp))
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("+ IMPORTAR JOGO", color = Color(0xFF00E5FF), fontWeight = FontWeight.Bold,
            modifier = Modifier.clickable { onImport() }.padding(8.dp))
    }
}

@Composable
fun PerfInfo() {
    val ctx = LocalContext.current
    val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val mi = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
    val ramGb = mi.totalMem / (1024.0 * 1024.0 * 1024.0)
    val vulkan13 = ctx.packageManager.hasSystemFeature(PackageManager.FEATURE_VULKAN_HARDWARE_VERSION, 0x403000)
    val android13 = Build.VERSION.SDK_INT >= 33

    Text("${Build.MANUFACTURER} ${Build.MODEL}", color = Color.White, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(12.dp))
    Req("Android 13+", "Android ${Build.VERSION.RELEASE}", android13)
    Req("RAM 12 GB+", "%.1f GB".format(ramGb), ramGb >= 11.0)
    Req("Vulkan 1.3", if (vulkan13) "suportado" else "não suportado", vulkan13)
    Spacer(Modifier.height(12.dp))
    Text("Requisitos baseados no Peanuts Native. GPU Snapdragon é recomendada.", color = TextDim, fontSize = 12.sp)
}

@Composable
fun Req(label: String, value: String, ok: Boolean) {
    Row(Modifier.padding(vertical = 4.dp)) {
        Text(if (ok) "✅" else "❌")
        Spacer(Modifier.width(8.dp))
        Text("$label — $value", color = Color.White)
    }
}
