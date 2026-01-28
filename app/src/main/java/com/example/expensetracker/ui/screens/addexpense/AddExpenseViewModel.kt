package com.example.expensetracker.ui.screens.addexpense

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.data.model.Expense
import com.example.expensetracker.data.model.ExpenseCategory
import com.example.expensetracker.data.model.TransactionType
import com.example.expensetracker.data.repository.ExpenseRepository
import com.example.expensetracker.util.ReceiptScanner
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import javax.inject.Inject

data class AddExpenseUiState(
    val amount: String = "",
    val category: ExpenseCategory = ExpenseCategory.FOOD,
    val description: String = "",
    val date: LocalDateTime = LocalDateTime.now(),
    val type: TransactionType = TransactionType.EXPENSE,
    val isScanning: Boolean = false,
    val scanError: String? = null,
    val isSaving: Boolean = false
)

@HiltViewModel
class AddExpenseViewModel @Inject constructor(
    private val repository: ExpenseRepository,
    private val receiptScanner: ReceiptScanner,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val expenseId: Long? = savedStateHandle.get<String>("expenseId")?.toLongOrNull()

    private val _uiState = MutableStateFlow(AddExpenseUiState())
    val uiState = _uiState.asStateFlow()

    init {
        expenseId?.let { loadExpense(it) }
    }

    private fun loadExpense(id: Long) {
        viewModelScope.launch {
            repository.getExpenseById(id)?.let { expense ->
                _uiState.update {
                    it.copy(
                        amount = expense.amount.toString(),
                        category = expense.category,
                        description = expense.description,
                        date = expense.date,
                        type = expense.type
                    )
                }
            }
        }
    }

    fun updateAmount(amount: String) {
        _uiState.update { it.copy(amount = amount) }
    }

    fun updateCategory(category: ExpenseCategory) {
        _uiState.update { it.copy(category = category) }
    }

    fun updateDescription(description: String) {
        _uiState.update { it.copy(description = description) }
    }

    fun updateDate(date: LocalDateTime) {
        _uiState.update { it.copy(date = date) }
    }

    fun updateType(type: TransactionType) {
        _uiState.update { it.copy(type = type) }
    }

    fun scanReceipt(context: Context, imageUri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isScanning = true, scanError = null) }
            
            val result = receiptScanner.scanReceipt(context, imageUri)
            
            if (result.success && result.suggestedAmount != null) {
                _uiState.update {
                    it.copy(
                        amount = result.suggestedAmount.toString(),
                        isScanning = false
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isScanning = false,
                        scanError = result.error ?: "无法识别小票金额"
                    )
                }
            }
        }
    }

    fun scanReceipt(bitmap: Bitmap) {
        viewModelScope.launch {
            _uiState.update { it.copy(isScanning = true, scanError = null) }
            
            val result = receiptScanner.scanReceipt(bitmap)
            
            if (result.success && result.suggestedAmount != null) {
                _uiState.update {
                    it.copy(
                        amount = result.suggestedAmount.toString(),
                        isScanning = false
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isScanning = false,
                        scanError = result.error ?: "无法识别小票金额"
                    )
                }
            }
        }
    }

    fun clearScanError() {
        _uiState.update { it.copy(scanError = null) }
    }

    fun saveExpense(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val state = _uiState.value
            val amount = state.amount.toDoubleOrNull() ?: return@launch

            _uiState.update { it.copy(isSaving = true) }

            val expense = Expense(
                id = expenseId ?: 0,
                amount = amount,
                category = state.category,
                description = state.description,
                date = state.date,
                type = state.type
            )

            if (expenseId != null) {
                repository.updateExpense(expense)
            } else {
                repository.insertExpense(expense)
            }

            _uiState.update { it.copy(isSaving = false) }
            onSuccess()
        }
    }

    fun isValid(): Boolean {
        val state = _uiState.value
        return state.amount.toDoubleOrNull() != null && state.amount.toDouble() > 0
    }
}
