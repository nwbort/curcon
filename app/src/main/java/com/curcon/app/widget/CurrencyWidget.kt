package com.curcon.app.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.appwidget.cornerRadius
import java.math.BigDecimal
import java.math.RoundingMode

class CurrencyWidget : GlanceAppWidget() {

    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

    override val sizeMode = SizeMode.Responsive(
        setOf(
            androidx.compose.ui.unit.DpSize(120.dp, 48.dp),
            androidx.compose.ui.unit.DpSize(200.dp, 48.dp),
            androidx.compose.ui.unit.DpSize(280.dp, 100.dp),
        )
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            GlanceTheme {
                WidgetContent()
            }
        }
    }

    @Composable
    private fun WidgetContent() {
        val prefs = currentState<Preferences>()
        val pairId = prefs[PREF_PAIR_ID] ?: -1L
        val fromCurrency = prefs[PREF_FROM_CURRENCY] ?: "???"
        val toCurrency = prefs[PREF_TO_CURRENCY] ?: "???"
        val inputFirst = prefs[PREF_INPUT_FIRST] ?: true
        val lastInput = prefs[PREF_LAST_INPUT] ?: ""
        val lastResult = prefs[PREF_LAST_RESULT] ?: ""

        val inputCurrency = if (inputFirst) fromCurrency else toCurrency
        val resultCurrency = if (inputFirst) toCurrency else fromCurrency

        val intent = Intent("com.curcon.app.WIDGET_CONVERT").apply {
            setClassName("com.curcon.app", "com.curcon.app.widget.WidgetConvertActivity")
            putExtra("pairId", pairId)
            putExtra("inputFirst", inputFirst)
        }

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.widgetBackground)
                .cornerRadius(16.dp)
                .padding(12.dp)
                .clickable(actionStartActivity(intent)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (pairId == -1L) {
                Text(
                    text = "Tap to set up",
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurface,
                        fontSize = 14.sp
                    )
                )
            } else {
                Text(
                    text = "$fromCurrency / $toCurrency",
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                )
                if (lastInput.isNotEmpty()) {
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$lastInput $inputCurrency",
                            style = TextStyle(
                                color = GlanceTheme.colors.primary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = GlanceModifier.width(8.dp))
                        Text(
                            text = "=",
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurface,
                                fontSize = 14.sp
                            )
                        )
                        Spacer(modifier = GlanceModifier.width(8.dp))
                        Text(
                            text = "$lastResult $resultCurrency",
                            style = TextStyle(
                                color = GlanceTheme.colors.secondary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                } else {
                    Spacer(modifier = GlanceModifier.height(4.dp))
                    Text(
                        text = "Tap to convert",
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurface,
                            fontSize = 12.sp
                        )
                    )
                }
            }
        }
    }

    companion object {
        val PREF_PAIR_ID = longPreferencesKey("pair_id")
        val PREF_FROM_CURRENCY = stringPreferencesKey("from_currency")
        val PREF_TO_CURRENCY = stringPreferencesKey("to_currency")
        val PREF_INPUT_FIRST = booleanPreferencesKey("input_first")
        val PREF_LAST_INPUT = stringPreferencesKey("last_input")
        val PREF_LAST_RESULT = stringPreferencesKey("last_result")
        val PREF_RATE = stringPreferencesKey("rate")
    }
}
