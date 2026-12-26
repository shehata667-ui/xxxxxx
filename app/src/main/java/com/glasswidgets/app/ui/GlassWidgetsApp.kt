package com.glasswidgets.app.ui

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glasswidgets.app.data.AppLanguage
import com.glasswidgets.app.data.GlassStyle
import com.glasswidgets.app.data.NoteTask
import com.glasswidgets.app.data.WidgetDataProvider
import com.glasswidgets.app.data.WidgetPreferences
import com.glasswidgets.app.data.WidgetSettings
import com.glasswidgets.app.ui.theme.AuroraBlue
import com.glasswidgets.app.ui.theme.AuroraCyan
import com.glasswidgets.app.ui.theme.AuroraViolet
import com.glasswidgets.app.ui.theme.DeepSpace
import com.glasswidgets.app.widgets.ClockCalendarWidgetReceiver
import com.glasswidgets.app.widgets.PrayerTimesWidgetReceiver
import com.glasswidgets.app.widgets.QuickNoteWidgetReceiver
import com.glasswidgets.app.widgets.WeatherWidgetReceiver
import com.glasswidgets.app.widgets.WidgetThemeHelper
import kotlinx.coroutines.launch

@Composable
fun GlassWidgetsApp() {
    val context = LocalContext.current
    val prefs = remember { WidgetPreferences(context) }
    var settings by remember { mutableStateOf(prefs.load()) }
    var newTaskText by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    val isAr = settings.language == AppLanguage.ARABIC
    val layoutDirection = if (isAr) LayoutDirection.Rtl else LayoutDirection.Ltr

    fun syncWidgets(updated: WidgetSettings) {
        settings = updated
        scope.launch {
            WidgetThemeHelper.updateAllWidgets(context)
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            DeepSpace,
                            Color(0xFF151E38),
                            Color(0xFF1E1B4B)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Text(
                    text = if (isAr) "ويدجت زجاجي" else "GlassWidgets",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
                Text(
                    text = if (isAr) {
                        "خصّص ودجات الشاشة الرئيسية وأضفها بلمسة واحدة"
                    } else {
                        "Customize your frosted glass home screen widgets"
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFFCBD5E1))
                )

                // Global Settings Card
                GlassCard(style = GlassStyle.OBSIDIAN_DARK) {
                    Text(
                        text = if (isAr) "الإعدادات العامة" else "Global Settings",
                        color = AuroraCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Language & Style Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = isAr,
                            onClick = {
                                prefs.saveLanguage(AppLanguage.ARABIC)
                                syncWidgets(prefs.load())
                            },
                            label = { Text("العربية") }
                        )
                        FilterChip(
                            selected = !isAr,
                            onClick = {
                                prefs.saveLanguage(AppLanguage.ENGLISH)
                                syncWidgets(prefs.load())
                            },
                            label = { Text("English") }
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = settings.glassStyle == GlassStyle.OBSIDIAN_DARK,
                            onClick = {
                                prefs.saveGlassStyle(GlassStyle.OBSIDIAN_DARK)
                                syncWidgets(prefs.load())
                            },
                            label = { Text(if (isAr) "زجاج داكن" else "Dark Glass") }
                        )
                        FilterChip(
                            selected = settings.glassStyle == GlassStyle.FROST_LIGHT,
                            onClick = {
                                prefs.saveGlassStyle(GlassStyle.FROST_LIGHT)
                                syncWidgets(prefs.load())
                            },
                            label = { Text(if (isAr) "زجاج فاتح" else "Light Frost") }
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // City Selector
                    Text(
                        text = if (isAr) "المدينة" else "City",
                        color = Color(0xFFCBD5E1),
                        fontSize = 13.sp
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WidgetDataProvider.supportedCities.forEach { city ->
                            FilterChip(
                                selected = settings.city == city,
                                onClick = {
                                    prefs.saveCity(city)
                                    syncWidgets(prefs.load())
                                },
                                label = { Text(WidgetDataProvider.cityLabel(city, settings.language)) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isAr) "نظام 24 ساعة" else "24-Hour Clock",
                            color = Color.White,
                            fontSize = 14.sp
                        )
                        Switch(
                            checked = settings.use24HourFormat,
                            onCheckedChange = { checked ->
                                prefs.saveUse24Hour(checked)
                                syncWidgets(prefs.load())
                            }
                        )
                    }
                }

                // 1. Clock & Hijri/Gregorian Calendar Preview
                val clockData = WidgetDataProvider.getClockCalendar(settings)
                WidgetPreviewSection(
                    title = if (isAr) "الساعة والتقويم الهجري والميلادي" else "Clock & Hijri/Gregorian Calendar",
                    addLabel = if (isAr) "إضافة للشاشة" else "Add Widget",
                    style = settings.glassStyle,
                    onAddClick = {
                        pinWidget(context, ClockCalendarWidgetReceiver::class.java, isAr)
                    }
                ) { primary, secondary, accent ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = clockData.timeText,
                            color = primary,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (clockData.amPmText.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = clockData.amPmText,
                                color = accent,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = clockData.dayOfWeek,
                            color = accent,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = clockData.hijriDate, color = primary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    Text(text = clockData.gregorianDate, color = secondary, fontSize = 12.sp)
                }

                // 2. Prayer Times Preview
                val prayerData = WidgetDataProvider.getPrayerSchedule(settings)
                WidgetPreviewSection(
                    title = if (isAr) "مواقيت الصلاة" else "Prayer Times",
                    addLabel = if (isAr) "إضافة للشاشة" else "Add Widget",
                    style = settings.glassStyle,
                    onAddClick = {
                        pinWidget(context, PrayerTimesWidgetReceiver::class.java, isAr)
                    }
                ) { primary, secondary, accent ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "${prayerData.cityDisplay} • ${prayerData.nextPrayerName}",
                            color = primary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = prayerData.countdownText,
                            color = accent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        prayerData.prayers.forEach { prayer ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = if (isAr) prayer.nameAr else prayer.nameEn,
                                    color = if (prayer.isNext) accent else secondary,
                                    fontSize = 11.sp,
                                    fontWeight = if (prayer.isNext) FontWeight.Bold else FontWeight.Normal
                                )
                                Text(
                                    text = prayer.formattedTime,
                                    color = primary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // 3. Weather Preview
                val weatherData = WidgetDataProvider.getWeather(settings)
                WidgetPreviewSection(
                    title = if (isAr) "الطقس" else "Weather",
                    addLabel = if (isAr) "إضافة للشاشة" else "Add Widget",
                    style = settings.glassStyle,
                    onAddClick = {
                        pinWidget(context, WeatherWidgetReceiver::class.java, isAr)
                    }
                ) { primary, secondary, accent ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = weatherData.cityDisplay, color = primary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Spacer(modifier = Modifier.weight(1f))
                        Text(text = weatherData.iconEmoji, fontSize = 24.sp)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(text = "${weatherData.tempCelsius}°", color = primary, fontSize = 36.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.weight(1f))
                        Text(text = weatherData.condition, color = accent, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(text = weatherData.highLow, color = secondary, fontSize = 11.sp)
                        Spacer(modifier = Modifier.weight(1f))
                        Text(text = weatherData.humidity, color = secondary, fontSize = 11.sp)
                    }
                }

                // 4. Quick Note / Productivity Preview & Editor
                WidgetPreviewSection(
                    title = if (isAr) "الملاحظة السريعة والمهام" else "Quick Note & Tasks",
                    addLabel = if (isAr) "إضافة للشاشة" else "Add Widget",
                    style = settings.glassStyle,
                    onAddClick = {
                        pinWidget(context, QuickNoteWidgetReceiver::class.java, isAr)
                    }
                ) { primary, secondary, accent ->
                    Text(
                        text = settings.quickNoteTitle,
                        color = accent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    settings.quickNoteItems.forEachIndexed { index, task ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    prefs.toggleTaskAt(index)
                                    syncWidgets(prefs.load())
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (task.done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (task.done) accent else secondary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = task.text,
                                color = if (task.done) secondary else primary,
                                textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None,
                                modifier = Modifier.weight(1f),
                                fontSize = 13.sp
                            )
                            IconButton(
                                onClick = {
                                    val updated = settings.quickNoteItems.toMutableList().apply {
                                        removeAt(index)
                                    }
                                    prefs.saveNoteTasks(updated)
                                    syncWidgets(prefs.load())
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = null,
                                    tint = secondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newTaskText,
                            onValueChange = { newTaskText = it },
                            placeholder = {
                                Text(if (isAr) "أضف مهمة جديدة..." else "Add a new task...")
                            },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                val trimmed = newTaskText.trim()
                                if (trimmed.isNotEmpty()) {
                                    val updated = settings.quickNoteItems + NoteTask(trimmed, false)
                                    prefs.saveNoteTasks(updated)
                                    newTaskText = ""
                                    syncWidgets(prefs.load())
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = accent
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun GlassCard(
    style: GlassStyle,
    content: @Composable ColumnScope.() -> Unit
) {
    val bgBrush = when (style) {
        GlassStyle.FROST_LIGHT -> Brush.linearGradient(
            listOf(Color(0xDDF8FAFC), Color(0xBBE2E8F0))
        )
        GlassStyle.OBSIDIAN_DARK -> Brush.linearGradient(
            listOf(Color(0x991E293B), Color(0x880F172A))
        )
    }
    val borderColor = when (style) {
        GlassStyle.FROST_LIGHT -> Color(0xAAFFFFFF)
        GlassStyle.OBSIDIAN_DARK -> Color(0x44FFFFFF)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(bgBrush)
            .border(1.dp, borderColor, RoundedCornerShape(24.dp))
            .padding(16.dp),
        content = content
    )
}

@Composable
private fun WidgetPreviewSection(
    title: String,
    addLabel: String,
    style: GlassStyle,
    onAddClick: () -> Unit,
    previewContent: @Composable ColumnScope.(primary: Color, secondary: Color, accent: Color) -> Unit
) {
    val primary = if (style == GlassStyle.FROST_LIGHT) Color(0xFF0F172A) else Color(0xFFF8FAFC)
    val secondary = if (style == GlassStyle.FROST_LIGHT) Color(0xFF475569) else Color(0xFFCBD5E1)
    val accent = if (style == GlassStyle.FROST_LIGHT) Color(0xFF0284C7) else AuroraCyan

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )
            Button(
                onClick = onAddClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AuroraBlue.copy(alpha = 0.25f),
                    contentColor = Color.White
                )
            ) {
                Text(text = addLabel, fontSize = 12.sp)
            }
        }

        GlassCard(style = style) {
            previewContent(primary, secondary, accent)
        }
    }
}

private fun pinWidget(
    context: Context,
    receiverClass: Class<*>,
    isArabic: Boolean
) {
    val appWidgetManager = AppWidgetManager.getInstance(context)
    val provider = ComponentName(context, receiverClass)
    if (appWidgetManager.isRequestPinAppWidgetSupported) {
        appWidgetManager.requestPinAppWidget(provider, null, null)
    } else {
        val msg = if (isArabic) {
            "اضغط مطولاً على الشاشة الرئيسية لإضافة الودجت"
        } else {
            "Long-press your home screen to add this widget"
        }
        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
    }
}
