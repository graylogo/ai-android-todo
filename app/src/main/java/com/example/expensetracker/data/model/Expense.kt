package com.example.expensetracker.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,
    val category: ExpenseCategory,
    val description: String,
    val date: LocalDateTime,
    val type: TransactionType,
    val receiptImagePath: String? = null,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
)

enum class ExpenseCategory(val displayName: String, val icon: String) {
    FOOD("餐饮", "🍔"),
    TRANSPORT("交通", "🚗"),
    SHOPPING("购物", "🛍️"),
    ENTERTAINMENT("娱乐", "🎬"),
    HEALTHCARE("医疗", "🏥"),
    EDUCATION("教育", "📚"),
    HOUSING("住房", "🏠"),
    UTILITIES("水电", "💡"),
    INCOME("收入", "💰"),
    OTHER("其他", "📝")
}

enum class TransactionType {
    EXPENSE,  // 支出
    INCOME    // 收入
}
