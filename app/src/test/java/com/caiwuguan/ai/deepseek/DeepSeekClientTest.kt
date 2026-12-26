package com.caiwuguan.ai.deepseek

import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Call
import okhttp3.EventListener
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class DeepSeekClientTest {

    private lateinit var server: MockWebServer
    private lateinit var apiKeyManager: ApiKeyManager

    @Before
    fun setup() {
        server = MockWebServer()
        server.start()
        apiKeyManager = mockk { every { getApiKey() } returns "test-key" }
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `chat sends model token limit and json mode`() = runBlocking {
        server.enqueue(
            MockResponse().setBody(
                """{"id":"1","choices":[{"index":0,"message":{"role":"assistant","content":"ok"},"finish_reason":"stop"}]}"""
            )
        )
        val client = client()

        val result = client.chat(
            messages = listOf(ChatMessage("user", "hi")),
            maxTokens = 2048,
            jsonMode = true
        )

        assertEquals("ok", result.getOrThrow())
        val request = server.takeRequest()
        val body = Json.parseToJsonElement(request.body.readUtf8()).jsonObject
        assertEquals("deepseek-chat", body["model"]?.jsonPrimitive?.content)
        assertEquals("2048", body["max_tokens"]?.jsonPrimitive?.content)
        assertEquals(
            "json_object",
            body["response_format"]?.jsonObject?.get("type")?.jsonPrimitive?.content
        )
    }

    @Test
    fun `chatStream parses data lines with and without space`() = runBlocking {
        server.enqueue(
            MockResponse()
                .setHeader("Content-Type", "text/event-stream")
                .setBody(
                    """
                    data: {"id":"1","choices":[{"index":0,"delta":{"content":"你"}}]}

                    data:{"id":"1","choices":[{"index":0,"delta":{"content":"好"}}]}

                    data: [DONE]

                    """.trimIndent()
                )
        )

        val tokens = client().chatStream(listOf(ChatMessage("user", "hi"))).toList()

        assertEquals(listOf("你", "好"), tokens)
    }

    @Test
    fun `cancelling collector cancels OkHttp call`() = runBlocking {
        val canceled = CountDownLatch(1)
        val httpClient = OkHttpClient.Builder()
            .eventListener(object : EventListener() {
                override fun canceled(call: Call) {
                    canceled.countDown()
                }
            })
            .build()
        server.enqueue(
            MockResponse()
                .setHeader("Content-Type", "text/event-stream")
                .setBody("data: {\"id\":\"1\",\"choices\":[{\"index\":0,\"delta\":{\"content\":\"你\"}}]}\n\n")
                .setSocketPolicy(SocketPolicy.KEEP_OPEN)
        )
        val client = client(httpClient)
        val firstToken = CompletableDeferred<Unit>()
        val job = launch(Dispatchers.IO) {
            client.chatStream(listOf(ChatMessage("user", "hi"))).collect {
                firstToken.complete(Unit)
            }
        }

        assertNotNull(server.takeRequest(2, TimeUnit.SECONDS))
        withTimeout(2_000) { firstToken.await() }
        job.cancelAndJoin()

        assertTrue("OkHttp Call was not canceled", canceled.await(1, TimeUnit.SECONDS))
    }

    @Test
    fun `chatStream does not drop tokens when collector is slow`() = runBlocking {
        val expected = (1..100).map { "token-$it" }
        val body = expected.joinToString("") { token ->
            "data: {\"id\":\"1\",\"choices\":[{\"index\":0,\"delta\":{\"content\":\"$token\"}}]}\n\n"
        } + "data: [DONE]\n\n"
        server.enqueue(
            MockResponse()
                .setHeader("Content-Type", "text/event-stream")
                .setBody(body)
        )

        val received = mutableListOf<String>()
        client().chatStream(listOf(ChatMessage("user", "hi"))).collect { token ->
            received += token
            delay(2)
        }

        assertEquals(expected, received)
    }

    @Test
    fun `http errors are sanitized`() = runBlocking {
        server.enqueue(
            MockResponse()
                .setResponseCode(401)
                .setBody("secret-provider-response")
        )

        val error = client().chat(listOf(ChatMessage("user", "hi"))).exceptionOrNull()

        assertTrue(error is DeepSeekException)
        error as DeepSeekException
        assertEquals(401, error.httpCode)
        assertFalse(error.userMessage.contains("secret-provider-response"))
    }

    private fun client(httpClient: OkHttpClient = OkHttpClient()): DeepSeekClient =
        DeepSeekClient(apiKeyManager, httpClient, server.url("/v1").toString())
}
