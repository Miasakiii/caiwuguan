package com.caiwuguan.data.exporter

import com.caiwuguan.domain.model.Bill
import com.caiwuguan.domain.model.BillType
import com.caiwuguan.domain.model.PaymentSource
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * 纯 JVM CSV 序列化器，保持既有导出文件的表头、列顺序、金额精度与换行契约。
 */
object CsvSerializer {

    const val HEADER = "交易时间,交易类型,分类,商户,金额(元),来源,备注"

    private val DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    fun serialize(bills: List<Bill>): String = buildString {
        append(HEADER)
        append('\n')

        bills.forEach { bill ->
            val date = DATE_FORMAT.format(
                Instant.ofEpochMilli(bill.timestamp).atZone(ZoneId.systemDefault())
            )
            val type = if (bill.type == BillType.EXPENSE) "支出" else "收入"
            val amount = String.format(Locale.US, "%.2f", bill.amount / 100.0)
            val source = PaymentSource.entries.find { it.name == bill.source.name }?.displayName
                ?: bill.source.name

            append(escapeField(date))
            append(',')
            append(escapeField(type))
            append(',')
            append(escapeField(bill.category.displayName))
            append(',')
            append(escapeField(bill.merchant))
            append(',')
            append(amount)
            append(',')
            append(escapeField(source))
            append(',')
            append(escapeField(bill.description))
            append('\n')
        }
    }

    fun escapeField(field: String): String =
        if (field.contains(',') || field.contains('"') || field.contains('\n') || field.contains('\r')) {
            "\"${field.replace("\"", "\"\"")}\""
        } else {
            field
        }
}
