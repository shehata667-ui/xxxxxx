package com.glasswidgets.app.widgets

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.ImageProvider
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.glasswidgets.app.MainActivity
import com.glasswidgets.app.R
import com.glasswidgets.app.data.AppLanguage
import com.glasswidgets.app.data.WidgetDataProvider
import com.glasswidgets.app.data.WidgetPreferences

class PrayerTimesWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = WidgetPreferences(context).load()
        val schedule = WidgetDataProvider.getPrayerSchedule(settings)

        provideContent {
            PrayerTimesContent(settings.glassStyle, settings.language, schedule)
        }
    }
}

@Composable
private fun PrayerTimesContent(
    style: com.glasswidgets.app.data.GlassStyle,
    language: AppLanguage,
    schedule: com.glasswidgets.app.data.PrayerScheduleData
) {
    val primaryColor = WidgetThemeHelper.primaryTextColor(style)
    val secondaryColor = WidgetThemeHelper.secondaryTextColor(style)
    val accentColor = WidgetThemeHelper.accentColor(style)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(WidgetThemeHelper.backgroundProvider(style))
            .clickable(actionStartActivity<MainActivity>())
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${schedule.cityDisplay} • ${schedule.nextPrayerName}",
                style = TextStyle(
                    color = primaryColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = schedule.countdownText,
                style = TextStyle(
                    color = accentColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                ),
                modifier = GlanceModifier
                    .background(ImageProvider(R.drawable.glass_pill_bg))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }

        Spacer(modifier = GlanceModifier.height(10.dp))

        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            schedule.prayers.forEach { prayer ->
                val name = if (language == AppLanguage.ARABIC) prayer.nameAr else prayer.nameEn
                Column(
                    modifier = GlanceModifier
                        .defaultWeight()
                        .then(
                            if (prayer.isNext) {
                                GlanceModifier.background(ImageProvider(R.drawable.glass_pill_bg))
                            } else {
                                GlanceModifier
                            }
                        )
                        .padding(vertical = 6.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = name,
                        style = TextStyle(
                            color = if (prayer.isNext) accentColor else secondaryColor,
                            fontSize = 11.sp,
                            fontWeight = if (prayer.isNext) FontWeight.Bold else FontWeight.Normal
                        )
                    )
                    Spacer(modifier = GlanceModifier.height(3.dp))
                    Text(
                        text = prayer.formattedTime,
                        style = TextStyle(
                            color = primaryColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

class PrayerTimesWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = PrayerTimesWidget()
}
