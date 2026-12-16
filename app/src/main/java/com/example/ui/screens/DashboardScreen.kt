package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ApiKeyProfileEntity
import com.example.data.model.CreatorTool
import com.example.data.model.CreatorToolCatalog
import com.example.data.model.ToolCategory
import com.example.data.preferences.UserPreferencesState
import com.example.ui.components.ActiveKeySwitcherBar
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.VioletPrimary

@Composable
fun DashboardScreen(
    activeKey: ApiKeyProfileEntity?,
    totalKeys: Int,
    preferences: UserPreferencesState,
    libraryCount: Int,
    onOpenQuickSwitcher: () -> Unit,
    onSelectTool: (CreatorTool) -> Unit,
    onOpenVisualStudio: () -> Unit,
    onOpenVideoStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf(ToolCategory.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredTools = remember(selectedCategory, searchQuery) {
        CreatorToolCatalog.tools.filter { tool ->
            val catMatch = selectedCategory == ToolCategory.ALL || tool.category == selectedCategory
            val q = searchQuery.trim().lowercase()
            val textMatch = q.isBlank() ||
                tool.title.lowercase().contains(q) ||
                tool.subtitle.lowercase().contains(q) ||
                tool.defaultPlatform.lowercase().contains(q)
            catMatch && textMatch
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                StudioHeroBanner(
                    creatorName = preferences.creatorName,
                    tierLabel = preferences.subscriptionTier.displayName,
                    dailyUsed = preferences.dailyGenerationsUsed,
                    dailyLimit = preferences.subscriptionTier.dailyLimit,
                    offlineMode = preferences.offlineMode,
                    libraryCount = libraryCount
                )
            }

            item {
                ActiveKeySwitcherBar(
                    activeKey = activeKey,
                    totalKeyCount = totalKeys,
                    onOpenSwitcher = onOpenQuickSwitcher
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StudioQuickLaunchCard(
                        title = "Image Studio",
                        subtitle = "FLUX & AI prompts",
                        icon = Icons.Rounded.Image,
                        accent = VioletPrimary,
                        onClick = onOpenVisualStudio,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_launch_image_studio")
                    )
                    StudioQuickLaunchCard(
                        title = "Video Studio",
                        subtitle = "Scenes, VO & SRT",
                        icon = Icons.Rounded.Movie,
                        accent = CyanSecondary,
                        onClick = onOpenVideoStudio,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_launch_video_studio")
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "20 AI Creator Tools",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "${filteredTools.size} shown",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search YouTube, TikTok, SEO, Translator, Ads...") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = null)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tools_search_input")
                    )

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ToolCategory.entries.forEach { category ->
                            FilterChip(
                                selected = selectedCategory == category,
                                onClick = { selectedCategory = category },
                                label = { Text(category.label) }
                            )
                        }
                    }
                }
            }

            items(filteredTools, key = { it.id }) { tool ->
                CreatorToolCard(
                    tool = tool,
                    onClick = { onSelectTool(tool) }
                )
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun StudioHeroBanner(
    creatorName: String,
    tierLabel: String,
    dailyUsed: Int,
    dailyLimit: Int,
    offlineMode: Boolean,
    libraryCount: Int
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .height(168.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_studio_banner_1797338712752),
                contentDescription = "CreatorStudio AI studio banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xAA0A0B14),
                                Color(0xE60A0B14)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = VioletPrimary.copy(alpha = 0.25f),
                        border = BorderStroke(1.dp, VioletPrimary.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "CreatorStudio AI • $tierLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = (if (offlineMode) StatusAmber else StatusEmerald).copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = if (offlineMode) "OFFLINE MODE" else "LIVE READY",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (offlineMode) StatusAmber else StatusEmerald,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "Welcome back, $creatorName",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Create Smarter. Grow Faster. • $dailyUsed/$dailyLimit daily runs • $libraryCount saved",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFD2DAFA)
                    )
                }
            }
        }
    }
}

@Composable
private fun StudioQuickLaunchCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = accent.copy(alpha = 0.16f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.padding(9.dp).size(22.dp)
                )
            }
            Column {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CreatorToolCard(
    tool: CreatorTool,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("tool_card_${tool.id}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
            ) {
                Icon(
                    imageVector = toolIcon(tool.id),
                    contentDescription = tool.title,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(10.dp).size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tool.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = tool.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "Open ${tool.shortTitle}",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

private fun toolIcon(id: String): ImageVector = when (id) {
    "youtube_script", "shorts_script", "tiktok_script", "video_planner" -> Icons.Rounded.Videocam
    "voiceover_script" -> Icons.Rounded.RecordVoiceOver
    "thumbnail_prompt" -> Icons.Rounded.Image
    "hashtag_generator" -> Icons.Rounded.Tag
    "seo_assistant" -> Icons.Rounded.TrendingUp
    "content_calendar" -> Icons.Rounded.CalendarMonth
    "text_translator" -> Icons.Rounded.Translate
    "grammar_corrector" -> Icons.Rounded.Spellcheck
    "ad_writer", "product_description" -> Icons.Rounded.Campaign
    "content_ideas" -> Icons.Rounded.Lightbulb
    "blog_writer", "story_generator", "content_rewriter" -> Icons.Rounded.EditNote
    "instagram_caption", "facebook_post", "linkedin_content" -> Icons.Rounded.Description
    else -> Icons.Rounded.AutoAwesome
}
