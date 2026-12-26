package com.caiwuguan.data.importer

import java.io.IOException
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction

/**
 * 纯 JVM CSV 文档读取器。
 *
 * 仅接受 UTF-8（可含 BOM）与 GBK；解码和表头验证都通过后才返回文档，
 * 避免把乱码或非账单文件当成有效导入文件。
 */
object CsvDocumentReader {

    data class Record(
        val number: Int,
        val fields: List<String>
    )

    data class Document(
        val records: List<Record>,
        val charset: Charset,
        val headerIndex: Int
    ) {
        val header: Record get() = records[headerIndex]
    }

    class CsvReadException(message: String, cause: Throwable? = null) : IOException(message, cause)

    private data class Candidate(val charset: Charset, val offset: Int)

    private val UTF_8_BOM = byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte())
    private val UTF_16_BE_BOM = byteArrayOf(0xFE.toByte(), 0xFF.toByte())
    private val UTF_16_LE_BOM = byteArrayOf(0xFF.toByte(), 0xFE.toByte())
    private val GBK: Charset = Charset.forName("GBK")

    /**
     * 读取并验证 CSV 文档。输入流由调用方负责关闭。
     *
     * @param headerValidator 判断一条 CSV 记录是否为目标账单表头。
     */
    fun read(
        inputStream: InputStream,
        headerValidator: (List<String>) -> Boolean
    ): Document {
        val bytes = inputStream.readBytes()
        val candidates = when {
            bytes.startsWith(UTF_8_BOM) -> listOf(Candidate(Charsets.UTF_8, UTF_8_BOM.size))
            bytes.startsWith(UTF_16_BE_BOM) || bytes.startsWith(UTF_16_LE_BOM) ->
                throw CsvReadException("文件编码错误：仅支持 UTF-8（可含 BOM）和 GBK")
            else -> listOf(Candidate(Charsets.UTF_8, 0), Candidate(GBK, 0))
        }

        var decodedCandidateCount = 0
        var parsedCandidateCount = 0
        var parseFailure: CsvReadException? = null

        for (candidate in candidates) {
            val text = try {
                decodeStrictly(bytes, candidate)
            } catch (e: CharacterCodingException) {
                if (candidates.size == 1) {
                    throw CsvReadException("文件编码错误：UTF-8 BOM 文件包含无效字节", e)
                }
                continue
            }

            decodedCandidateCount++
            val records = try {
                parseRecords(text)
            } catch (e: CsvReadException) {
                parseFailure = e
                continue
            }
            parsedCandidateCount++

            val headerIndex = records.indexOfFirst { headerValidator(it.fields) }
            if (headerIndex >= 0) {
                return Document(records, candidate.charset, headerIndex)
            }
        }

        if (decodedCandidateCount == 0) {
            throw CsvReadException("文件编码错误：文件不是有效的 UTF-8 或 GBK 编码")
        }
        if (parsedCandidateCount == 0 && parseFailure != null) {
            throw parseFailure
        }
        throw CsvReadException("文件格式错误：未找到有效表头（仅支持 UTF-8/GBK）")
    }

    private fun decodeStrictly(bytes: ByteArray, candidate: Candidate): String {
        val decoder = candidate.charset.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
        val buffer = ByteBuffer.wrap(bytes, candidate.offset, bytes.size - candidate.offset)
        return decoder.decode(buffer).toString()
    }

    private fun parseRecords(text: String): List<Record> {
        val records = mutableListOf<Record>()
        val fields = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var afterClosingQuote = false
        var recordStarted = false
        var recordNumber = 1
        var index = 0

        fun finishField() {
            fields.add(field.toString())
            field.setLength(0)
            afterClosingQuote = false
        }

        fun finishRecord() {
            finishField()
            records.add(Record(recordNumber, fields.toList()))
            fields.clear()
            recordStarted = false
            recordNumber++
        }

        fun formatError(message: String): CsvReadException =
            CsvReadException("CSV 格式错误：第 $recordNumber 条记录 $message")

        while (index < text.length) {
            val char = text[index]
            if (inQuotes) {
                when (char) {
                    '"' -> {
                        if (index + 1 < text.length && text[index + 1] == '"') {
                            field.append('"')
                            index++
                        } else {
                            inQuotes = false
                            afterClosingQuote = true
                        }
                    }
                    else -> field.append(char)
                }
                index++
                continue
            }

            when {
                afterClosingQuote -> when (char) {
                    ',' -> {
                        finishField()
                        recordStarted = true
                    }
                    '\r', '\n' -> {
                        finishRecord()
                        if (char == '\r' && index + 1 < text.length && text[index + 1] == '\n') {
                            index++
                        }
                    }
                    else -> throw formatError("闭合引号后存在非法字符")
                }
                char == '"' -> {
                    if (field.isNotEmpty()) {
                        throw formatError("未加引号的字段中包含双引号")
                    }
                    inQuotes = true
                    recordStarted = true
                }
                char == ',' -> {
                    finishField()
                    recordStarted = true
                }
                char == '\r' || char == '\n' -> {
                    finishRecord()
                    if (char == '\r' && index + 1 < text.length && text[index + 1] == '\n') {
                        index++
                    }
                }
                else -> {
                    field.append(char)
                    recordStarted = true
                }
            }
            index++
        }

        if (inQuotes) {
            throw formatError("引号未闭合")
        }
        if (recordStarted || field.isNotEmpty() || fields.isNotEmpty()) {
            finishRecord()
        }

        return records
    }

    private fun ByteArray.startsWith(prefix: ByteArray): Boolean =
        size >= prefix.size && prefix.indices.all { this[it] == prefix[it] }
}
