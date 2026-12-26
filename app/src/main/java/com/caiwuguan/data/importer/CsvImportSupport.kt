package com.caiwuguan.data.importer

import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

internal enum class CsvColumn {
    TIME,
    TRANSACTION_TYPE,
    CATEGORY,
    COUNTERPARTY,
    PRODUCT,
    DIRECTION,
    AMOUNT,
    STATUS,
    TRANSACTION_ID
}

internal data class CsvHeaderMapping(val indices: Map<CsvColumn, Int>)

internal object CsvImportSupport {

    private val HEADER_ALIASES: Map<CsvColumn, Set<String>> = mapOf(
        CsvColumn.TIME to setOf("交易时间"),
        CsvColumn.TRANSACTION_TYPE to setOf("交易类型"),
        CsvColumn.CATEGORY to setOf("交易分类", "分类"),
        CsvColumn.COUNTERPARTY to setOf("交易对方", "对方", "商户名"),
        CsvColumn.PRODUCT to setOf("商品", "商品说明", "商品名称"),
        CsvColumn.DIRECTION to setOf("收/支", "收支"),
        CsvColumn.AMOUNT to setOf("金额(元)", "金额"),
        CsvColumn.STATUS to setOf("当前状态", "交易状态", "支付状态"),
        CsvColumn.TRANSACTION_ID to setOf("交易单号", "交易订单号", "订单号")
    )

    private val DATE_FORMAT = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss")
        .withResolverStyle(ResolverStyle.STRICT)
    private val AMOUNT_FORMAT = Regex("""(?:\d+(?:\.\d{1,2})?|\.\d{1,2})""")

    fun mapHeader(fields: List<String>, requiredColumns: Set<CsvColumn>): CsvHeaderMapping? {
        val normalizedFields = fields.map(::normalizeHeader)
        val indices = mutableMapOf<CsvColumn, Int>()

        for (column in CsvColumn.entries) {
            val aliases = HEADER_ALIASES.getValue(column)
            val matches = normalizedFields.withIndex().filter { it.value in aliases }
            if (matches.size > 1) return null
            if (matches.isEmpty()) {
                if (column in requiredColumns) return null
            } else {
                indices[column] = matches.single().index
            }
        }

        if (requiredColumns.any { it !in indices }) return null
        return CsvHeaderMapping(indices.toMap())
    }

    fun normalizeHeader(header: String): String = header
        .trim()
        .replace("\uFEFF", "")
        .replace("（", "(")
        .replace("）", ")")
        .replace(Regex("\\s+"), "")

    fun parseTimestamp(value: String): Long? = try {
        LocalDateTime.parse(value, DATE_FORMAT)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    } catch (e: java.time.DateTimeException) {
        null
    }

    fun parseAmount(value: String): Long? {
        val normalized = value
            .replace("￥", "")
            .replace("¥", "")
            .replace(",", "")
            .replace(Regex("\\s+"), "")
        if (!AMOUNT_FORMAT.matches(normalized)) return null

        return try {
            val amount = java.math.BigDecimal(normalized).movePointRight(2).longValueExact()
            amount.takeIf { it >= 0L }
        } catch (e: NumberFormatException) {
            null
        } catch (e: ArithmeticException) {
            null
        }
    }
}

internal fun CsvDocumentReader.Record.value(
    mapping: CsvHeaderMapping,
    column: CsvColumn
): String? = mapping.indices[column]?.let { fields.getOrNull(it)?.trim() }

internal fun CsvDocumentReader.Record.isBlank(): Boolean = fields.all { it.isBlank() }
