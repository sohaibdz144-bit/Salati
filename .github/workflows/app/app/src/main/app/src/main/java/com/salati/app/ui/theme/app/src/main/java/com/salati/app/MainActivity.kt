package com.salati.app

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.batoulapps.adhan.*
import com.batoulapps.adhan.data.DateComponents
import com.salati.app.ui.theme.AppTheme
import com.salati.app.ui.theme.SalatiTheme
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

data class PrayerItem(val name: String, val time: Date, var isDone: Boolean = false)

enum class AppIconStyle(val aliasName: String, val title: String) {
    EMERALD("com.salati.app.IconEmerald", "أيقونة 1"),
    GOLD("com.salati.app.IconGold", "أيقونة النجمة"),
    MINIMAL("com.salati.app.IconMinimal", "أيقونة البوصلة")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var currentTheme by remember { mutableStateOf(AppTheme.EMERALD_DARK) }
            SalatiTheme(selectedTheme = currentTheme) {
                SalatiHomeScreen(
                    currentTheme = currentTheme,
                    onThemeChange = { currentTheme = it }
                )
            }
        }
    }
}

@Composable
fun SalatiHomeScreen(currentTheme: AppTheme, onThemeChange: (AppTheme) -> Unit) {
    val context = LocalContext.current
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    // حساب مواقيت قسنطينة (36.3650, 6.6147) - توقيت الجزائر
    val prayerList = remember {
        val coordinates = Coordinates(36.3650, 6.6147)
        val date = DateComponents.from(Date())
        val params = CalculationMethod.MUSLIM_WORLD_LEAGUE.parameters.apply {
            fajrAngle = 18.0
            ishaAngle = 17.0
        }
        val times = PrayerTimes(coordinates, date, params)
        mutableStateListOf(
            PrayerItem("الفجر", times.fajr),
            PrayerItem("الظهر", times.dhuhr),
            PrayerItem("العصر", times.asr),
            PrayerItem("المغرب", times.maghrib),
            PrayerItem("العشاء", times.isha)
        )
    }

    // عداد تنازلي حي
    var currentTime by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            currentTime = System.currentTimeMillis()
        }
    }

    val nextPrayer = prayerList.firstOrNull { it.time.time > currentTime } ?: prayerList.first()
    val diffMillis = (nextPrayer.time.time - currentTime).coerceAtLeast(0L)
    val hours = diffMillis / (1000 * 60 * 60)
    val minutes = (diffMillis / (1000 * 60)) % 60
    val seconds = (diffMillis / 1000) % 60

    val completedCount = prayerList.count { it.isDone }
    val streakDays = if (completedCount == 5) 1 else 0

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // الرأس + الـ Streak
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("صلاتي • قسنطينة", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Text("حافظ على صلاتك في وقتها", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.width(4.dp))
                        Text("$streakDays يوم", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // بطاقة الصلاة القادمة والعد التنازلي
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("الصلاة القادمة: ${nextPrayer.name}", color = MaterialTheme.colorScheme.onPrimary, fontSize = 18.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = String.format("%02d:%02d:%02d", hours, minutes, seconds),
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // قائمة الصلوات الخمس
            items(prayerList.size) { index ->
                val prayer = prayerList[index]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable { prayerList[index] = prayer.copy(isDone = !prayer.isDone) }
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (prayer.isDone) Icons.Default.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (prayer.isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(prayer.name, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                    }
                    Text(timeFormat.format(prayer.time), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }

            // قسم تغيير الثيمات
            item {
                Text("اختر الثيم:", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AppTheme.values()) { theme ->
                        FilterChip(
                            selected = currentTheme == theme,
                            onClick = { onThemeChange(theme) },
                            label = { Text(theme.title) }
                        )
                    }
                }
            }

            // قسم تغيير أيقونة التطبيق
            item {
                Text("تغيير أيقونة التطبيق:", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AppIconStyle.values()) { iconStyle ->
                        OutlinedButton(onClick = { changeIcon(context, iconStyle) }) {
                            Text(iconStyle.title)
                        }
                    }
                }
            }
        }
    }
}

fun changeIcon(context: Context, selectedIcon: AppIconStyle) {
    val pm = context.packageManager
    AppIconStyle.values().forEach { style ->
        val state = if (style == selectedIcon) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        else PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        pm.setComponentEnabledSetting(ComponentName(context, style.aliasName), state, PackageManager.DONT_KILL_APP)
    }
}
