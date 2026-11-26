package com.aristide.arithmetic_calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.aristide.arithmetic_calculator.ui.CalculatorRoute
import com.aristide.arithmetic_calculator.ui.theme.ArithmeticcalculatorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ArithmeticcalculatorTheme {
                    CalculatorRoute()
            }
        }
    }
}

