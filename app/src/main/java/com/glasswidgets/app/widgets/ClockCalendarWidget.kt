package com.glasswidgets.app.widgets

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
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
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.glasswidgets.app.MainActivity
import com.glasswidgets.app.R
import com.glasswidgets.app.data.WidgetDataProvider
import com.glasswidgets.app.data.WidgetPreferences

class ClockCalendarWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = WidgetPreferences(context).load()
        val data = WidgetDataProvider.getClockCalendar(settings)

        provideContent {
            ClockCalendarContent(settings.glassStyle, data)
        }
    }
}

@Composable
private fun ClockCalendarContent(
    style: com.glasswidgets.app.data.GlassStyle,
    data: com.glasswidgets.app.data.ClockCalendarData
) {
    val primaryColor = WidgetThemeHelper.primaryTextColor(style)
    val secondaryColor = WidgetThemeHelper.secondaryTextColor(style)
    val accentColor = WidgetThemeHelper.accentColor(style)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(WidgetThemeHelper.backgroundProvider(style))
            .clickable(actionStartActivity<MainActivity>())
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = data.timeText,
                style = TextStyle(
                    color = primaryColor,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            if (data.amPmText.isNotEmpty()) {
                Spacer(modifier = GlanceModifier.width(6.dp))
                Text(
                    text = data.amPmText,
                    style = TextStyle(
                        color = accentColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    modifier = GlanceModifier.padding(bottom = 6.dp)
                )
            }
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = data.dayOfWeek,
                style = TextStyle(
                    color = accentColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                ),
                modifier = GlanceModifier
                    .background(androidx.glance.ImageProvider(R.drawable.glass_pill_bg))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }

        Spacer(modifier = GlanceModifier.height(10.dp))

        Text(
            text = data.hijriDate,
            style = TextStyle(
                color = primaryColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        )
        Spacer(modifier = GlanceModifier.height(2.dp))
        Text(
            text = data.gregorianDate,
            style = TextStyle(
                color = secondaryColor,
                fontSize = 12.sp
            )
        )
    }
}

class ClockCalendarWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = ClockCalendarWidget()
}
