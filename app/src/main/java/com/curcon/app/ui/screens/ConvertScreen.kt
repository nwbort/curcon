package com.curcon.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.curcon.app.data.CurrencyPair
import com.curcon.app.viewmodel.CurrencyViewModel
import java.math.BigDecimal
import java.math.RoundingMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConvertScreen(
    viewModel: CurrencyViewModel,
    pairId: Long,
    onBack: () -> Unit
) {
    var pair by remember { mutableStateOf<CurrencyPair?>(null) }
    var fromValue by remember { mutableStateOf("") }
    var toValue by remember { mutableStateOf("") }
    var isEditingFrom by remember { mutableStateOf(true) }
    var reversed by remember { mutableStateOf(false) }

    LaunchedEffect(pairId) {
        pair = viewModel.getPairById(pairId)
    }

    val currentPair = pair ?: return

    val displayFrom = if (reversed) currentPair.toCurrency else currentPair.fromCurrency
    val displayTo = if (reversed) currentPair.fromCurrency else currentPair.toCurrency
    val effectiveRate = if (reversed) {
        BigDecimal.ONE.divide(BigDecimal(currentPair.exchangeRate), 10, RoundingMode.HALF_UP)
    } else {
        BigDecimal(currentPair.exchangeRate)
    }

    fun recalculate() {
        if (isEditingFrom) {
            val input = fromValue.toBigDecimalOrNull()
            toValue = if (input != null) {
                input.multiply(effectiveRate)
                    .setScale(6, RoundingMode.HALF_UP)
                    .stripTrailingZeros()
                    .toPlainString()
            } else ""
        } else {
            val input = toValue.toBigDecimalOrNull()
            fromValue = if (input != null) {
                input.divide(effectiveRate, 6, RoundingMode.HALF_UP)
                    .stripTrailingZeros()
                    .toPlainString()
            } else ""
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("$displayFrom to $displayTo") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        reversed = !reversed
                        fromValue = ""
                        toValue = ""
                    }) {
                        Icon(Icons.Default.SwapVert, contentDescription = "Swap direction")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Rate: 1 $displayFrom = ${effectiveRate.setScale(6, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()} $displayTo",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = fromValue,
                onValueChange = {
                    fromValue = it
                    isEditingFrom = true
                    recalculate()
                },
                label = { Text(displayFrom) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.SwapVert,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = toValue,
                onValueChange = {
                    toValue = it
                    isEditingFrom = false
                    recalculate()
                },
                label = { Text(displayTo) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
        }
    }
}
