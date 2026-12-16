package com.example.network

import android.content.Context
import com.example.data.local.ApiKeyProfileEntity
import com.example.data.model.KeyHealthStatus
import com.example.data.model.ProviderType
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

sealed interface AiCallResult {
    data class Success(
        val text: String,
        val latencyMs: Long,
        val providerLabel: String,
        val modelUsed: String
    ) : AiCallResult

    data class Failure(
        val status: KeyHealthStatus,
        val message: String,
        val isRateLimit: Boolean = false
    ) : AiCallResult
}

sealed interface ImageGenResult {
    data class Success(
        val filePath: String,
        val latencyMs: Long,
        val modelUsed: String
    ) : ImageGenResult

    data class Failure(
        val status: KeyHealthStatus,
        val message: String
    ) : ImageGenResult
}

data class KeyTestResult(
    val status: KeyHealthStatus,
    val detail: String,
    val latencyMs: Long
)

class MultiProviderAiClient {
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(55, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    suspend fun testConnection(
        profile: ApiKeyProfileEntity,
        plainApiKey: String
    ): KeyTestResult = withContext(Dispatchers.IO) {
        val start = System.currentTimeMillis()
        val result = executeTextCall(
            providerType = profile.providerType,
            baseUrl = profile.baseUrl,
            model = profile.selectedModel,
            apiKey = plainApiKey,
            systemPrompt = "You are a connectivity check endpoint. Reply with exactly OK.",
            userPrompt = "Reply with OK.",
            maxTokens = 16,
            providerLabel = profile.label
        )
        val elapsed = (System.currentTimeMillis() - start).coerceAtLeast(1L)
        when (result) {
            is AiCallResult.Success -> KeyTestResult(
                status = KeyHealthStatus.CONNECTED,
                detail = "Verified (${result.latencyMs} ms) • ${profile.selectedModel}",
                latencyMs = result.latencyMs
            )
            is AiCallResult.Failure -> KeyTestResult(
                status = result.status,
                detail = result.message,
                latencyMs = elapsed
            )
        }
    }

    suspend fun generateText(
        profile: ApiKeyProfileEntity,
        plainApiKey: String,
        systemPrompt: String,
        userPrompt: String,
        maxTokens: Int = 1800
    ): AiCallResult = withContext(Dispatchers.IO) {
        executeTextCall(
            providerType = profile.providerType,
            baseUrl = profile.baseUrl,
            model = profile.selectedModel,
            apiKey = plainApiKey,
            systemPrompt = systemPrompt,
            userPrompt = userPrompt,
            maxTokens = maxTokens,
            providerLabel = profile.label
        )
    }

    suspend fun generateImage(
        context: Context,
        profile: ApiKeyProfileEntity,
        plainApiKey: String,
        prompt: String,
        aspectRatio: String
    ): ImageGenResult = withContext(Dispatchers.IO) {
        val start = System.currentTimeMillis()
        val provider = profile.providerType
        if (provider != ProviderType.HUGGINGFACE && provider != ProviderType.CUSTOM) {
            return@withContext ImageGenResult.Failure(
                status = KeyHealthStatus.CONNECTED,
                message = "${provider.displayName} text keys do not serve raster images here. Switch to a free Hugging Face token (FLUX.1-schnell) in Key Space or generate a detailed image prompt below."
            )
        }

        val (width, height) = when (aspectRatio) {
            "16:9" -> 1024 to 576
            "9:16" -> 576 to 1024
            "4:3" -> 896 to 672
            else -> 768 to 768
        }

        val imageModel = if (provider == ProviderType.HUGGINGFACE) {
            ProviderType.HUGGINGFACE.defaultImageModel ?: "black-forest-labs/FLUX.1-schnell"
        } else {
            "dall-e-3"
        }

        try {
            val request = if (provider == ProviderType.HUGGINGFACE) {
                val payload = JSONObject().apply {
                    put("inputs", prompt)
                    put(
                        "parameters",
                        JSONObject().apply {
                            put("width", width)
                            put("height", height)
                        }
                    )
                }
                Request.Builder()
                    .url("https://router.huggingface.co/hf-inference/models/$imageModel")
                    .header("Authorization", "Bearer $plainApiKey")
                    .header("Accept", "image/png")
                    .post(payload.toString().toRequestBody(jsonMediaType))
                    .build()
            } else {
                val payload = JSONObject().apply {
                    put("model", imageModel)
                    put("prompt", prompt)
                    put("n", 1)
                    put("size", "${width}x${height}")
                    put("response_format", "b64_json")
                }
                Request.Builder()
                    .url("${profile.baseUrl.trimEnd('/')}/images/generations")
                    .header("Authorization", "Bearer $plainApiKey")
                    .post(payload.toString().toRequestBody(jsonMediaType))
                    .build()
            }

            client.newCall(request).execute().use { response ->
                val elapsed = (System.currentTimeMillis() - start).coerceAtLeast(1L)
                if (!response.isSuccessful) {
                    val errText = response.body?.string().orEmpty()
                    val (status, msg) = mapHttpError(response.code, errText, provider)
                    return@withContext ImageGenResult.Failure(status, msg)
                }
                val bytes = response.body?.bytes()
                    ?: return@withContext ImageGenResult.Failure(
                        KeyHealthStatus.NETWORK_ERROR,
                        "Provider returned an empty image response."
                    )

                val imageBytes = if (provider == ProviderType.HUGGINGFACE) {
                    bytes
                } else {
                    val json = JSONObject(String(bytes))
                    val b64 = json.getJSONArray("data").getJSONObject(0).getString("b64_json")
                    android.util.Base64.decode(b64, android.util.Base64.DEFAULT)
                }

                val dir = File(context.filesDir, "images").apply { mkdirs() }
                val outFile = File(dir, "studio_img_${System.currentTimeMillis()}.png")
                outFile.writeBytes(imageBytes)
                ImageGenResult.Success(
                    filePath = outFile.absolutePath,
                    latencyMs = elapsed,
                    modelUsed = imageModel
                )
            }
        } catch (e: IOException) {
            ImageGenResult.Failure(
                KeyHealthStatus.NETWORK_ERROR,
                "Network error during image generation: ${e.localizedMessage ?: "Check connection"}"
            )
        } catch (e: Exception) {
            ImageGenResult.Failure(
                KeyHealthStatus.NETWORK_ERROR,
                "Image generation failed: ${e.localizedMessage ?: "Unexpected response"}"
            )
        }
    }

    private fun executeTextCall(
        providerType: ProviderType,
        baseUrl: String,
        model: String,
        apiKey: String,
        systemPrompt: String,
        userPrompt: String,
        maxTokens: Int,
        providerLabel: String
    ): AiCallResult {
        if (apiKey.isBlank()) {
            return AiCallResult.Failure(
                status = KeyHealthStatus.INVALID_KEY,
                message = "API key is empty."
            )
        }
        val cleanBase = baseUrl.trim().trimEnd('/')
        val start = System.currentTimeMillis()

        return try {
            val request = when (providerType) {
                ProviderType.GEMINI -> buildGeminiRequest(cleanBase, model, apiKey, systemPrompt, userPrompt, maxTokens)
                ProviderType.COHERE -> buildCohereRequest(cleanBase, model, apiKey, systemPrompt, userPrompt, maxTokens)
                else -> buildOpenAiCompatibleRequest(
                    providerType,
                    cleanBase,
                    model,
                    apiKey,
                    systemPrompt,
                    userPrompt,
                    maxTokens
                )
            }

            client.newCall(request).execute().use { response ->
                val elapsed = (System.currentTimeMillis() - start).coerceAtLeast(1L)
                val bodyString = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val (status, message) = mapHttpError(response.code, bodyString, providerType)
                    return AiCallResult.Failure(
                        status = status,
                        message = message,
                        isRateLimit = response.code == 429
                    )
                }

                val text = when (providerType) {
                    ProviderType.GEMINI -> parseGeminiResponse(bodyString)
                    ProviderType.COHERE -> parseCohereResponse(bodyString)
                    else -> parseOpenAiResponse(bodyString)
                }

                if (text.isNullOrBlank()) {
                    AiCallResult.Failure(
                        status = KeyHealthStatus.CONNECTED,
                        message = "Provider responded with empty content. Try adjusting the prompt or model."
                    )
                } else {
                    AiCallResult.Success(
                        text = text.trim(),
                        latencyMs = elapsed,
                        providerLabel = providerLabel,
                        modelUsed = model
                    )
                }
            }
        } catch (e: IOException) {
            AiCallResult.Failure(
                status = KeyHealthStatus.NETWORK_ERROR,
                message = "Connection error reaching ${providerType.displayName}: ${e.localizedMessage ?: "Timeout"}"
            )
        } catch (e: Exception) {
            AiCallResult.Failure(
                status = KeyHealthStatus.NETWORK_ERROR,
                message = "Unexpected response from ${providerType.displayName}: ${e.localizedMessage ?: "Parse error"}"
            )
        }
    }

    private fun buildGeminiRequest(
        baseUrl: String,
        model: String,
        apiKey: String,
        systemPrompt: String,
        userPrompt: String,
        maxTokens: Int
    ): Request {
        val url = "$baseUrl/models/$model:generateContent"
        val body = JSONObject().apply {
            if (systemPrompt.isNotBlank()) {
                put(
                    "system_instruction",
                    JSONObject().put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", systemPrompt))
                    )
                )
            }
            put(
                "contents",
                JSONArray().put(
                    JSONObject().apply {
                        put("role", "user")
                        put("parts", JSONArray().put(JSONObject().put("text", userPrompt)))
                    }
                )
            )
            put(
                "generationConfig",
                JSONObject().apply {
                    put("maxOutputTokens", maxTokens)
                    put("temperature", 0.7)
                }
            )
        }
        return Request.Builder()
            .url(url)
            .header("x-goog-api-key", apiKey)
            .header("Content-Type", "application/json")
            .post(body.toString().toRequestBody(jsonMediaType))
            .build()
    }

    private fun buildCohereRequest(
        baseUrl: String,
        model: String,
        apiKey: String,
        systemPrompt: String,
        userPrompt: String,
        maxTokens: Int
    ): Request {
        val messages = JSONArray().apply {
            if (systemPrompt.isNotBlank()) {
                put(JSONObject().put("role", "system").put("content", systemPrompt))
            }
            put(JSONObject().put("role", "user").put("content", userPrompt))
        }
        val body = JSONObject().apply {
            put("model", model)
            put("messages", messages)
            put("max_tokens", maxTokens)
        }
        return Request.Builder()
            .url("$baseUrl/chat")
            .header("Authorization", "Bearer $apiKey")
            .header("Content-Type", "application/json")
            .post(body.toString().toRequestBody(jsonMediaType))
            .build()
    }

    private fun buildOpenAiCompatibleRequest(
        providerType: ProviderType,
        baseUrl: String,
        model: String,
        apiKey: String,
        systemPrompt: String,
        userPrompt: String,
        maxTokens: Int
    ): Request {
        val messages = JSONArray().apply {
            if (systemPrompt.isNotBlank()) {
                put(JSONObject().put("role", "system").put("content", systemPrompt))
            }
            put(JSONObject().put("role", "user").put("content", userPrompt))
        }
        val body = JSONObject().apply {
            put("model", model)
            put("messages", messages)
            put("max_tokens", maxTokens)
            put("temperature", 0.7)
        }
        val builder = Request.Builder()
            .url("$baseUrl/chat/completions")
            .header("Authorization", "Bearer $apiKey")
            .header("Content-Type", "application/json")
        if (providerType == ProviderType.OPENROUTER) {
            builder.header("HTTP-Referer", "https://creatorstudio.app")
            builder.header("X-Title", "CreatorStudio AI")
        }
        return builder.post(body.toString().toRequestBody(jsonMediaType)).build()
    }

    private fun parseGeminiResponse(raw: String): String? {
        val root = JSONObject(raw)
        val candidates = root.optJSONArray("candidates") ?: return null
        if (candidates.length() == 0) return null
        val parts = candidates.getJSONObject(0)
            .optJSONObject("content")
            ?.optJSONArray("parts") ?: return null
        val sb = StringBuilder()
        for (i in 0 until parts.length()) {
            val partText = parts.getJSONObject(i).optString("text", "")
            if (partText.isNotBlank()) {
                if (sb.isNotEmpty()) sb.append("\n")
                sb.append(partText)
            }
        }
        return sb.toString()
    }

    private fun parseCohereResponse(raw: String): String? {
        val root = JSONObject(raw)
        val contentArr = root.optJSONObject("message")?.optJSONArray("content") ?: return null
        if (contentArr.length() == 0) return null
        return contentArr.getJSONObject(0).optString("text", "")
    }

    private fun parseOpenAiResponse(raw: String): String? {
        val root = JSONObject(raw)
        val choices = root.optJSONArray("choices") ?: return null
        if (choices.length() == 0) return null
        return choices.getJSONObject(0)
            .optJSONObject("message")
            ?.optString("content", "")
    }

    private fun mapHttpError(
        code: Int,
        body: String,
        providerType: ProviderType
    ): Pair<KeyHealthStatus, String> {
        val extracted = extractErrorMessage(body)
        return when (code) {
            401, 403 -> KeyHealthStatus.INVALID_KEY to
                "Invalid or unauthorized API key for ${providerType.displayName} (HTTP $code). $extracted".trim()
            429 -> KeyHealthStatus.RATE_LIMITED to
                "Rate limit reached on ${providerType.displayName} free tier (HTTP 429). Switch to another free key or wait briefly. $extracted".trim()
            402 -> KeyHealthStatus.INSUFFICIENT_CREDITS to
                "Insufficient credits or quota exhausted on ${providerType.displayName} (HTTP 402). $extracted".trim()
            404 -> KeyHealthStatus.NETWORK_ERROR to
                "Model or endpoint not found (HTTP 404). Verify model ID & base URL. $extracted".trim()
            else -> KeyHealthStatus.NETWORK_ERROR to
                "${providerType.displayName} returned HTTP $code. $extracted".trim()
        }
    }

    private fun extractErrorMessage(body: String): String {
        if (body.isBlank()) return ""
        return try {
            val json = JSONObject(body)
            val errObj = json.optJSONObject("error")
            when {
                errObj != null -> errObj.optString("message", "").take(160)
                json.has("message") -> json.optString("message", "").take(160)
                else -> body.take(160)
            }
        } catch (_: Exception) {
            body.take(160)
        }
    }
}
