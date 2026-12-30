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
import androidx.compose.ui.text.input.PasswordVisualTransformation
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
    var page by remember { mutableStateOf("home") }
    var apiKey by remember { mutableStateOf(ApiKeyStore.load(context)) }
    BackHandler(enabled = page != "home") { page = "home" }
    MaterialTheme(colorScheme = darkColorScheme(primary = Violet, secondary = Cyan, background = Night, surface = Panel)) {
        Surface(Modifier.fillMaxSize(), color = Night) {
            when (page) {
                "text" -> FeaturePage("text_to_video", "تبدیل متن به ویدیو", "ایده یا سناریوی خود را به یک کلیپ سینمایی تبدیل کن.", "TEXT TO VIDEO", Icons.Default.Movie, apiKey) { page = "home" }
                "image" -> FeaturePage("image_to_video", "تبدیل تصویر به ویدیو", "با یک تصویر شروع کن و به آن حرکت بده.", "IMAGE TO VIDEO", Icons.Default.Image, apiKey) { page = "home" }
                "storyboard" -> FeaturePage("storyboard", "استوری‌بورد هوشمند", "ابزار استوری‌بورد در مرحله بعد توسعه می‌یابد.", "AI STORYBOARD", Icons.Default.AutoAwesome, apiKey) { page = "home" }
                "projects" -> FeaturePage("projects", "پروژه‌های من", "مدیریت و آرشیو پروژه‌ها در نسخه بعد اضافه می‌شود.", "PROJECT LIBRARY", Icons.Default.FolderOpen, apiKey) { page = "home" }
                "settings" -> SettingsPage(apiKey, onSave = {
                    ApiKeyStore.save(context, it)
                    apiKey = it.trim()
                    page = "home"
                }, onBack = { page = "home" })
                else -> HomeScreen(apiKey.isNotBlank()) { page = it }
            }
        }
    }
}

@Composable
private fun HomeScreen(connected: Boolean, onOpen: (String) -> Unit) {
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(if (connected) Icons.Default.CloudDone else Icons.Default.CloudOff, null, tint = if (connected) Cyan else Muted, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (connected) "کلید Agnes ثبت شده است" else "برای شروع، کلید API را در تنظیمات وارد کن", color = Muted, fontSize = 11.sp)
            }
        }
        item { Text("نسخه 0.3.1 • موتور ابری Agnes Video 2.5 Flash • کیفیت 720p", color = Muted, fontSize = 10.sp) }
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
private fun SettingsPage(currentKey: String, onSave: (String) -> Unit, onBack: () -> Unit) {
    var key by remember(currentKey) { mutableStateOf(currentKey) }
    Column(Modifier.fillMaxSize().background(Night).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back", tint = Color.White) }
            Text("تنظیمات اتصال Agnes AI", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
        Spacer(Modifier.height(24.dp))
        Text("کلید API", color = Cyan, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = key,
            onValueChange = { key = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("sk-...") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation()
        )
        Spacer(Modifier.height(10.dp))
        Text("کلید روی همین دستگاه با Android Keystore رمزگذاری می‌شود. آن را در چت یا GitHub قرار نده. این اتصال مستقیم برای تست شخصی است؛ برای انتشار عمومی، کلید باید پشت یک سرور امن نگهداری شود.", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(18.dp))
        Button(onClick = { onSave(key) }, modifier = Modifier.fillMaxWidth(), enabled = key.trim().isNotEmpty()) { Text("ذخیره کلید API") }
        TextButton(onClick = { onSave("") }, modifier = Modifier.fillMaxWidth()) { Text("پاک کردن کلید ذخیره‌شده") }
    }
}

@Composable
private fun FeaturePage(type: String, title: String, description: String, kicker: String, icon: androidx.compose.ui.graphics.vector.ImageVector, apiKey: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var prompt by remember { mutableStateOf("") }
    var duration by remember { mutableIntStateOf(5) }
    var imageUri by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var resultUrl by remember { mutableStateOf("") }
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
        Text("کیفیت: 720p عمودی • مدل رایگان Flash", color = Cyan, fontSize = 12.sp)
        Text("مدت ویدیو: $duration ثانیه", color = Muted, fontSize = 11.sp)
        Slider(value = duration.toFloat(), onValueChange = { duration = it.toInt().coerceIn(4, 12) }, valueRange = 4f..12f, steps = 7)
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = {
                scope.launch {
                    busy = true
                    error = ""
                    resultUrl = ""
                    status = "در حال ارسال درخواست به Agnes AI…"
                    try {
                        val created = VideoApi.create(apiKey, type, prompt.trim(), imageUri.trim(), duration)
                        val id = created.optString("video_id").ifBlank { created.optString("id") }
                        if (id.isBlank()) throw IllegalStateException("پاسخ سرویس شناسه ویدیو نداشت: $created")
                        status = "درخواست ثبت شد. شناسه: $id"
                        var finished = false
                        repeat(90) {
                            if (!finished) {
                                delay(5000)
                                val current = VideoApi.status(apiKey, id)
                                when (current.optString("status").lowercase()) {
                                    "completed", "succeeded", "success" -> {
                                        resultUrl = current.optString("url").ifBlank { current.optString("video_url") }
                                        if (resultUrl.isBlank()) throw IllegalStateException("ویدیو تکمیل شد اما لینک خروجی دریافت نشد.")
                                        status = "تولید با موفقیت انجام شد."
                                        finished = true
                                    }
                                    "failed", "error" -> throw IllegalStateException(current.opt("error")?.toString() ?: "تولید ویدیو ناموفق بود.")
                                    else -> {
                                        val progress = current.optInt("progress", -1)
                                        status = if (progress >= 0) "در حال تولید و پردازش… $progress%" else "در حال تولید و پردازش…"
                                    }
                                }
                            }
                        }
                        if (!finished) status = "تولید هنوز ادامه دارد؛ شناسه ویدیو: $id"
                    } catch (e: Exception) {
                        error = e.message ?: "خطای نامشخص"
                        status = ""
                    } finally {
                        busy = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            enabled = type in setOf("text_to_video", "image_to_video") && !busy && apiKey.isNotBlank() && prompt.trim().length >= 8 && (type != "image_to_video" || imageUri.startsWith("https://")),
            shape = RoundedCornerShape(15.dp)
        ) {
            if (busy) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            else Text("تولید ویدیو با هوش مصنوعی")
        }
        if (apiKey.isBlank()) Text("ابتدا کلید Agnes API را از تنظیمات وارد کن.", color = Color(0xFFFFC078), fontSize = 11.sp)
        if (status.isNotBlank()) Text(status, color = Cyan, fontSize = 12.sp)
        if (error.isNotBlank()) Text(error, color = Color(0xFFFF8B8B), fontSize = 12.sp)
        if (resultUrl.startsWith("https://")) {
            Spacer(Modifier.height(10.dp))
            Button(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(resultUrl))) }, modifier = Modifier.fillMaxWidth()) { Text("مشاهده / دانلود ویدیو") }
        }
        Spacer(Modifier.height(8.dp))
        Text("سهمیه رایگان، محدودیت درخواست و شرایط پروموشن تابع حساب Agnes هستند و ممکن است تغییر کنند. این اتصال مستقیم برای تست شخصی است.", color = Muted, fontSize = 10.sp)
    }
}
