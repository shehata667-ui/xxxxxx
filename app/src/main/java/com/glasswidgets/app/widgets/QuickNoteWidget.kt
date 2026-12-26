package com.glasswidgets.app.widgets

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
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
import androidx.glance.text.TextDecoration
import androidx.glance.text.TextStyle
import com.glasswidgets.app.MainActivity
import com.glasswidgets.app.data.WidgetPreferences
import com.glasswidgets.app.data.WidgetSettings

private val TaskIndexKey = ActionParameters.Key<Int>("task_index")

class ToggleNoteTaskAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val index = parameters[TaskIndexKey] ?: return
        WidgetPreferences(context).toggleTaskAt(index)
        QuickNoteWidget().update(context, glanceId)
    }
}

class QuickNoteWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val settings = WidgetPreferences(context).load()
        provideContent {
            QuickNoteContent(settings)
        }
    }
}

@Composable
private fun QuickNoteContent(settings: WidgetSettings) {
    val style = settings.glassStyle
    val primaryColor = WidgetThemeHelper.primaryTextColor(style)
    val secondaryColor = WidgetThemeHelper.secondaryTextColor(style)
    val accentColor = WidgetThemeHelper.accentColor(style)

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(WidgetThemeHelper.backgroundProvider(style))
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .clickable(actionStartActivity<MainActivity>()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = settings.quickNoteTitle,
                style = TextStyle(
                    color = accentColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Spacer(modifier = GlanceModifier.defaultWeight())
            val doneCount = settings.quickNoteItems.count { it.done }
            Text(
                text = "$doneCount/${settings.quickNoteItems.size}",
                style = TextStyle(color = secondaryColor, fontSize = 12.sp)
            )
        }

        Spacer(modifier = GlanceModifier.height(8.dp))

        settings.quickNoteItems.take(4).forEachIndexed { idx, task ->
            val icon = if (task.done) "☑" else "☐"
            Row(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .clickable(
                        actionRunCallback<ToggleNoteTaskAction>(
                            actionParametersOf(TaskIndexKey to idx)
                        )
                    )
                    .padding(vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$icon ${task.text}",
                    style = TextStyle(
                        color = if (task.done) secondaryColor else primaryColor,
                        fontSize = 13.sp,
                        textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

class QuickNoteWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = QuickNoteWidget()
}
