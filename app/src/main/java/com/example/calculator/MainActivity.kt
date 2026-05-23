package com.example.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.calculator.ui.theme.CalculatorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalculatorTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CalculatorApp(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun CalculatorApp(modifier: Modifier = Modifier) {
    var state by remember { mutableStateOf(CalculatorState()) }
    
    fun onAction(action: CalculatorAction) {
        when(action) {
            is CalculatorAction.Number -> {
                if(state.operation == null) {
                    if(state.number1.length >= 15) return
                    if(state.number1 == "0" && action.number == 0) return
                    val newNumber = if(state.number1 == "0" && action.number != 0) action.number.toString() else state.number1 + action.number
                    state = state.copy(number1 = newNumber)
                } else {
                    if(state.number2.length >= 15) return
                    if(state.number2 == "0" && action.number == 0) return
                    val newNumber = if(state.number2 == "0" && action.number != 0) action.number.toString() else state.number2 + action.number
                    state = state.copy(number2 = newNumber)
                }
            }
            is CalculatorAction.DoubleZero -> {
                if(state.operation == null) {
                    if(state.number1.length >= 14) return
                    if(state.number1.isEmpty() || state.number1 == "0") return
                    state = state.copy(number1 = state.number1 + "00")
                } else {
                    if(state.number2.length >= 14) return
                    if(state.number2.isEmpty() || state.number2 == "0") return
                    state = state.copy(number2 = state.number2 + "00")
                }
            }
            is CalculatorAction.Decimal -> {
                if(state.operation == null) {
                    if(!state.number1.contains(".")) {
                        state = state.copy(number1 = if (state.number1.isEmpty()) "0." else state.number1 + ".")
                    }
                } else {
                    if(!state.number2.contains(".")) {
                        state = state.copy(number2 = if (state.number2.isEmpty()) "0." else state.number2 + ".")
                    }
                }
            }
            is CalculatorAction.Clear -> {
                state = CalculatorState()
            }
            is CalculatorAction.Operation -> {
                if(state.number1.isNotBlank()) {
                    state = state.copy(operation = action.operation)
                }
            }
            is CalculatorAction.Calculate -> {
                val number1 = state.number1.toDoubleOrNull()
                val number2 = state.number2.toDoubleOrNull()
                if(number1 != null && number2 != null) {
                    val result = when(state.operation) {
                        is CalculatorOperation.Add -> number1 + number2
                        is CalculatorOperation.Subtract -> number1 - number2
                        is CalculatorOperation.Multiply -> number1 * number2
                        is CalculatorOperation.Divide -> if (number2 != 0.0) number1 / number2 else return
                        null -> return
                    }
                    val formattedResult = if (result % 1.0 == 0.0) {
                        result.toLong().toString()
                    } else {
                        result.toString()
                    }
                    state = state.copy(
                        number1 = formattedResult.take(15),
                        number2 = "",
                        operation = null
                    )
                }
            }
            is CalculatorAction.Delete -> {
                when {
                    state.number2.isNotBlank() -> state = state.copy(number2 = state.number2.dropLast(1))
                    state.operation != null -> state = state.copy(operation = null)
                    state.number1.isNotBlank() -> state = state.copy(number1 = state.number1.dropLast(1))
                }
            }
        }
    }
    
    CalculatorScreen(
        state = state,
        onAction = ::onAction,
        modifier = modifier
    )
}