package com.caiwuguan.ai.deepseek

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.IOException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class ChatMessage(
    val role: String,
    val content: String
)

@Serializable
data class ResponseFormat(val type: String)

@Serializable
data class ChatRequest(
    val model: String = "deepseek-chat",
    val messages: List<ChatMessage>,
    val temperature: Double = 0.7,
    val max_tokens: Int = 1024,
    val stream: Boolean = false,
    val response_format: ResponseFormat? = null
)

@Serializable
data class ChatChoice(
    val index: Int,
    val message: ChatMessage,
    val finish_reason: String
)

@Serializable
data class ChatResponse(
    val id: String,
    val choices: List<ChatChoice>
)

// 流式响应模型
@Serializable
data class StreamDelta(
    val role: String? = null,
    val content: String? = null
)

@Serializable
data class StreamChoice(
    val index: Int,
    val delta: StreamDelta,
    val finish_reason: String? = null
)

@Serializable
data class ChatStreamChunk(
    val id: String,
    val choices: List<StreamChoice>
)

class DeepSeekException(
    val userMessage: String,
    val httpCode: Int? = null,
    cause: Throwable? = null
) : Exception(cause)

@Singleton
class DeepSeekClient internal constructor(
    private val apiKeyManager: ApiKeyManager,
    private val client: OkHttpClient,
    private val baseUrl: String
) {

    @Inject
    constructor(apiKeyManager: ApiKeyManager) : this(
        apiKeyManager,
        defaultHttpClient(),
        DEFAULT_BASE_URL
    )

    companion object {
        private const val DEFAULT_BASE_URL = "https://api.deepseek.com/v1"

        private fun defaultHttpClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }

    suspend fun chat(
        messages: List<ChatMessage>,
        maxTokens: Int = 1024,
        jsonMode: Boolean = false
    ): Result<String> = try {
        val key = apiKeyManager.getApiKey()
            ?: return Result.failure(DeepSeekException("API Key 未设置，请在设置中配置"))

        val request = ChatRequest(
            messages = messages,
            max_tokens = maxTokens,
            response_format = if (jsonMode) ResponseFormat("json_object") else null
        )
        val requestBody = json.encodeToString(ChatRequest.serializer(), request)
        val httpRequest = Request.Builder()
            .url(chatEndpoint())
            .addHeader("Authorization", "Bearer $key")
            .addHeader("Content-Type", "application/json")
            .post(requestBody.toRequestBody("application/json".toMediaType()))
            .build()

        execute(httpRequest).use { response ->
            val responseBody = response.body?.string()
            if (!response.isSuccessful) {
                return Result.failure(response.toSafeException())
            }
            if (responseBody == null) {
                return Result.failure(DeepSeekException("AI 服务返回为空"))
            }

            val chatResponse = json.decodeFromString(ChatResponse.serializer(), responseBody)
            val content = chatResponse.choices.firstOrNull()?.message?.content
            if (content != null) {
                Result.success(content)
            } else {
                Result.failure(DeepSeekException("AI 服务返回内容无法解析"))
            }
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: DeepSeekException) {
        Result.failure(e)
    } catch (e: IOException) {
        Result.failure(DeepSeekException("网络连接失败，请稍后重试", cause = e))
    } catch (e: Exception) {
        Result.failure(DeepSeekException("AI 服务返回内容无法解析", cause = e))
    }

    /**
     * 流式对话，逐 token 返回内容。
     * 取消收集时会同时取消 OkHttp Call，立即释放阻塞中的连接。
     */
    fun chatStream(messages: List<ChatMessage>): Flow<String> = callbackFlow {
        val callRef = AtomicReference<Call?>()
        val cancelled = AtomicBoolean(false)

        val job = launch(Dispatchers.IO) {
            try {
                val key = apiKeyManager.getApiKey()
                    ?: throw DeepSeekException("API Key 未设置，请在设置中配置")

                val request = ChatRequest(messages = messages, stream = true)
                val requestBody = json.encodeToString(ChatRequest.serializer(), request)
                val httpRequest = Request.Builder()
                    .url(chatEndpoint())
                    .addHeader("Authorization", "Bearer $key")
                    .addHeader("Content-Type", "application/json")
                    .post(requestBody.toRequestBody("application/json".toMediaType()))
                    .build()

                val call = client.newCall(httpRequest)
                callRef.set(call)
                if (cancelled.get()) {
                    call.cancel()
                    return@launch
                }

                call.execute().use { response ->
                    if (!response.isSuccessful) {
                        throw response.toSafeException()
                    }
                    val source = response.body?.source()
                        ?: throw DeepSeekException("AI 服务返回为空")

                    source.use {
                        while (!it.exhausted()) {
                            val line = it.readUtf8Line() ?: break
                            if (!line.startsWith("data:")) continue

                            val data = line.removePrefix("data:").trim()
                            if (data == "[DONE]") break
                            if (data.isEmpty()) continue

                            try {
                                val chunk = json.decodeFromString(ChatStreamChunk.serializer(), data)
                                chunk.choices.firstOrNull()?.delta?.content?.let { content ->
                                    send(content)
                                }
                            } catch (_: Exception) {
                                // 单行坏数据不终止整个流，等待后续有效片段。
                            }
                        }
                    }
                }
                close()
            } catch (e: CancellationException) {
                throw e
            } catch (e: DeepSeekException) {
                close(e)
            } catch (e: IOException) {
                close(DeepSeekException("网络连接失败，请稍后重试", cause = e))
            } catch (e: Exception) {
                close(DeepSeekException("AI 服务返回内容无法解析", cause = e))
            }
        }

        awaitClose {
            cancelled.set(true)
            callRef.getAndSet(null)?.cancel()
            job.cancel()
        }
    }

    private suspend fun execute(request: Request): Response = suspendCancellableCoroutine { continuation ->
        val call = client.newCall(request)
        continuation.invokeOnCancellation { call.cancel() }
        call.enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                if (!continuation.isCancelled) {
                    continuation.resumeWith(Result.failure(e))
                }
            }

            override fun onResponse(call: Call, response: Response) {
                if (continuation.isCancelled) {
                    response.close()
                } else {
                    continuation.resumeWith(Result.success(response))
                }
            }
        })
    }

    private fun chatEndpoint(): String = "${baseUrl.trimEnd('/')}/chat/completions"

    private fun Response.toSafeException(): DeepSeekException {
        val message = when {
            code == 401 || code == 403 -> "API Key 无效或已过期，请在设置中更新"
            code == 429 -> "AI 请求过于频繁，请稍后重试"
            code in 500..599 -> "AI 服务暂时不可用，请稍后重试"
            else -> "AI 请求失败（HTTP $code），请稍后重试"
        }
        return DeepSeekException(message, httpCode = code)
    }
}
