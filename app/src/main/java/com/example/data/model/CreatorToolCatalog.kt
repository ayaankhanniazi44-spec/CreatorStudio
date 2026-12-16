package com.example.data.model

enum class ToolCategory(val label: String) {
    ALL("All Tools"),
    VIDEO("Video & Shorts"),
    SOCIAL("Social & Growth"),
    WRITING("Writing & Ads"),
    SEO_LANG("SEO & Language")
}

data class CreatorTool(
    val id: String,
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val category: ToolCategory,
    val defaultPlatform: String,
    val promptPlaceholder: String,
    val extraFieldLabel: String? = null,
    val extraFieldPlaceholder: String? = null,
    val systemTemplate: String
)

object CreatorToolCatalog {
    val platforms = listOf(
        "YouTube",
        "TikTok",
        "Instagram",
        "LinkedIn",
        "Facebook",
        "Blog / Web",
        "X / Twitter",
        "Email / Ad"
    )

    val tones = listOf(
        "Engaging & Punchy",
        "Professional & Authoritative",
        "Storytelling & Emotional",
        "Viral Hook & Fast-Paced",
        "Educational & Clear",
        "Persuasive & High-Converting"
    )

    val tools: List<CreatorTool> = listOf(
        CreatorTool(
            id = "youtube_script",
            title = "AI YouTube Script Generator",
            shortTitle = "YouTube Script",
            subtitle = "Hook, retention beats, B-roll cues & CTA",
            category = ToolCategory.VIDEO,
            defaultPlatform = "YouTube",
            promptPlaceholder = "e.g. 5 free AI tools every solo creator needs in 2026",
            extraFieldLabel = "Target Video Length",
            extraFieldPlaceholder = "e.g. 8 minutes",
            systemTemplate = "Write a complete, retention-optimized YouTube script with: 1) Cold open hook (0-30s), 2) Intro, 3) Structured main chapters with B-roll & on-screen text cues, 4) Engagement prompt, and 5) Strong outro CTA."
        ),
        CreatorTool(
            id = "shorts_script",
            title = "AI Shorts Script Generator",
            shortTitle = "Shorts Script",
            subtitle = "Under-60s vertical hook & rapid pacing",
            category = ToolCategory.VIDEO,
            defaultPlatform = "YouTube",
            promptPlaceholder = "e.g. Why your videos lose viewers in the first 3 seconds",
            extraFieldLabel = "Duration",
            extraFieldPlaceholder = "e.g. 45 seconds",
            systemTemplate = "Write a high-retention under-60-second vertical Shorts script with a pattern-interrupt hook in line 1, rapid beat-by-beat spoken lines, visual cues, and a loopable ending."
        ),
        CreatorTool(
            id = "tiktok_script",
            title = "AI TikTok Script Generator",
            shortTitle = "TikTok Script",
            subtitle = "Trend-ready spoken lines, text overlays & sound cue",
            category = ToolCategory.VIDEO,
            defaultPlatform = "TikTok",
            promptPlaceholder = "e.g. Day in the life editing a viral video using free AI",
            extraFieldLabel = "Style / Trend",
            extraFieldPlaceholder = "e.g. Storytelling POV",
            systemTemplate = "Create a TikTok video script with scroll-stopping first-frame hook, on-screen text overlays, spoken dialogue, pacing beats, suggested audio vibe, and caption + hashtags."
        ),
        CreatorTool(
            id = "instagram_caption",
            title = "Instagram Caption Generator",
            shortTitle = "IG Caption",
            subtitle = "Scroll-stopping openers, story body & save CTA",
            category = ToolCategory.SOCIAL,
            defaultPlatform = "Instagram",
            promptPlaceholder = "e.g. Behind the scenes of launching my creator studio setup",
            extraFieldLabel = "Post Format",
            extraFieldPlaceholder = "e.g. Carousel / Reel",
            systemTemplate = "Write 3 distinct Instagram caption options (Short Punchy, Storytelling, Value Carousel) with strong first-line hooks, clean spacing, save/share CTAs, and niche hashtags."
        ),
        CreatorTool(
            id = "facebook_post",
            title = "Facebook Post Generator",
            shortTitle = "Facebook Post",
            subtitle = "Community-sparking posts built for comments",
            category = ToolCategory.SOCIAL,
            defaultPlatform = "Facebook",
            promptPlaceholder = "e.g. Asking creators which free AI model gives them the best scripts",
            systemTemplate = "Write an engaging Facebook post tailored for discussion, shares, and comments, including a relatable opener, value points, and a conversation-starting question."
        ),
        CreatorTool(
            id = "linkedin_content",
            title = "LinkedIn Content Generator",
            shortTitle = "LinkedIn Post",
            subtitle = "Thought-leadership hooks & crisp takeaways",
            category = ToolCategory.SOCIAL,
            defaultPlatform = "LinkedIn",
            promptPlaceholder = "e.g. How switching between free AI models cut our content workflow time by 60%",
            systemTemplate = "Write a high-performing LinkedIn post with a bold 2-line hook, scannable whitespace, concrete lessons or framework, and a thoughtful closing question."
        ),
        CreatorTool(
            id = "hashtag_generator",
            title = "AI Hashtag Generator",
            shortTitle = "Hashtags",
            subtitle = "Balanced high, medium & niche-intent tags",
            category = ToolCategory.SOCIAL,
            defaultPlatform = "Instagram",
            promptPlaceholder = "e.g. Tech creator desk setup and productivity workflow",
            systemTemplate = "Generate 25 strategically grouped hashtags: Broad Reach (5), Mid-Competition (10), and Hyper-Niche Intent (10), plus brief guidance on which 5 to prioritize."
        ),
        CreatorTool(
            id = "blog_writer",
            title = "AI Blog Writer",
            shortTitle = "Blog Writer",
            subtitle = "SEO-structured long-form article with headings",
            category = ToolCategory.WRITING,
            defaultPlatform = "Blog / Web",
            promptPlaceholder = "e.g. Complete guide to managing free AI API keys safely",
            extraFieldLabel = "Target Keywords",
            extraFieldPlaceholder = "e.g. free AI APIs, Gemini, Groq",
            systemTemplate = "Write a well-structured blog post with an SEO title, meta description, compelling intro, H2/H3 subheadings, actionable bullet takeaways, and conclusion."
        ),
        CreatorTool(
            id = "story_generator",
            title = "AI Story Generator",
            shortTitle = "Story Writer",
            subtitle = "Vivid narrative arcs, characters & dialogue",
            category = ToolCategory.WRITING,
            defaultPlatform = "Blog / Web",
            promptPlaceholder = "e.g. A late-night filmmaker discovers an AI key that unlocks lost footage",
            extraFieldLabel = "Genre",
            extraFieldPlaceholder = "e.g. Sci-fi thriller",
            systemTemplate = "Write an original, atmospheric short story with strong sensory detail, clear character motivation, pacing tension, and a memorable ending."
        ),
        CreatorTool(
            id = "ad_writer",
            title = "AI Advertisement Writer",
            shortTitle = "Ad Writer",
            subtitle = "PAS & AIDA ad copy variants with hooks",
            category = ToolCategory.WRITING,
            defaultPlatform = "Email / Ad",
            promptPlaceholder = "e.g. CreatorStudio AI mobile app for solo video creators",
            extraFieldLabel = "Offer / CTA",
            extraFieldPlaceholder = "e.g. Try free today",
            systemTemplate = "Generate 3 high-converting ad copy variations using AIDA and PAS frameworks, each with Headline, Primary Text, Visual Direction, and Call-To-Action."
        ),
        CreatorTool(
            id = "product_description",
            title = "AI Product Description Generator",
            shortTitle = "Product Copy",
            subtitle = "Benefit-led e-commerce copy & feature bullets",
            category = ToolCategory.WRITING,
            defaultPlatform = "Blog / Web",
            promptPlaceholder = "e.g. Wireless RGB creator key light with soft diffuser",
            extraFieldLabel = "Key Specs",
            extraFieldPlaceholder = "e.g. 5600K, USB-C, magnetic mount",
            systemTemplate = "Write a conversion-focused product description with an emotional headline, benefit-driven overview, scannable feature bullets, and ideal-buyer section."
        ),
        CreatorTool(
            id = "content_ideas",
            title = "AI Content Ideas Generator",
            shortTitle = "Content Ideas",
            subtitle = "10 fresh angles, hooks & format recommendations",
            category = ToolCategory.WRITING,
            defaultPlatform = "YouTube",
            promptPlaceholder = "e.g. Indie app development and AI automation",
            systemTemplate = "Brainstorm 10 original content ideas ranked by viral/utility potential. For each idea provide: Working Title, Opening Hook, Best Format, and Why It Works."
        ),
        CreatorTool(
            id = "content_calendar",
            title = "AI Content Calendar",
            shortTitle = "Calendar",
            subtitle = "7-day or 30-day multi-platform posting plan",
            category = ToolCategory.WRITING,
            defaultPlatform = "Instagram",
            promptPlaceholder = "e.g. Launching a weekly tech creator newsletter",
            extraFieldLabel = "Timeframe",
            extraFieldPlaceholder = "e.g. 7-day launch week",
            systemTemplate = "Build a structured day-by-day content calendar table/list specifying Day, Platform, Content Pillar, Post Topic, Hook, and CTA."
        ),
        CreatorTool(
            id = "seo_assistant",
            title = "AI SEO Assistant",
            shortTitle = "SEO Assistant",
            subtitle = "Keywords, search intent, titles & meta tags",
            category = ToolCategory.SEO_LANG,
            defaultPlatform = "Blog / Web",
            promptPlaceholder = "e.g. Best free LLM APIs for mobile creators",
            systemTemplate = "Provide a complete SEO optimization brief: Primary & secondary keywords, search intent analysis, 5 clickable title tags (<60 chars), meta description (<155 chars), H2 outline, and FAQ schema questions."
        ),
        CreatorTool(
            id = "content_rewriter",
            title = "AI Content Rewriter",
            shortTitle = "Rewriter",
            subtitle = "Refresh clarity, punchiness & originality",
            category = ToolCategory.SEO_LANG,
            defaultPlatform = "Blog / Web",
            promptPlaceholder = "Paste your draft paragraph or script to rewrite and elevate...",
            systemTemplate = "Rewrite the provided content to maximize clarity, flow, and engagement while preserving the core meaning. Provide the polished rewrite plus 3 key improvements made."
        ),
        CreatorTool(
            id = "grammar_corrector",
            title = "AI Grammar Corrector",
            shortTitle = "Grammar Fix",
            subtitle = "Clean grammar, punctuation & natural phrasing",
            category = ToolCategory.SEO_LANG,
            defaultPlatform = "Blog / Web",
            promptPlaceholder = "Paste text to proofread and polish...",
            systemTemplate = "Correct all grammar, spelling, punctuation, and awkward phrasing errors in the provided text. Return: 1) Corrected Text, and 2) Concise summary of fixes."
        ),
        CreatorTool(
            id = "text_translator",
            title = "AI Text Translator",
            shortTitle = "Translator",
            subtitle = "Natural localization across 7 creator languages",
            category = ToolCategory.SEO_LANG,
            defaultPlatform = "YouTube",
            promptPlaceholder = "Paste text to translate naturally into your selected output language...",
            systemTemplate = "Translate the provided text naturally and idiomatically into the requested target language while keeping creator tone, cultural nuance, and formatting intact."
        ),
        CreatorTool(
            id = "thumbnail_prompt",
            title = "AI Thumbnail Prompt Generator",
            shortTitle = "Thumbnail AI",
            subtitle = "CTR composition, facial emotion & text badges",
            category = ToolCategory.VIDEO,
            defaultPlatform = "YouTube",
            promptPlaceholder = "e.g. Switching 5 free AI API keys in one app — speed test!",
            systemTemplate = "Generate 3 high-CTR YouTube thumbnail concepts. For each concept provide: Visual Scene & Foreground Subject, Color Contrast, Short 2-4 Word Thumbnail Text, and a ready-to-paste AI Image Generation Prompt."
        ),
        CreatorTool(
            id = "video_planner",
            title = "AI Video Planner",
            shortTitle = "Video Planner",
            subtitle = "Pre-production outline, gear, shots & timeline",
            category = ToolCategory.VIDEO,
            defaultPlatform = "YouTube",
            promptPlaceholder = "e.g. Complete walkthrough of CreatorStudio AI",
            systemTemplate = "Create a complete pre-production video plan covering: Goal & Audience, Shot List, Lighting/Audio Checklist, Pacing Timeline, B-roll Needs, and Post-Production Notes."
        ),
        CreatorTool(
            id = "voiceover_script",
            title = "AI Voice-over Script Generator",
            shortTitle = "Voice-over",
            subtitle = "Breath-paced narration with [pause] & emphasis",
            category = ToolCategory.VIDEO,
            defaultPlatform = "YouTube",
            promptPlaceholder = "e.g. Inspiring 60-second brand film about creating without limits",
            extraFieldLabel = "Voice Pace / Mood",
            extraFieldPlaceholder = "e.g. Warm, cinematic, measured",
            systemTemplate = "Write a clean voice-over narration script formatted for recording with [PAUSE], [EMPHASIS], and pacing notes, plus estimated read time."
        )
    )

    fun byId(id: String): CreatorTool = tools.firstOrNull { it.id == id } ?: tools.first()
}
