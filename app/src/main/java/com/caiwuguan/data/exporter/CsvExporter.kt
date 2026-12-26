package com.caiwuguan.data.exporter

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import com.caiwuguan.domain.model.Bill
import java.io.File
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

/**
 * CSV 导出器
 */
@Singleton
class CsvExporter @Inject constructor() {

    companion object {
        private const val TAG = "CsvExporter"
        private val FILE_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")
    }

    /**
     * 导出账单为 CSV 文件
     */
    fun exportToCsv(context: Context, bills: List<Bill>): Uri? {
        try {
            val fileName = "财务官_${FILE_DATE_FORMAT.format(java.time.LocalDateTime.now())}.csv"
            val file = File(context.cacheDir, fileName)

            file.bufferedWriter(Charsets.UTF_8).use { writer ->
                writer.write(CsvSerializer.serialize(bills))
            }

            // 获取文件 Uri
            return FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to export CSV", e)
            return null
        }
    }

    /**
     * 创建分享 Intent
     */
    fun createShareIntent(uri: Uri): Intent {
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
