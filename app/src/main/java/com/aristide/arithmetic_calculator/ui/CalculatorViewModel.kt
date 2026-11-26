package com.aristide.arithmetic_calculator.ui

import androidx.lifecycle.ViewModel
import com.aristide.arithmetic_calculator.domain.Operation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CalculatorViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    fun onFirstInputChange(text: String) = _uiState.update { it.withFirstInput(text) }

    fun onSecondInputChange(text: String) = _uiState.update { it.withSecondInput(text) }

    fun onOperationChange(operation: Operation) = _uiState.update { it.withOperation(operation) }

    fun onCalculate() = _uiState.update { it.calculated() }

    fun onReset() = _uiState.update { CalculatorUiState() }
}
