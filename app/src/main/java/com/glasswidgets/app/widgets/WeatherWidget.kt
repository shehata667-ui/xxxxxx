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
import com.glasswidgets.app.data.WidgetDataProvider
import com.glasswidgets.app.data.WidgetPreferences

class WeatherWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = WidgetPreferences(context).load()
        val weather = WidgetDataProvider.getWeather(settings)

        provideContent {
            WeatherContent(settings.glassStyle, weather)
        }
    }
}

@Composable
private fun WeatherContent(
    style: com.glasswidgets.app.data.GlassStyle,
    weather: com.glasswidgets.app.data.WeatherData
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
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = weather.cityDisplay,
                style = TextStyle(
                    color = primaryColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = weather.iconEmoji,
                style = TextStyle(fontSize = 24.sp)
            )
        }

        Spacer(modifier = GlanceModifier.height(4.dp))

        Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = "${weather.tempCelsius}°",
                style = TextStyle(
                    color = primaryColor,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = weather.condition,
                style = TextStyle(
                    color = accentColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                ),
                modifier = GlanceModifier
                    .background(ImageProvider(R.drawable.glass_pill_bg))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        Spacer(modifier = GlanceModifier.height(8.dp))

        Row(modifier = GlanceModifier.fillMaxWidth()) {
            Text(
                text = weather.highLow,
                style = TextStyle(color = secondaryColor, fontSize = 11.sp)
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            Text(
                text = weather.humidity,
                style = TextStyle(color = secondaryColor, fontSize = 11.sp)
            )
        }
    }
}

class WeatherWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WeatherWidget()
}
