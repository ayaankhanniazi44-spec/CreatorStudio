package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CreatorRepository
import com.example.data.local.ApiKeyProfileEntity
import com.example.data.local.CreatorDatabase
import com.example.data.local.GeneratedContentEntity
import com.example.data.model.CreatorTool
import com.example.data.model.CreatorToolCatalog
import com.example.data.model.KeyHealthStatus
import com.example.data.model.ProviderType
import com.example.data.model.SubscriptionTier
import com.example.data.preferences.AppPreferences
import com.example.data.preferences.UserPreferencesState
import com.example.export.ExportFormat
import com.example.export.ExportManager
import com.example.network.AiCallResult
import com.example.network.ImageGenResult
import com.example.network.MultiProviderAiClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface GenerationUiState {
    data object Idle : GenerationUiState
    data class Loading(val providerName: String, val model: String) : GenerationUiState
    data class Success(
        val title: String,
        val outputText: String,
        val savedId: Long,
        val providerLabel: String,
        val modelUsed: String,
        val latencyMs: Long,
        val failoverNotice: String? = null
    ) : GenerationUiState

    data class Error(
        val message: String,
        val suggestKeySwitch: Boolean = false
    ) : GenerationUiState
}

sealed interface ImageStudioUiState {
    data object Idle : ImageStudioUiState
    data class Loading(val message: String) : ImageStudioUiState
    data class PromptReady(
        val refinedPrompt: String,
        val providerLabel: String,
        val infoNotice: String
    ) : ImageStudioUiState

    data class ImageReady(
        val filePath: String,
        val promptUsed: String,
        val modelUsed: String,
        val latencyMs: Long
    ) : ImageStudioUiState

    data class Error(val message: String) : ImageStudioUiState
}

class CreatorViewModel(application: Application) : AndroidViewModel(application) {
    private val db = CreatorDatabase.getInstance(application)
    private val repository = CreatorRepository(db.apiKeyDao(), db.generatedContentDao())
    private val prefs = AppPreferences(application)
    private val aiClient = MultiProviderAiClient()

    val keys: StateFlow<List<ApiKeyProfileEntity>> = repository.allKeys
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeKey: StateFlow<ApiKeyProfileEntity?> = repository.activeKey
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val library: StateFlow<List<GeneratedContentEntity>> = repository.allContent
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val preferences: StateFlow<UserPreferencesState> = prefs.state
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferencesState())

    private val _testingKeyIds = MutableStateFlow<Set<Long>>(emptySet())
    val testingKeyIds: StateFlow<Set<Long>> = _testingKeyIds.asStateFlow()

    private val _generationState = MutableStateFlow<GenerationUiState>(GenerationUiState.Idle)
    val generationState: StateFlow<GenerationUiState> = _generationState.asStateFlow()

    private val _imageState = MutableStateFlow<ImageStudioUiState>(ImageStudioUiState.Idle)
    val imageState: StateFlow<ImageStudioUiState> = _imageState.asStateFlow()

    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

    fun clearBannerMessage() {
        _bannerMessage.value = null
    }

    fun resetGenerationState() {
        _generationState.value = GenerationUiState.Idle
    }

    fun resetImageState() {
        _imageState.value = ImageStudioUiState.Idle
    }

    fun addApiKey(
        label: String,
        providerType: ProviderType,
        rawApiKey: String,
        baseUrl: String,
        selectedModel: String,
        makeActive: Boolean,
        testAfterSave: Boolean = true
    ) {
        if (rawApiKey.isBlank()) {
            _bannerMessage.value = "Please enter an API key before saving."
            return
        }
        viewModelScope.launch {
            try {
                val id = repository.saveNewKey(
                    label = label,
                    providerType = providerType,
                    rawApiKey = rawApiKey,
                    baseUrl = baseUrl,
                    selectedModel = selectedModel,
                    makeActive = makeActive
                )
                _bannerMessage.value = "Saved ${providerType.displayName} key to encrypted Key Vault."
                if (testAfterSave && !preferences.value.offlineMode) {
                    val saved = repository.getAllKeysOnce().firstOrNull { it.id == id }
                    if (saved != null) testApiKey(saved)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _bannerMessage.value = "Could not encrypt/save key: ${e.localizedMessage ?: "Error"}"
            }
        }
    }

    fun updateApiKey(
        existing: ApiKeyProfileEntity,
        label: String,
        rawApiKeyOrNull: String?,
        baseUrl: String,
        selectedModel: String,
        makeActive: Boolean
    ) {
        viewModelScope.launch {
            try {
                repository.updateExistingKey(
                    existing = existing,
                    label = label,
                    rawApiKeyOrNull = rawApiKeyOrNull,
                    baseUrl = baseUrl,
                    selectedModel = selectedModel,
                    makeActive = makeActive
                )
                _bannerMessage.value = "Updated ${existing.label}."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _bannerMessage.value = "Failed to update key: ${e.localizedMessage ?: "Error"}"
            }
        }
    }

    fun switchActiveKey(profile: ApiKeyProfileEntity) {
        viewModelScope.launch {
            repository.switchActiveKey(profile.id)
            _bannerMessage.value = "Switched active key to ${profile.label} (${profile.selectedModel})"
        }
    }

    fun deleteApiKey(profile: ApiKeyProfileEntity) {
        viewModelScope.launch {
            repository.deleteKey(profile.id)
            _bannerMessage.value = "Removed ${profile.label} from Key Space."
        }
    }

    fun testApiKey(profile: ApiKeyProfileEntity) {
        if (preferences.value.offlineMode) {
            _bannerMessage.value = "Disable Offline Mode in Settings to test live API keys."
            return
        }
        viewModelScope.launch {
            _testingKeyIds.update { it + profile.id }
            try {
                val decrypted = repository.decryptKey(profile)
                val result = aiClient.testConnection(profile, decrypted)
                repository.updateKeyHealth(
                    id = profile.id,
                    status = result.status,
                    detail = result.detail,
                    latencyMs = result.latencyMs
                )
                _bannerMessage.value = "${profile.label}: ${result.status.label}"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                repository.updateKeyHealth(
                    id = profile.id,
                    status = KeyHealthStatus.NETWORK_ERROR,
                    detail = e.localizedMessage ?: "Decryption or connection failed",
                    latencyMs = 0L
                )
            } finally {
                _testingKeyIds.update { it - profile.id }
            }
        }
    }

    fun testAllKeys() {
        if (preferences.value.offlineMode) {
            _bannerMessage.value = "Disable Offline Mode in Settings to test live API keys."
            return
        }
        val list = keys.value
        if (list.isEmpty()) {
            _bannerMessage.value = "Add at least one free API key first."
            return
        }
        list.forEach { testApiKey(it) }
    }

    fun runCreatorTool(
        tool: CreatorTool,
        topic: String,
        extraDetail: String,
        platform: String,
        tone: String,
        language: String,
        saveAsProject: Boolean = false
    ) {
        if (topic.isBlank()) {
            _generationState.value = GenerationUiState.Error("Enter a topic or draft text first.")
            return
        }
        val prefState = preferences.value
        if (prefState.offlineMode) {
            _generationState.value = GenerationUiState.Error(
                message = "Offline Mode is active. Turn off Offline Mode in Settings to run live AI tools, or browse your saved Library.",
                suggestKeySwitch = false
            )
            return
        }
        if (prefState.dailyGenerationsUsed >= prefState.subscriptionTier.dailyLimit) {
            _generationState.value = GenerationUiState.Error(
                message = "Daily tracked limit reached (${prefState.subscriptionTier.dailyLimit}) for ${prefState.subscriptionTier.displayName} tier. Upgrade tier in Settings.",
                suggestKeySwitch = false
            )
            return
        }

        viewModelScope.launch {
            val allStoredKeys = repository.getAllKeysOnce()
            val primary = allStoredKeys.firstOrNull { it.isActive } ?: allStoredKeys.firstOrNull()
            if (primary == null) {
                _generationState.value = GenerationUiState.Error(
                    message = "No API key configured yet. Open Key Space to add a free key (Gemini, Groq, OpenRouter, Mistral, Hugging Face, Cerebras, Cohere, or GitHub Models).",
                    suggestKeySwitch = true
                )
                return@launch
            }

            val systemPrompt = """
                You are CreatorStudio AI, an elite content creation assistant.
                Task: ${tool.title}
                Instructions: ${tool.systemTemplate}
                Output Language: $language
                Target Platform: $platform
                Tone: $tone
                Deliver clean, well-formatted, directly usable creator content without meta-chatter.
            """.trimIndent()

            val userPrompt = buildString {
                append("Topic / Input:\n").append(topic.trim())
                if (extraDetail.isNotBlank() && tool.extraFieldLabel != null) {
                    append("\n\n").append(tool.extraFieldLabel).append(": ").append(extraDetail.trim())
                }
            }

            executeTextWithOptionalFailover(
                primary = primary,
                allKeys = allStoredKeys,
                autoFailover = prefState.autoFailoverOnRateLimit,
                systemPrompt = systemPrompt,
                userPrompt = userPrompt,
                title = "${tool.shortTitle}: ${topic.trim().take(42)}",
                toolId = tool.id,
                toolName = tool.title,
                category = tool.category.label,
                promptSummary = topic.trim().take(120),
                language = language,
                platform = platform,
                saveAsProject = saveAsProject
            )
        }
    }

    fun runVideoStudioBlueprint(
        idea: String,
        platform: String,
        duration: String,
        language: String,
        tone: String
    ) {
        if (idea.isBlank()) {
            _generationState.value = GenerationUiState.Error("Enter a video concept first.")
            return
        }
        val tool = CreatorToolCatalog.byId("video_planner")
        val prefState = preferences.value
        if (prefState.offlineMode) {
            _generationState.value = GenerationUiState.Error(
                "Offline Mode is active. Disable Offline Mode in Settings to generate a live Video Studio blueprint."
            )
            return
        }
        viewModelScope.launch {
            val allStoredKeys = repository.getAllKeysOnce()
            val primary = allStoredKeys.firstOrNull { it.isActive } ?: allStoredKeys.firstOrNull()
            if (primary == null) {
                _generationState.value = GenerationUiState.Error(
                    message = "No active free API key found. Add or switch a key in Key Space.",
                    suggestKeySwitch = true
                )
                return@launch
            }

            val systemPrompt = """
                You are the CreatorStudio AI Video Production Architect.
                Generate a complete, honest video production blueprint (scripts, shot list, subtitles, and AI video prompts — never claim an MP4 file was rendered).
                Include clearly labeled sections:
                1. Video Concept & Hook
                2. Scene-by-Scene Shot Plan (with timestamps & camera framing)
                3. Full Spoken Script & Voice-Over Cues
                4. SRT Subtitle Draft (00:00:00,000 format)
                5. Editing & Sound Design Instructions
                6. Ready-to-Use AI Video Prompts (for external video generators)
                Language: $language | Platform: $platform | Tone: $tone
            """.trimIndent()

            executeTextWithOptionalFailover(
                primary = primary,
                allKeys = allStoredKeys,
                autoFailover = prefState.autoFailoverOnRateLimit,
                systemPrompt = systemPrompt,
                userPrompt = "Video Topic: ${idea.trim()}\nTarget Duration: ${duration.ifBlank { "60 seconds" }}",
                title = "Video Blueprint: ${idea.trim().take(38)}",
                toolId = "video_studio",
                toolName = "AI Video Studio Blueprint",
                category = tool.category.label,
                promptSummary = idea.trim().take(120),
                language = language,
                platform = platform,
                saveAsProject = true
            )
        }
    }

    private suspend fun executeTextWithOptionalFailover(
        primary: ApiKeyProfileEntity,
        allKeys: List<ApiKeyProfileEntity>,
        autoFailover: Boolean,
        systemPrompt: String,
        userPrompt: String,
        title: String,
        toolId: String,
        toolName: String,
        category: String,
        promptSummary: String,
        language: String,
        platform: String,
        saveAsProject: Boolean
    ) {
        _generationState.value = GenerationUiState.Loading(
            providerName = primary.label,
            model = primary.selectedModel
        )

        var chosenProfile = primary
        var failoverNotice: String? = null
        var result = runSingleKey(primary, systemPrompt, userPrompt)

        if (result is AiCallResult.Failure && result.isRateLimit && autoFailover) {
            val candidates = allKeys.filter {
                it.id != primary.id &&
                    it.healthStatus != KeyHealthStatus.INVALID_KEY &&
                    it.healthStatus != KeyHealthStatus.INSUFFICIENT_CREDITS
            }
            for (candidate in candidates) {
                _generationState.value = GenerationUiState.Loading(
                    providerName = "${candidate.label} (Failover)",
                    model = candidate.selectedModel
                )
                val retry = runSingleKey(candidate, systemPrompt, userPrompt)
                if (retry is AiCallResult.Success) {
                    result = retry
                    chosenProfile = candidate
                    repository.switchActiveKey(candidate.id)
                    failoverNotice =
                        "${primary.label} hit free-tier rate limit (429). Switched automatically to ${candidate.label}."
                    break
                }
            }
        }

        when (val finalRes = result) {
            is AiCallResult.Success -> {
                prefs.incrementDailyUsage()
                val savedId = repository.saveGeneratedContent(
                    GeneratedContentEntity(
                        title = title,
                        toolId = toolId,
                        toolName = toolName,
                        category = category,
                        promptSummary = promptSummary,
                        outputText = finalRes.text,
                        language = language,
                        platform = platform,
                        providerLabel = chosenProfile.label,
                        modelUsed = finalRes.modelUsed,
                        isSavedProject = saveAsProject
                    )
                )
                _generationState.value = GenerationUiState.Success(
                    title = title,
                    outputText = finalRes.text,
                    savedId = savedId,
                    providerLabel = chosenProfile.label,
                    modelUsed = finalRes.modelUsed,
                    latencyMs = finalRes.latencyMs,
                    failoverNotice = failoverNotice
                )
            }
            is AiCallResult.Failure -> {
                _generationState.value = GenerationUiState.Error(
                    message = finalRes.message,
                    suggestKeySwitch = allKeys.size > 1 || finalRes.status == KeyHealthStatus.INVALID_KEY || finalRes.isRateLimit
                )
            }
        }
    }

    private suspend fun runSingleKey(
        profile: ApiKeyProfileEntity,
        systemPrompt: String,
        userPrompt: String
    ): AiCallResult {
        val plain = try {
            repository.decryptKey(profile)
        } catch (e: Exception) {
            return AiCallResult.Failure(
                status = KeyHealthStatus.INVALID_KEY,
                message = "Could not decrypt stored key ${profile.label}. Please re-save it."
            )
        }
        val res = aiClient.generateText(profile, plain, systemPrompt, userPrompt)
        when (res) {
            is AiCallResult.Success -> {
                repository.updateKeyHealth(
                    id = profile.id,
                    status = KeyHealthStatus.CONNECTED,
                    detail = "Last call ${res.latencyMs} ms • ${res.modelUsed}",
                    latencyMs = res.latencyMs
                )
                repository.incrementRequestCount(profile.id)
            }
            is AiCallResult.Failure -> {
                repository.updateKeyHealth(
                    id = profile.id,
                    status = res.status,
                    detail = res.message,
                    latencyMs = 0L
                )
            }
        }
        return res
    }

    fun generateImageOrPrompt(
        prompt: String,
        style: String,
        aspectRatio: String,
        preferRasterImage: Boolean
    ) {
        if (prompt.isBlank()) {
            _imageState.value = ImageStudioUiState.Error("Describe the visual you want to create.")
            return
        }
        if (preferences.value.offlineMode) {
            _imageState.value = ImageStudioUiState.Error("Offline Mode is enabled. Disable it in Settings for live Image Studio calls.")
            return
        }

        viewModelScope.launch {
            val allKeys = repository.getAllKeysOnce()
            val active = allKeys.firstOrNull { it.isActive } ?: allKeys.firstOrNull()
            if (active == null) {
                _imageState.value = ImageStudioUiState.Error("No API key found. Add a free key in Key Space first.")
                return@launch
            }

            val styledPrompt = "$prompt, style: $style, aspect ratio $aspectRatio, high detail, crisp lighting"

            if (preferRasterImage && active.providerType.supportsImageGen) {
                _imageState.value = ImageStudioUiState.Loading("Rendering image via ${active.label}...")
                val plain = repository.decryptKey(active)
                when (val imgRes = aiClient.generateImage(getApplication(), active, plain, styledPrompt, aspectRatio)) {
                    is ImageGenResult.Success -> {
                        prefs.incrementDailyUsage()
                        repository.incrementRequestCount(active.id)
                        repository.saveGeneratedContent(
                            GeneratedContentEntity(
                                title = "Image: ${prompt.take(36)}",
                                toolId = "image_studio",
                                toolName = "AI Image Studio",
                                category = "Visual Studio",
                                promptSummary = styledPrompt.take(120),
                                outputText = styledPrompt,
                                language = "English",
                                platform = aspectRatio,
                                providerLabel = active.label,
                                modelUsed = imgRes.modelUsed,
                                imagePath = imgRes.filePath,
                                isSavedProject = true
                            )
                        )
                        _imageState.value = ImageStudioUiState.ImageReady(
                            filePath = imgRes.filePath,
                            promptUsed = styledPrompt,
                            modelUsed = imgRes.modelUsed,
                            latencyMs = imgRes.latencyMs
                        )
                    }
                    is ImageGenResult.Failure -> {
                        _imageState.value = ImageStudioUiState.Error(imgRes.message)
                    }
                }
            } else {
                _imageState.value = ImageStudioUiState.Loading("Crafting studio image prompt via ${active.label}...")
                val systemPrompt = "You are an expert AI visual prompt engineer. Expand the user's idea into a detailed, production-ready text-to-image prompt specifying subject, composition, lens, lighting, palette, style ($style), and aspect ratio ($aspectRatio), plus a concise negative prompt."
                val res = runSingleKey(active, systemPrompt, prompt)
                when (res) {
                    is AiCallResult.Success -> {
                        prefs.incrementDailyUsage()
                        repository.saveGeneratedContent(
                            GeneratedContentEntity(
                                title = "Image Prompt: ${prompt.take(32)}",
                                toolId = "image_prompt",
                                toolName = "AI Image Prompt",
                                category = "Visual Studio",
                                promptSummary = prompt.take(120),
                                outputText = res.text,
                                language = "English",
                                platform = aspectRatio,
                                providerLabel = active.label,
                                modelUsed = res.modelUsed,
                                isSavedProject = true
                            )
                        )
                        val info = if (preferRasterImage) {
                            "${active.providerType.displayName} is text-only here, so a studio prompt was crafted. Switch to a free Hugging Face token in Key Space to render raster images directly."
                        } else {
                            "Crafted with ${active.label} (${res.modelUsed})."
                        }
                        _imageState.value = ImageStudioUiState.PromptReady(
                            refinedPrompt = res.text,
                            providerLabel = active.label,
                            infoNotice = info
                        )
                    }
                    is AiCallResult.Failure -> {
                        _imageState.value = ImageStudioUiState.Error(res.message)
                    }
                }
            }
        }
    }

    fun toggleFavorite(item: GeneratedContentEntity) {
        viewModelScope.launch { repository.toggleFavorite(item.id, !item.isFavorite) }
    }

    fun toggleSavedProject(item: GeneratedContentEntity) {
        viewModelScope.launch { repository.toggleSavedProject(item.id, !item.isSavedProject) }
    }

    fun markSavedProjectById(id: Long) {
        viewModelScope.launch { repository.toggleSavedProject(id, true) }
        _bannerMessage.value = "Saved to Projects."
    }

    fun deleteContent(item: GeneratedContentEntity) {
        viewModelScope.launch { repository.deleteContent(item.id) }
    }

    fun exportContent(
        context: Context,
        title: String,
        body: String,
        meta: String,
        format: ExportFormat
    ) {
        ExportManager.shareTextExport(context, title, body, meta, format)
            .onSuccess { _bannerMessage.value = it }
            .onFailure { _bannerMessage.value = "Export failed: ${it.localizedMessage}" }
    }

    fun exportImage(context: Context, imagePath: String, title: String) {
        ExportManager.shareImageFile(context, imagePath, title)
            .onSuccess { _bannerMessage.value = it }
            .onFailure { _bannerMessage.value = "Image export failed: ${it.localizedMessage}" }
    }

    fun exportSafeBackup(context: Context) {
        viewModelScope.launch {
            val allKeys = repository.getAllKeysOnce()
            val allItems = repository.getAllContentOnce()
            ExportManager.exportSafeBackupJson(context, allKeys, allItems)
                .onSuccess { _bannerMessage.value = it }
                .onFailure { _bannerMessage.value = "Backup failed: ${it.localizedMessage}" }
        }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { prefs.setDarkTheme(enabled) }
    }

    fun setDefaultLanguage(language: String) {
        viewModelScope.launch { prefs.setDefaultLanguage(language) }
    }

    fun setOfflineMode(enabled: Boolean) {
        viewModelScope.launch { prefs.setOfflineMode(enabled) }
    }

    fun setAutoFailover(enabled: Boolean) {
        viewModelScope.launch { prefs.setAutoFailover(enabled) }
    }

    fun setCreatorName(name: String) {
        viewModelScope.launch { prefs.setCreatorName(name) }
    }

    fun setSubscriptionTier(tier: SubscriptionTier) {
        viewModelScope.launch { prefs.setSubscriptionTier(tier) }
    }
}
