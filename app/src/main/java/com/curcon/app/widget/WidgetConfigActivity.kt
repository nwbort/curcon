package com.curcon.app.widget

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import com.curcon.app.data.AppDatabase
import com.curcon.app.data.CurrencyPair
import com.curcon.app.ui.theme.CurConTheme
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class WidgetConfigActivity : ComponentActivity() {

    private val scope = MainScope()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setResult(RESULT_CANCELED)

        val appWidgetId = intent?.extras?.getInt(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val dao = AppDatabase.getInstance(this).currencyPairDao()

        setContent {
            CurConTheme {
                val pairs by dao.getAll().collectAsState(initial = emptyList())
                var selectedPair by remember { mutableStateOf<CurrencyPair?>(null) }
                var inputFirst by remember { mutableStateOf(true) }

                Scaffold(
                    topBar = {
                        TopAppBar(title = { Text("Configure Widget") })
                    }
                ) { padding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .padding(16.dp)
                    ) {
                        if (pairs.isEmpty()) {
                            Text(
                                text = "No currency pairs yet. Add some in the app first.",
                                style = MaterialTheme.typography.bodyLarge
                            )
                        } else {
                            Text(
                                text = "Choose a currency pair:",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyColumn(modifier = Modifier.weight(1f)) {
                                items(pairs) { pair ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .clickable { selectedPair = pair },
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (selectedPair?.id == pair.id)
                                                MaterialTheme.colorScheme.primaryContainer
                                            else MaterialTheme.colorScheme.surfaceContainerLow
                                        )
                                    ) {
                                        Text(
                                            text = "${pair.fromCurrency} / ${pair.toCurrency}",
                                            modifier = Modifier.padding(16.dp),
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                    }
                                }
                            }

                            selectedPair?.let { pair ->
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "Input currency:",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row {
                                    FilterChip(
                                        selected = inputFirst,
                                        onClick = { inputFirst = true },
                                        label = { Text(pair.fromCurrency) },
                                        modifier = Modifier.padding(end = 8.dp)
                                    )
                                    FilterChip(
                                        selected = !inputFirst,
                                        onClick = { inputFirst = false },
                                        label = { Text(pair.toCurrency) }
                                    )
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                androidx.compose.material3.Button(
                                    onClick = {
                                        scope.launch {
                                            configureWidget(appWidgetId, pair, inputFirst)
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Done")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private suspend fun configureWidget(
        appWidgetId: Int,
        pair: CurrencyPair,
        inputFirst: Boolean
    ) {
        val manager = GlanceAppWidgetManager(this)
        val glanceId = manager.getGlanceIdBy(appWidgetId)

        updateAppWidgetState(this, glanceId) { prefs ->
            prefs[CurrencyWidget.PREF_PAIR_ID] = pair.id
            prefs[CurrencyWidget.PREF_FROM_CURRENCY] = pair.fromCurrency
            prefs[CurrencyWidget.PREF_TO_CURRENCY] = pair.toCurrency
            prefs[CurrencyWidget.PREF_INPUT_FIRST] = inputFirst
            prefs[CurrencyWidget.PREF_RATE] = pair.exchangeRate.toString()
            prefs[CurrencyWidget.PREF_LAST_INPUT] = ""
            prefs[CurrencyWidget.PREF_LAST_RESULT] = ""
        }

        CurrencyWidget().update(this, glanceId)

        val result = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        setResult(RESULT_OK, result)
        finish()
    }
}
