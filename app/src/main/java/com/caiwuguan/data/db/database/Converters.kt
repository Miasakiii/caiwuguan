package com.caiwuguan.data.db.database

import androidx.room.TypeConverter
import com.caiwuguan.domain.model.BillType
import com.caiwuguan.domain.model.Category
import com.caiwuguan.domain.model.PaymentSource

class Converters {

    @TypeConverter
    fun fromCategory(value: Category): String = value.name

    @TypeConverter
    fun toCategory(value: String): Category =
        Category.entries.find { it.name == value } ?: Category.OTHER

    @TypeConverter
    fun fromBillType(value: BillType): String = value.name

    @TypeConverter
    fun toBillType(value: String): BillType =
        BillType.entries.find { it.name == value } ?: BillType.EXPENSE

    @TypeConverter
    fun fromPaymentSource(value: PaymentSource): String = value.name

    @TypeConverter
    fun toPaymentSource(value: String): PaymentSource =
        PaymentSource.entries.find { it.name == value } ?: PaymentSource.OTHER
}
