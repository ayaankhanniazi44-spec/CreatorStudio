package com.example.data.model

enum class ProviderType(
    val displayName: String,
    val badge: String,
    val freeTierSummary: String,
    val defaultBaseUrl: String,
    val defaultModel: String,
    val curatedModels: List<String>,
    val keyPortalUrl: String,
    val docsUrl: String,
    val keyPrefixHint: String,
    val supportsImageGen: Boolean = false,
    val defaultImageModel: String? = null
) {
    GEMINI(
        displayName = "Google Gemini",
        badge = "FREE TIER",
        freeTierSummary = "Google AI Studio free tier: generous RPM & daily quota, no credit card needed.",
        defaultBaseUrl = "https://generativelanguage.googleapis.com/v1beta",
        defaultModel = "gemini-2.5-flash",
        curatedModels = listOf(
            "gemini-2.5-flash",
            "gemini-2.5-flash-lite",
            "gemini-2.5-pro"
        ),
        keyPortalUrl = "https://aistudio.google.com/apikey",
        docsUrl = "https://ai.google.dev/gemini-api/docs",
        keyPrefixHint = "AIza..."
    ),
    GROQ(
        displayName = "Groq Cloud",
        badge = "ULTRA FAST FREE",
        freeTierSummary = "Free LPU inference tier with high-speed Llama 3.3, Gemma 2, and Mixtral limits.",
        defaultBaseUrl = "https://api.groq.com/openai/v1",
        defaultModel = "llama-3.3-70b-versatile",
        curatedModels = listOf(
            "llama-3.3-70b-versatile",
            "llama-3.1-8b-instant",
            "gemma2-9b-it",
            "mixtral-8x7b-32768"
        ),
        keyPortalUrl = "https://console.groq.com/keys",
        docsUrl = "https://console.groq.com/docs/overview",
        keyPrefixHint = "gsk_..."
    ),
    OPENROUTER(
        displayName = "OpenRouter (:free)",
        badge = "MANY FREE MODELS",
        freeTierSummary = "Zero-cost :free community models including DeepSeek, Llama 3.3, Gemma 3, and Qwen 2.5.",
        defaultBaseUrl = "https://openrouter.ai/api/v1",
        defaultModel = "meta-llama/llama-3.3-70b-instruct:free",
        curatedModels = listOf(
            "meta-llama/llama-3.3-70b-instruct:free",
            "deepseek/deepseek-chat-v3-0324:free",
            "google/gemma-3-27b-it:free",
            "qwen/qwen-2.5-72b-instruct:free",
            "mistralai/mistral-small-3.1-24b-instruct:free"
        ),
        keyPortalUrl = "https://openrouter.ai/keys",
        docsUrl = "https://openrouter.ai/docs/quickstart",
        keyPrefixHint = "sk-or-v1-..."
    ),
    MISTRAL(
        displayName = "Mistral AI",
        badge = "FREE EXPERIMENT",
        freeTierSummary = "Mistral Experiment plan gives free rate-limited API access to Mistral & Codestral.",
        defaultBaseUrl = "https://api.mistral.ai/v1",
        defaultModel = "mistral-small-latest",
        curatedModels = listOf(
            "mistral-small-latest",
            "open-mistral-nemo",
            "codestral-latest"
        ),
        keyPortalUrl = "https://console.mistral.ai/api-keys",
        docsUrl = "https://docs.mistral.ai/",
        keyPrefixHint = "Mistral key..."
    ),
    HUGGINGFACE(
        displayName = "Hugging Face",
        badge = "TEXT + IMAGE FREE",
        freeTierSummary = "Free monthly serverless inference credits for open LLMs and FLUX / SDXL image generation.",
        defaultBaseUrl = "https://router.huggingface.co/v1",
        defaultModel = "Qwen/Qwen2.5-72B-Instruct",
        curatedModels = listOf(
            "Qwen/Qwen2.5-72B-Instruct",
            "meta-llama/Llama-3.1-8B-Instruct",
            "mistralai/Mistral-7B-Instruct-v0.3"
        ),
        keyPortalUrl = "https://huggingface.co/settings/tokens",
        docsUrl = "https://huggingface.co/docs/api-inference/index",
        keyPrefixHint = "hf_...",
        supportsImageGen = true,
        defaultImageModel = "black-forest-labs/FLUX.1-schnell"
    ),
    CEREBRAS(
        displayName = "Cerebras",
        badge = "1M TOKENS/DAY FREE",
        freeTierSummary = "Free developer tier with 1M tokens/day at extreme wafer-scale inference speed.",
        defaultBaseUrl = "https://api.cerebras.ai/v1",
        defaultModel = "llama-3.3-70b",
        curatedModels = listOf(
            "llama-3.3-70b",
            "llama3.1-8b"
        ),
        keyPortalUrl = "https://cloud.cerebras.ai/",
        docsUrl = "https://inference-docs.cerebras.ai/",
        keyPrefixHint = "csk-..."
    ),
    COHERE(
        displayName = "Cohere",
        badge = "FREE TRIAL KEY",
        freeTierSummary = "Free rate-limited Trial API key for Command A and Command R models.",
        defaultBaseUrl = "https://api.cohere.com/v2",
        defaultModel = "command-a-03-2025",
        curatedModels = listOf(
            "command-a-03-2025",
            "command-r-plus-08-2024",
            "command-r-08-2024"
        ),
        keyPortalUrl = "https://dashboard.cohere.com/api-keys",
        docsUrl = "https://docs.cohere.com/",
        keyPrefixHint = "Trial key..."
    ),
    GITHUB_MODELS(
        displayName = "GitHub Models",
        badge = "FREE PAT TIER",
        freeTierSummary = "Free rate-limited prototyping using a GitHub Personal Access Token (models scope).",
        defaultBaseUrl = "https://models.inference.ai.azure.com",
        defaultModel = "gpt-4o-mini",
        curatedModels = listOf(
            "gpt-4o-mini",
            "Llama-3.3-70B-Instruct",
            "Phi-4"
        ),
        keyPortalUrl = "https://github.com/settings/tokens",
        docsUrl = "https://docs.github.com/en/github-models",
        keyPrefixHint = "github_pat_..."
    ),
    CUSTOM(
        displayName = "Custom OpenAI-Compatible",
        badge = "CUSTOM ENDPOINT",
        freeTierSummary = "Connect any OpenAI-compatible API (Together, Fireworks, Ollama tunnel, OpenAI, or Claude proxy).",
        defaultBaseUrl = "https://api.openai.com/v1",
        defaultModel = "gpt-4o-mini",
        curatedModels = listOf(
            "gpt-4o-mini",
            "gpt-4o",
            "claude-3-5-sonnet-latest"
        ),
        keyPortalUrl = "https://platform.openai.com/api-keys",
        docsUrl = "https://platform.openai.com/docs/api-reference",
        keyPrefixHint = "sk-..."
    );

    companion object {
        fun fromId(id: String): ProviderType =
            entries.firstOrNull { it.name == id } ?: CUSTOM
    }
}

enum class KeyHealthStatus(val label: String) {
    UNTESTED("Untested"),
    CONNECTED("Connected"),
    INVALID_KEY("Invalid Key"),
    RATE_LIMITED("Rate Limited"),
    INSUFFICIENT_CREDITS("No Credits"),
    NETWORK_ERROR("Network Error");

    companion object {
        fun fromName(name: String): KeyHealthStatus =
            entries.firstOrNull { it.name == name } ?: UNTESTED
    }
}

enum class SupportedLanguage(val displayName: String) {
    ENGLISH("English"),
    URDU("Urdu"),
    ROMAN_URDU("Roman Urdu"),
    ARABIC("Arabic"),
    SPANISH("Spanish"),
    FRENCH("French"),
    HINDI("Hindi")
}

enum class SubscriptionTier(
    val displayName: String,
    val dailyLimit: Int,
    val maxProjects: Int,
    val monthlyPriceLabel: String,
    val highlights: List<String>
) {
    FREE(
        displayName = "Free",
        dailyLimit = 25,
        maxProjects = 20,
        monthlyPriceLabel = "$0 / mo",
        highlights = listOf(
            "Unlimited free API key slots",
            "All 20 content studio tools",
            "25 daily local tracked generations",
            "TXT & Markdown exports"
        )
    ),
    PRO(
        displayName = "Pro",
        dailyLimit = 250,
        maxProjects = 250,
        monthlyPriceLabel = "$12 / mo (Configurable)",
        highlights = listOf(
            "250 daily tracked generations",
            "Auto-failover key rotation",
            "PDF & DOC exports + Image Studio",
            "Video Studio full shot blueprints"
        )
    ),
    BUSINESS(
        displayName = "Business",
        dailyLimit = 2000,
        maxProjects = 2000,
        monthlyPriceLabel = "$39 / mo (Configurable)",
        highlights = listOf(
            "2,000 daily tracked generations",
            "Multi-brand team workspace presets",
            "Priority failover & vault backups",
            "All export formats unlocked"
        )
    );

    companion object {
        fun fromName(name: String): SubscriptionTier =
            entries.firstOrNull { it.name == name } ?: FREE
    }
}
