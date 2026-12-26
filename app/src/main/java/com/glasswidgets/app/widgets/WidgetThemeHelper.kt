package com.glasswidgets.app.widgets

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.glance.ImageProvider
import androidx.glance.appwidget.updateAll
import androidx.glance.unit.ColorProvider
import com.glasswidgets.app.R
import com.glasswidgets.app.data.GlassStyle

object WidgetThemeHelper {
    fun backgroundProvider(style: GlassStyle): ImageProvider = when (style) {
        GlassStyle.FROST_LIGHT -> ImageProvider(R.drawable.glass_widget_bg)
        GlassStyle.OBSIDIAN_DARK -> ImageProvider(R.drawable.glass_widget_bg_dark)
    }

    fun primaryTextColor(style: GlassStyle): ColorProvider = when (style) {
        GlassStyle.FROST_LIGHT -> ColorProvider(Color(0xFF0F172A))
        GlassStyle.OBSIDIAN_DARK -> ColorProvider(Color(0xFFF8FAFC))
    }

    fun secondaryTextColor(style: GlassStyle): ColorProvider = when (style) {
        GlassStyle.FROST_LIGHT -> ColorProvider(Color(0xFF334155))
        GlassStyle.OBSIDIAN_DARK -> ColorProvider(Color(0xFFCBD5E1))
    }

    fun accentColor(style: GlassStyle): ColorProvider = when (style) {
        GlassStyle.FROST_LIGHT -> ColorProvider(Color(0xFF0284C7))
        GlassStyle.OBSIDIAN_DARK -> ColorProvider(Color(0xFF5EEAD4))
    }

    suspend fun updateAllWidgets(context: Context) {
        ClockCalendarWidget().updateAll(context)
        PrayerTimesWidget().updateAll(context)
        WeatherWidget().updateAll(context)
        QuickNoteWidget().updateAll(context)
    }
}
