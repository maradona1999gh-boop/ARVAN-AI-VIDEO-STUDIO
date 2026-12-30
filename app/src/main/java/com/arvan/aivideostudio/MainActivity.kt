package com.arvan.aivideostudio

import android.content.Intent
import android.net.Uri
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("arvan_settings", 0) }
    var page by remember { mutableStateOf("home") }
    var apiBaseUrl by remember { mutableStateOf(prefs.getString("api_base_url", "") ?: "") }
    BackHandler(enabled = page != "home") { page = "home" }
    MaterialTheme(colorScheme = darkColorScheme(primary = Violet, secondary = Cyan, background = Night, surface = Panel)) {
        Surface(Modifier.fillMaxSize(), color = Night) {
            when (page) {
                "text" -> FeaturePage("text_to_video", "تبدیل متن به ویدیو", "سناریو یا ایده خود را وارد کن.", "TEXT TO VIDEO", Icons.Default.Movie, apiBaseUrl) { page = "home" }
                "image" -> FeaturePage("image_to_video", "تبدیل تصویر به ویدیو", "لینک مستقیم تصویر عمومی را وارد کن.", "IMAGE TO VIDEO", Icons.Default.Image, apiBaseUrl) { page = "home" }
                "storyboard" -> FeaturePage("storyboard", "استوری‌بورد هوشمند", "سناریو را به سکانس‌ها و نماهای تصویری تبدیل کن. ابزار استوری‌بورد در مرحله بعد توسعه می‌یابد.", "AI STORYBOARD", Icons.Default.AutoAwesome, apiBaseUrl) { page = "home" }
                "projects" -> FeaturePage("projects", "پروژه‌های من", "مدیریت و آرشیو پروژه‌ها در نسخه بعد اضافه می‌شود.", "PROJECT LIBRARY", Icons.Default.FolderOpen, apiBaseUrl) { page = "home" }
                "settings" -> SettingsPage(apiBaseUrl, onSave = {
                    apiBaseUrl = it.trim().trimEnd('/')
                    prefs.edit().putString("api_base_url", apiBaseUrl).apply()
                    page = "home"
                }, onBack = { page = "home" })
                else -> HomeScreen(apiBaseUrl) { page = it }
            }
        }
    }
}

@Composable
private fun HomeScreen(apiBaseUrl: String, onOpen: (String) -> Unit) {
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
        item {
            val connected = apiBaseUrl.startsWith("https://")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(if (connected) Icons.Default.CloudDone else Icons.Default.CloudOff, null, tint = if (connected) Cyan else Muted, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (connected) "آدرس سرور ثبت شده است" else "برای شروع، سرور ابری را در تنظیمات وارد کن", color = Muted, fontSize = 11.sp)
            }
        }
        item { Text("نسخه 0.2.0 • موتور LTX-2.5 با اتصال سرور فعال می‌شود", color = Muted, fontSize = 10.sp) }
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
private fun SettingsPage(currentUrl: String, onSave: (String) -> Unit, onBack: () -> Unit) {
    var url by remember(currentUrl) { mutableStateOf(currentUrl) }
    Column(Modifier.fillMaxSize().background(Night).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = Color.White) }
            Text("تنظیمات اتصال ابری", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
        Spacer(Modifier.height(24.dp))
        Text("آدرس سرور API", color = Cyan, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = url, onValueChange = { url = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("https://your-service.onrender.com") }, singleLine = true)
        Spacer(Modifier.height(10.dp))
        Text("پس از Deploy کردن سرویس backend، آدرس عمومی آن را اینجا وارد کن. کلید LTX فقط روی سرور ذخیره می‌شود و در اپلیکیشن قرار نمی‌گیرد.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(18.dp))
        Button(onClick = { onSave(url) }, modifier = Modifier.fillMaxWidth(), enabled = url.startsWith("https://")) { Text("ذخیره آدرس سرور") }
    }
}

@Composable
private fun FeaturePage(type: String, title: String, description: String, kicker: String, icon: androidx.compose.ui.graphics.vector.ImageVector, apiBaseUrl: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var prompt by remember { mutableStateOf("") }
    var usePro by remember { mutableStateOf(false) }
    var fullHd by remember { mutableStateOf(false) }
    var duration by remember { mutableIntStateOf(8) }
    var imageUri by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var resultUrl by remember { mutableStateOf("") }
    var estimatedCost by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().background(Night).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = Color.White) }
            Text("ARVAN AI VIDEO STUDIO", color = Muted, fontSize = 11.sp, letterSpacing = 1.sp)
        }
        Spacer(Modifier.height(22.dp))
        Icon(icon, null, tint = Violet, modifier = Modifier.size(38.dp))
        Spacer(Modifier.height(12.dp))
        Text(kicker, color = Cyan, fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        Text(title, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(6.dp))
        Text(description, color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(16.dp))
        if (type == "image_to_video") {
            OutlinedTextField(value = imageUri, onValueChange = { imageUri = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("https://.../image.jpg") }, label = { Text("لینک مستقیم تصویر (HTTPS)") }, singleLine = true)
            Spacer(Modifier.height(10.dp))
        }
        OutlinedTextField(value = prompt, onValueChange = { prompt = it }, modifier = Modifier.fillMaxWidth().height(135.dp), placeholder = { Text("صحنه، حرکت دوربین، نور و حس سینمایی را توصیف کن…", color = Muted) }, shape = RoundedCornerShape(16.dp))
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !usePro, onClick = { usePro = false }, label = { Text("Fast") })
            FilterChip(selected = usePro, onClick = { usePro = true }, label = { Text("Pro") })
            FilterChip(selected = !fullHd, onClick = { fullHd = false }, label = { Text("720p") })
            FilterChip(selected = fullHd, onClick = { fullHd = true }, label = { Text("1080p") })
        }
        Text("مدت ویدیو: $duration ثانیه", color = Muted, fontSize = 11.sp)
        Slider(value = duration.toFloat(), onValueChange = { duration = it.toInt().coerceIn(4, 12) }, valueRange = 4f..12f, steps = 7)
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = {
                scope.launch {
                    busy = true
                    error = ""
                    resultUrl = ""
                    status = "در حال ارسال درخواست…"
                    try {
                        val model = if (usePro) "ltx-2-5-pro" else "ltx-2-5-fast"
                        val resolution = if (fullHd) "1080x1920" else "720x1280"
                        val created = VideoApi.create(apiBaseUrl, type, prompt.trim(), imageUri.trim(), model, duration, resolution)
                        val id = created.getString("id")
                        estimatedCost = created.optString("estimated_cost_usd")
                        status = "در صف تولید قرار گرفت. شناسه: $id"
                        var finished = false
                        repeat(90) {
                            if (!finished) {
                                delay(5000)
                                val current = VideoApi.status(apiBaseUrl, id, type)
                                when (current.optString("status")) {
                                    "completed" -> {
                                        resultUrl = current.optString("video_url")
                                        status = "تولید با موفقیت انجام شد."
                                        finished = true
                                    }
                                    "failed" -> {
                                        throw IllegalStateException(current.opt("error")?.toString() ?: "تولید ویدیو ناموفق بود.")
                                    }
                                    else -> status = "در حال تولید و پردازش…"
                                }
                            }
                        }
                        if (!finished) status = "تولید هنوز ادامه دارد؛ بعداً با شناسه $id وضعیت را بررسی کن."
                    } catch (e: Exception) {
                        error = e.message ?: "خطای نامشخص"
                        status = ""
                    } finally {
                        busy = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            enabled = type in setOf("text_to_video", "image_to_video") && !busy && apiBaseUrl.startsWith("https://") && prompt.trim().length >= 8 && (type != "image_to_video" || imageUri.startsWith("https://")),
            shape = RoundedCornerShape(15.dp)
        ) {
            if (busy) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            else Text("تولید ویدیو با هوش مصنوعی")
        }
        if (apiBaseUrl.isBlank()) Text("ابتدا آدرس سرور را از تنظیمات وارد کن.", color = Color(0xFFFFC078), fontSize = 11.sp)
        if (estimatedCost.isNotBlank()) Text("برآورد هزینه: $estimatedCost دلار (مبلغ نهایی تابع صورتحساب سرویس است)", color = Muted, fontSize = 11.sp)
        if (status.isNotBlank()) Text(status, color = Cyan, fontSize = 12.sp)
        if (error.isNotBlank()) Text(error, color = Color(0xFFFF8B8B), fontSize = 12.sp)
        if (resultUrl.startsWith("https://")) {
            Spacer(Modifier.height(10.dp))
            Button(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(resultUrl))) }, modifier = Modifier.fillMaxWidth()) { Text("مشاهده / دانلود ویدیو") }
        }
        Spacer(Modifier.height(8.dp))
        Text("تولید واقعی فقط با سرور Deploy‌شده و کلید معتبر LTX امکان‌پذیر است. برای Image-to-Video فعلاً باید لینک HTTPS عمومی تصویر ارائه شود.", color = Muted, fontSize = 10.sp)
    }
}
