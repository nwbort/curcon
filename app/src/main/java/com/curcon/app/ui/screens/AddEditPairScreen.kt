package com.curcon.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.curcon.app.data.CurrencyPair
import com.curcon.app.viewmodel.CurrencyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditPairScreen(
    viewModel: CurrencyViewModel,
    pairId: Long? = null,
    onDone: () -> Unit
) {
    var fromCurrency by remember { mutableStateOf("") }
    var toCurrency by remember { mutableStateOf("") }
    var exchangeRate by remember { mutableStateOf("") }
    var existingPair by remember { mutableStateOf<CurrencyPair?>(null) }
    val isEdit = pairId != null

    LaunchedEffect(pairId) {
        if (pairId != null) {
            viewModel.getPairById(pairId)?.let { pair ->
                existingPair = pair
                fromCurrency = pair.fromCurrency
                toCurrency = pair.toCurrency
                exchangeRate = pair.exchangeRate.toString()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Edit Pair" else "Add Pair") },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
            OutlinedTextField(
                value = fromCurrency,
                onValueChange = { fromCurrency = it.uppercase().take(5) },
                label = { Text("From currency (e.g. VND)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters)
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = toCurrency,
                onValueChange = { toCurrency = it.uppercase().take(5) },
                label = { Text("To currency (e.g. AUD)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters)
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = exchangeRate,
                onValueChange = { exchangeRate = it },
                label = { Text("Exchange rate (1 ${fromCurrency.ifEmpty { "FROM" }} = ? ${toCurrency.ifEmpty { "TO" }})") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    val rate = exchangeRate.toDoubleOrNull()
                    if (fromCurrency.isNotBlank() && toCurrency.isNotBlank() && rate != null && rate > 0) {
                        if (isEdit && existingPair != null) {
                            viewModel.updatePair(
                                existingPair!!.copy(
                                    fromCurrency = fromCurrency,
                                    toCurrency = toCurrency,
                                    exchangeRate = rate
                                )
                            )
                        } else {
                            viewModel.addPair(fromCurrency, toCurrency, rate)
                        }
                        onDone()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = fromCurrency.isNotBlank()
                        && toCurrency.isNotBlank()
                        && exchangeRate.toDoubleOrNull() != null
                        && (exchangeRate.toDoubleOrNull() ?: 0.0) > 0
            ) {
                Text(if (isEdit) "Update" else "Add")
            }
        }
    }
}
