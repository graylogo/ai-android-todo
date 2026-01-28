package com.example.expensetracker.util

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import kotlinx.coroutines.tasks.await
import java.util.regex.Pattern
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReceiptScanner @Inject constructor() {

    private val recognizer = TextRecognition.getClient(ChineseTextRecognizerOptions.Builder().build())

    // 金额匹配正则表达式
    private val amountPattern = Pattern.compile(
        "(?:¥|￥|RMB)?\\s*(\\d+(?:[,，]\\d{3})*(?:\\.\\d{1,2})?)"
    )

    // 总计关键词
    private val totalKeywords = listOf(
        "合计", "总计", "小计", "应收", "实收", "总额", "金额",
        "TOTAL", "Total", "total", "SUM", "Sum"
    )

    suspend fun scanReceipt(context: Context, imageUri: Uri): ReceiptScanResult {
        return try {
            val image = InputImage.fromFilePath(context, imageUri)
            val result = recognizer.process(image).await()
            
            val text = result.text
            val amounts = extractAmounts(text)
            val totalAmount = findTotalAmount(text, amounts)

            ReceiptScanResult(
                success = true,
                fullText = text,
                detectedAmounts = amounts,
                suggestedAmount = totalAmount,
                error = null
            )
        } catch (e: Exception) {
            ReceiptScanResult(
                success = false,
                fullText = "",
                detectedAmounts = emptyList(),
                suggestedAmount = null,
                error = e.message
            )
        }
    }

    suspend fun scanReceipt(bitmap: Bitmap): ReceiptScanResult {
        return try {
            val image = InputImage.fromBitmap(bitmap, 0)
            val result = recognizer.process(image).await()
            
            val text = result.text
            val amounts = extractAmounts(text)
            val totalAmount = findTotalAmount(text, amounts)

            ReceiptScanResult(
                success = true,
                fullText = text,
                detectedAmounts = amounts,
                suggestedAmount = totalAmount,
                error = null
            )
        } catch (e: Exception) {
            ReceiptScanResult(
                success = false,
                fullText = "",
                detectedAmounts = emptyList(),
                suggestedAmount = null,
                error = e.message
            )
        }
    }

    private fun extractAmounts(text: String): List<Double> {
        val amounts = mutableListOf<Double>()
        val matcher = amountPattern.matcher(text)
        
        while (matcher.find()) {
            val amountStr = matcher.group(1)?.replace(",", "")?.replace("，", "")
            amountStr?.toDoubleOrNull()?.let { amounts.add(it) }
        }
        
        return amounts.distinct().sortedDescending()
    }

    private fun findTotalAmount(text: String, amounts: List<Double>): Double? {
        if (amounts.isEmpty()) return null

        // 查找包含总计关键词的行
        val lines = text.split("\n")
        for (line in lines) {
            if (totalKeywords.any { keyword -> line.contains(keyword, ignoreCase = true) }) {
                // 在这一行中查找金额
                val matcher = amountPattern.matcher(line)
                if (matcher.find()) {
                    val amountStr = matcher.group(1)?.replace(",", "")?.replace("，", "")
                    return amountStr?.toDoubleOrNull()
                }
            }
        }

        // 如果没有找到明确的总计，返回最大的金额
        return amounts.firstOrNull()
    }
}

data class ReceiptScanResult(
    val success: Boolean,
    val fullText: String,
    val detectedAmounts: List<Double>,
    val suggestedAmount: Double?,
    val error: String?
)
