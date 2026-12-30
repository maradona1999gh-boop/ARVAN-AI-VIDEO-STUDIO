package com.arvan.aivideostudio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF090B16)
private val Panel = Color(0xFF15192B)
private val Violet = Color(0xFF9B7BFF)
private val Cyan = Color(0xFF55D6E8)
private val Muted = Color(0xFF9BA3BC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ArvanApp() }
    }
}

@Composable
private fun ArvanApp() {
    var page by remember { mutableStateOf("home") }
    BackHandler(enabled = page != "home") { page = "home" }
    MaterialTheme(colorScheme = darkColorScheme(primary = Violet, secondary = Cyan, background = Night, surface = Panel)) {
        Surface(Modifier.fillMaxSize(), color = Night) {
            when (page) {
                "text" -> FeaturePage("تبدیل متن به ویدیو", "سناریو یا ایده خود را وارد کن.", "TEXT TO VIDEO", Icons.Default.Movie) { page = "home" }
                "image" -> FeaturePage("تبدیل تصویر به ویدیو", "حرکت، دوربین و حس صحنه را تعریف کن.", "IMAGE TO VIDEO", Icons.Default.Image) { page = "home" }
                "storyboard" -> FeaturePage("استوری‌بورد هوشمند", "سناریو را به سکانس‌ها و نماهای تصویری تبدیل کن.", "AI STORYBOARD", Icons.Default.AutoAwesome) { page = "home" }
                "projects" -> FeaturePage("پروژه‌های من", "مدیریت پروژه‌ها در نسخه بعد اضافه می‌شود.", "PROJECT LIBRARY", Icons.Default.FolderOpen) { page = "home" }
                "settings" -> FeaturePage("تنظیمات استودیو", "اتصال سرویس‌های تولید در مرحله بعد پیکربندی می‌شود.", "STUDIO SETTINGS", Icons.Default.Settings) { page = "home" }
                else -> HomeScreen { page = it }
            }
        }
    }
}

@Composable
private fun HomeScreen(onOpen: (String) -> Unit) {
    LazyColumn(Modifier.fillMaxSize().background(Night), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).background(Brush.linearGradient(listOf(Violet, Cyan)), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.AutoAwesome, null, tint = Night, modifier = Modifier.size(26.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("ARVAN", fontSize = 21.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                    Text("AI VIDEO STUDIO", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { onOpen("settings") }) { Icon(Icons.Default.Settings, "Settings", tint = Muted) }
            }
        }
        item {
            Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF252044), Color(0xFF102C3A))), RoundedCornerShape(26.dp)).padding(22.dp)) {
                Text("YOUR IDEAS.\nCINEMATIC MOTION.", fontSize = 27.sp, lineHeight = 32.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(10.dp))
                Text("از یک ایده خام تا یک روایت تصویری؛ همه‌چیز از اینجا شروع می‌شود.", color = Color(0xFFD0D5E8), fontSize = 13.sp)
                Spacer(Modifier.height(18.dp))
                Button(onClick = { onOpen("text") }, colors = ButtonDefaults.buttonColors(containerColor = Violet), shape = RoundedCornerShape(14.dp)) {
                    Icon(Icons.Default.PlayArrow, null); Spacer(Modifier.width(6.dp)); Text("شروع ساخت ویدیو", fontWeight = FontWeight.Bold)
                }
            }
        }
        item { SectionTitle("CREATE", "روش ساخت را انتخاب کن") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CreationCard("متن به ویدیو", "TEXT TO VIDEO", Icons.Default.Movie, Modifier.weight(1f)) { onOpen("text") }
                CreationCard("تصویر به ویدیو", "IMAGE TO VIDEO", Icons.Default.Image, Modifier.weight(1f)) { onOpen("image") }
            }
        }
        item { CreationCard("استوری‌بورد هوشمند", "SCRIPT TO SCENES", Icons.Default.AutoAwesome, Modifier.fillMaxWidth()) { onOpen("storyboard") } }
        item { SectionTitle("WORKSPACE", "فضای کاری") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SmallAction("پروژه‌ها", Icons.Default.FolderOpen, Modifier.weight(1f)) { onOpen("projects") }
                SmallAction("تنظیمات", Icons.Default.Tune, Modifier.weight(1f)) { onOpen("settings") }
            }
        }
        item { Text("نسخه 0.1.0  •  موتور تولید ویدیو هنوز متصل نشده است", color = Muted, fontSize = 10.sp) }
    }
}

@Composable private fun SectionTitle(kicker: String, title: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(kicker, color = Cyan, fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun CreationCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(modifier.background(Panel, RoundedCornerShape(20.dp)).clickable(onClick = onClick).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(42.dp).background(Color(0xFF292342), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) { Icon(icon, null, tint = Violet) }
        Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Text(subtitle, color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
    }
}

@Composable
private fun SmallAction(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(modifier.background(Panel, RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Cyan); Spacer(Modifier.width(10.dp)); Text(title, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun FeaturePage(title: String, description: String, kicker: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Night).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = Color.White) }
            Text("ARVAN AI VIDEO STUDIO", color = Muted, fontSize = 11.sp, letterSpacing = 1.sp)
        }
        Spacer(Modifier.height(28.dp))
        Icon(icon, null, tint = Violet, modifier = Modifier.size(42.dp))
        Spacer(Modifier.height(16.dp))
        Text(kicker, color = Cyan, fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        Text(title, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(8.dp))
        Text(description, color = Muted, fontSize = 14.sp)
        Spacer(Modifier.height(24.dp))
        var prompt by remember { mutableStateOf("") }
        OutlinedTextField(value = prompt, onValueChange = { prompt = it }, modifier = Modifier.fillMaxWidth().height(150.dp), placeholder = { Text("ایده، سناریو یا توضیحات تصویری را اینجا بنوی…", color = Muted) }, shape = RoundedCornerShape(16.dp))
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AssistChip(onClick = {}, label = { Text("Cinematic") })
            AssistChip(onClick = {}, label = { Text("9:16") })
            AssistChip(onClick = {}, label = { Text("1080p target") })
        }
        Spacer(Modifier.height(18.dp))
        Button(onClick = {}, modifier = Modifier.fillMaxWidth().height(52.dp), enabled = false, shape = RoundedCornerShape(15.dp)) {
            Text("اتصال موتور تولید در مرحله بعد فعال می‌شود")
        }
        Spacer(Modifier.height(10.dp))
        Text("این نسخه رابط کاربری اولیه است؛ هیچ ویدیوی ساختگی یا نتیجه تولیدنشده نمایش داده نمی‌شود.", color = Muted, fontSize = 11.sp)
    }
}
