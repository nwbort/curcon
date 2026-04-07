package com.curcon.app.widget

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.updateAppWidgetState
import com.curcon.app.data.AppDatabase
import com.curcon.app.ui.theme.CurConTheme
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.RoundingMode

class WidgetConvertActivity : ComponentActivity() {

    private val scope = MainScope()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val pairId = intent.getLongExtra("pairId", -1L)
        val inputFirst = intent.getBooleanExtra("inputFirst", true)

        if (pairId == -1L) {
            finish()
            return
        }

        val dao = AppDatabase.getInstance(this).currencyPairDao()

        setContent {
            CurConTheme {
                var fromCurrency by remember { mutableStateOf("") }
                var toCurrency by remember { mutableStateOf("") }
                var rate by remember { mutableStateOf(BigDecimal.ONE) }
                var inputValue by remember { mutableStateOf("") }
                var resultValue by remember { mutableStateOf("") }
                val focusRequester = remember { FocusRequester() }

                val inputCurrency = if (inputFirst) fromCurrency else toCurrency
                val resultCurrency = if (inputFirst) toCurrency else fromCurrency

                LaunchedEffect(pairId) {
                    dao.getById(pairId)?.let { pair ->
                        fromCurrency = pair.fromCurrency
                        toCurrency = pair.toCurrency
                        rate = BigDecimal(pair.exchangeRate)
                    }
                    focusRequester.requestFocus()
                }

                fun calculate() {
                    val input = inputValue.toBigDecimalOrNull() ?: return
                    val effectiveRate = if (inputFirst) rate else {
                        BigDecimal.ONE.divide(rate, 10, RoundingMode.HALF_UP)
                    }
                    resultValue = input.multiply(effectiveRate)
                        .setScale(6, RoundingMode.HALF_UP)
                        .stripTrailingZeros()
                        .toPlainString()
                }

                fun done() {
                    calculate()
                    scope.launch {
                        updateAllWidgets(pairId, inputValue, resultValue)
                        finish()
                    }
                }

                Scaffold(
                    topBar = {
                        TopAppBar(title = { Text("$fromCurrency / $toCurrency") })
                    }
                ) { padding ->
                    Column(
                        modifier = Modifier
                            .padding(padding)
                            .padding(16.dp)
                    ) {
                        OutlinedTextField(
                            value = inputValue,
                            onValueChange = {
                                inputValue = it
                                calculate()
                            },
                            label = { Text(inputCurrency) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { done() })
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        if (resultValue.isNotEmpty()) {
                            Text(
                                text = "$inputValue $inputCurrency = $resultValue $resultCurrency",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(onClick = { finish() }) {
                                Text("Cancel")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { done() },
                                enabled = inputValue.toBigDecimalOrNull() != null
                            ) {
                                Text("Update Widget")
                            }
                        }
                    }
                }
            }
        }
    }

    private suspend fun updateAllWidgets(pairId: Long, input: String, result: String) {
        val manager = GlanceAppWidgetManager(this)
        val glanceIds = manager.getGlanceIds(CurrencyWidget::class.java)

        for (glanceId in glanceIds) {
            updateAppWidgetState(this, glanceId) { prefs ->
                if (prefs[CurrencyWidget.PREF_PAIR_ID] == pairId) {
                    prefs[CurrencyWidget.PREF_LAST_INPUT] = input
                    prefs[CurrencyWidget.PREF_LAST_RESULT] = result
                }
            }
            CurrencyWidget().update(this, glanceId)
        }
    }
}
