package com.caiwuguan.data.importer

import com.caiwuguan.data.parser.CategoryClassifier
import com.caiwuguan.domain.model.Bill
import com.caiwuguan.domain.model.BillType
import com.caiwuguan.domain.model.Deduplicator
import com.caiwuguan.domain.model.DuplicateCheckResult
import com.caiwuguan.domain.model.PaymentSource
import com.caiwuguan.domain.repository.BillRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.io.InputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 微信账单 CSV 导入器。
 */
@Singleton
class WechatCsvImporter @Inject constructor(
    private val billRepository: BillRepository,
    private val categoryClassifier: CategoryClassifier,
    private val deduplicator: Deduplicator
) : Importer {

    companion object {
        // 微信 CSV 格式示例：
        // 交易时间,交易类型,交易对方,商品,收/支,金额(元),支付方式,当前状态,交易单号,商户单号,备注
        private val REQUIRED_COLUMNS = setOf(
            CsvColumn.TIME,
            CsvColumn.TRANSACTION_TYPE,
            CsvColumn.COUNTERPARTY,
            CsvColumn.PRODUCT,
            CsvColumn.DIRECTION,
            CsvColumn.AMOUNT,
            CsvColumn.STATUS
        )
        private val SUCCESS_STATUSES = setOf(
            "支付成功", "已收钱", "已转账", "收款成功", "交易成功", "成功"
        )
        private val SKIPPED_TRANSACTION_TYPES = setOf(
            "零钱提现", "零钱充值", "理财通", "信用卡还款"
        )
    }

    override suspend fun import(inputStream: InputStream): ImportResult {
        var importedCount = 0
        var duplicateCount = 0
        var failedCount = 0
        var skippedCount = 0

        try {
            val document = inputStream.use { stream ->
                CsvDocumentReader.read(stream) { fields ->
                    CsvImportSupport.mapHeader(fields, REQUIRED_COLUMNS) != null
                }
            }
            val mapping = CsvImportSupport.mapHeader(document.header.fields, REQUIRED_COLUMNS)
                ?: return ImportResult.Error("文件格式错误：微信账单表头缺少必要列")

            for (record in document.records.drop(document.headerIndex + 1)) {
                currentCoroutineContext().ensureActive()
                if (record.isBlank()) {
                    skippedCount++
                    continue
                }

                try {
                    when (val row = parseRow(record, mapping)) {
                        is ParsedRow.Invalid -> failedCount++
                        ParsedRow.Skip -> skippedCount++
                        is ParsedRow.Valid -> {
                            val duplicate = deduplicator.check(row.bill)
                            if (duplicate is DuplicateCheckResult.Duplicate) {
                                duplicateCount++
                            } else {
                                val insertedId = billRepository.insertBill(row.bill)
                                if (insertedId == -1L) {
                                    duplicateCount++
                                } else {
                                    importedCount++
                                }
                            }
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    failedCount++
                }
            }

            return ImportResult.Success(
                importedCount = importedCount,
                duplicateCount = duplicateCount,
                failedCount = failedCount,
                skippedCount = skippedCount
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: CsvDocumentReader.CsvReadException) {
            return ImportResult.Error(e.message ?: "文件格式错误")
        } catch (e: Exception) {
            return ImportResult.Error("导入失败：${e.message ?: "未知错误"}")
        }
    }

    private fun parseRow(
        record: CsvDocumentReader.Record,
        mapping: CsvHeaderMapping
    ): ParsedRow {
        if (REQUIRED_COLUMNS.any { mapping.indices.getValue(it) >= record.fields.size }) {
            return ParsedRow.Invalid
        }

        val transactionType = record.value(mapping, CsvColumn.TRANSACTION_TYPE).orEmpty()
        val status = record.value(mapping, CsvColumn.STATUS).orEmpty()
        if (status !in SUCCESS_STATUSES || transactionType in SKIPPED_TRANSACTION_TYPES) {
            return ParsedRow.Skip
        }

        val direction = record.value(mapping, CsvColumn.DIRECTION).orEmpty()
        val billType = when (direction) {
            "支出", "支" -> BillType.EXPENSE
            "收入", "收" -> BillType.INCOME
            else -> return ParsedRow.Skip
        }

        val date = record.value(mapping, CsvColumn.TIME).orEmpty()
        val timestamp = CsvImportSupport.parseTimestamp(date) ?: return ParsedRow.Invalid
        val amount = CsvImportSupport.parseAmount(
            record.value(mapping, CsvColumn.AMOUNT).orEmpty()
        ) ?: return ParsedRow.Invalid

        val counterparty = record.value(mapping, CsvColumn.COUNTERPARTY).orEmpty()
        val product = record.value(mapping, CsvColumn.PRODUCT).orEmpty()
        val merchant = counterparty.ifBlank { product }
        val category = categoryClassifier.classify(merchant, PaymentSource.WECHAT).first
        val transactionId = record.value(mapping, CsvColumn.TRANSACTION_ID)
            ?.takeIf { it.isNotBlank() }

        return ParsedRow.Valid(
            Bill(
                amount = amount,
                type = billType,
                category = category,
                merchant = merchant,
                description = product,
                source = PaymentSource.WECHAT,
                transactionId = transactionId,
                notificationText = record.fields.joinToString(","),
                isAutoRecorded = false,
                timestamp = timestamp
            )
        )
    }

    private sealed interface ParsedRow {
        data class Valid(val bill: Bill) : ParsedRow
        data object Invalid : ParsedRow
        data object Skip : ParsedRow
    }
}
