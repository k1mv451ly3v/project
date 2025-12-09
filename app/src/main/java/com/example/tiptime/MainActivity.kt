package com.example.tiptime

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tiptime.ui.theme.TipTimeTheme
import java.text.NumberFormat
import kotlin.math.ceil

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TipTimeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TipTimeLayout()
                }
            }
        }
    }
}

@Composable
fun TipTimeLayout() {
    var amountInput by remember { mutableStateOf("") }
    var tipPercentage by remember { mutableStateOf(15) } // По умолчанию 15%
    var roundUp by remember { mutableStateOf(false) }

    val amount = amountInput.toDoubleOrNull() ?: 0.0
    val tip = calculateTip(amount, tipPercentage, roundUp)

    Column(
        modifier = Modifier
            .statusBarsPadding()
            .padding(horizontal = 40.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Заголовок
        Text(
            text = stringResource(R.string.calculate_tip),
            modifier = Modifier
                .padding(top = 40.dp)
                .align(Alignment.Start),
            style = MaterialTheme.typography.headlineLarge
        )

        // Поле "Bill Amount"
        Text(
            text = stringResource(R.string.bill_amount),
            modifier = Modifier.align(Alignment.Start),
            style = MaterialTheme.typography.titleMedium
        )

        EditNumberField(
            value = amountInput,
            onValueChange = { amountInput = it },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Поле "Tip Percentage" с радиокнопками
        Text(
            text = stringResource(R.string.tip_percentage),
            modifier = Modifier.align(Alignment.Start),
            style = MaterialTheme.typography.titleMedium
        )

        TipPercentageOptions(
            selectedPercentage = tipPercentage,
            onPercentageSelected = { tipPercentage = it },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Переключатель "Round up tip?"
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Switch(
                checked = roundUp,
                onCheckedChange = { roundUp = it }
            )
            Text(
                text = stringResource(R.string.round_up_tip),
                modifier = Modifier.padding(start = 8.dp),
                style = MaterialTheme.typography.titleMedium
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Отображение суммы чаевых
        Text(
            text = stringResource(R.string.tip_amount, tip),
            style = MaterialTheme.typography.displayMedium
        )

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
fun EditNumberField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        placeholder = { Text("Enter bill amount") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier
    )
}

@Composable
fun TipPercentageOptions(
    selectedPercentage: Int,
    onPercentageSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val tipOptions = listOf(10, 15, 18, 20)
    val rowModifier = Modifier.fillMaxWidth()

    Column(modifier = modifier) {
        // Первая строка: 10% и 15%
        Row(modifier = rowModifier) {
            tipOptions.take(2).forEach { percentage ->
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .selectable(
                            selected = selectedPercentage == percentage,
                            onClick = { onPercentageSelected(percentage) },
                            role = Role.RadioButton
                        )
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedPercentage == percentage,
                        onClick = { onPercentageSelected(percentage) }
                    )
                    Text(
                        text = "$percentage%",
                        modifier = Modifier.padding(start = 8.dp),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }

        // Вторая строка: 18% и 20%
        Row(modifier = rowModifier) {
            tipOptions.drop(2).forEach { percentage ->
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .selectable(
                            selected = selectedPercentage == percentage,
                            onClick = { onPercentageSelected(percentage) },
                            role = Role.RadioButton
                        )
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedPercentage == percentage,
                        onClick = { onPercentageSelected(percentage) }
                    )
                    Text(
                        text = "$percentage%",
                        modifier = Modifier.padding(start = 8.dp),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

private fun calculateTip(
    amount: Double,
    tipPercentage: Int = 15,
    roundUp: Boolean = false
): String {
    var tip = tipPercentage / 100.0 * amount

    if (roundUp) {
        tip = ceil(tip)
    }

    return NumberFormat.getCurrencyInstance().format(tip)
}

@Preview(showBackground = true)
@Composable
fun TipTimeLayoutPreview() {
    TipTimeTheme {
        TipTimeLayout()
    }
}