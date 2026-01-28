package com.example.expensetracker.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.expensetracker.data.model.Expense
import com.example.expensetracker.data.model.TransactionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.poi.ss.usermodel.CellStyle
import org.apache.poi.ss.usermodel.FillPatternType
import org.apache.poi.ss.usermodel.IndexedColors
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileOutputStream
import java.time.format.DateTimeFormatter

class ExportManager(private val context: Context) {

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
    private val fileFormatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")

    suspend fun exportToExcel(expenses: List<Expense>): Uri? = withContext(Dispatchers.IO) {
        try {
            val workbook = XSSFWorkbook()
            val sheet = workbook.createSheet("记账记录")

            // 创建标题样式
            val headerStyle = workbook.createCellStyle().apply {
                fillForegroundColor = IndexedColors.GREY_25_PERCENT.index
                fillPattern = FillPatternType.SOLID_FOREGROUND
                val font = workbook.createFont().apply {
                    bold = true
                }
                setFont(font)
            }

            // 创建标题行
            val headerRow = sheet.createRow(0)
            val headers = listOf("日期", "类型", "分类", "金额", "描述")
            headers.forEachIndexed { index, header ->
                headerRow.createCell(index).apply {
                    setCellValue(header)
                    cellStyle = headerStyle
                }
            }

            // 填充数据
            expenses.forEachIndexed { index, expense ->
                val row = sheet.createRow(index + 1)
                row.createCell(0).setCellValue(expense.date.format(dateFormatter))
                row.createCell(1).setCellValue(
                    if (expense.type == TransactionType.EXPENSE) "支出" else "收入"
                )
                row.createCell(2).setCellValue(expense.category.displayName)
                row.createCell(3).setCellValue(expense.amount)
                row.createCell(4).setCellValue(expense.description)
            }

            // 自动调整列宽
            headers.indices.forEach { sheet.autoSizeColumn(it) }

            // 保存文件
            val fileName = "记账记录_${java.time.LocalDateTime.now().format(fileFormatter)}.xlsx"
            val file = File(context.getExternalFilesDir(null), fileName)
            FileOutputStream(file).use { outputStream ->
                workbook.write(outputStream)
            }
            workbook.close()

            // 返回文件 URI
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun exportToCsv(expenses: List<Expense>): Uri? = withContext(Dispatchers.IO) {
        try {
            val fileName = "记账记录_${java.time.LocalDateTime.now().format(fileFormatter)}.csv"
            val file = File(context.getExternalFilesDir(null), fileName)

            file.bufferedWriter().use { writer ->
                // 写入 BOM 以支持中文
                writer.write("\uFEFF")
                
                // 写入标题
                writer.write("日期,类型,分类,金额,描述\n")

                // 写入数据
                expenses.forEach { expense ->
                    val type = if (expense.type == TransactionType.EXPENSE) "支出" else "收入"
                    writer.write(
                        "${expense.date.format(dateFormatter)}," +
                        "$type," +
                        "${expense.category.displayName}," +
                        "${expense.amount}," +
                        "\"${expense.description}\"\n"
                    )
                }
            }

            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
