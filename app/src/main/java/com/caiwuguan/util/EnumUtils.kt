package com.caiwuguan.util

import com.caiwuguan.domain.model.BillType
import com.caiwuguan.domain.model.Category
import com.caiwuguan.domain.model.InsightType
import com.caiwuguan.domain.model.PaymentSource
import com.caiwuguan.domain.model.Severity

/**
 * 安全的枚举转换工具 — 替代 enum.valueOf() 避免 IllegalArgumentException 崩溃
 */

fun String.toCategoryOrNull(): Category? =
    Category.entries.find { it.name == this }

fun String.toCategoryOrDefault(default: Category = Category.OTHER): Category =
    toCategoryOrNull() ?: default

fun String.toBillTypeOrNull(): BillType? =
    BillType.entries.find { it.name == this }

fun String.toBillTypeOrDefault(default: BillType = BillType.EXPENSE): BillType =
    toBillTypeOrNull() ?: default

fun String.toPaymentSourceOrNull(): PaymentSource? =
    PaymentSource.entries.find { it.name == this }

fun String.toPaymentSourceOrDefault(default: PaymentSource = PaymentSource.OTHER): PaymentSource =
    toPaymentSourceOrNull() ?: default

fun String.toInsightTypeOrNull(): InsightType? =
    InsightType.entries.find { it.name == this }

fun String.toInsightTypeOrDefault(
    default: InsightType = InsightType.PERSONALIZED_TIP
): InsightType = toInsightTypeOrNull() ?: default

fun String.toSeverityOrNull(): Severity? =
    Severity.entries.find { it.name == this }

fun String.toSeverityOrDefault(default: Severity = Severity.INFO): Severity =
    toSeverityOrNull() ?: default
