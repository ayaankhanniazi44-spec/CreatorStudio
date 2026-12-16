package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.ApiKeyProfileEntity
import com.example.data.model.CreatorToolCatalog
import com.example.data.model.SupportedLanguage
import com.example.export.ExportFormat
import com.example.ui.GenerationUiState
import com.example.ui.ImageStudioUiState
import com.example.ui.components.ActiveKeySwitcherBar
import com.example.ui.components.StudioGradientButton
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusEmerald
import java.io.File

@Composable
fun VisualAndVideoScreen(
    activeKey: ApiKeyProfileEntity?,
    totalKeys: Int,
    defaultLanguage: String,
    imageState: ImageStudioUiState,
    videoGenerationState: GenerationUiState,
    initialMode: Int = 0,
    onOpenQuickSwitcher: () -> Unit,
    onGenerateImageOrPrompt: (
        prompt: String,
        style: String,
        aspectRatio: String,
        preferRasterImage: Boolean
    ) -> Unit,
    onGenerateVideoBlueprint: (
        idea: String,
        platform: String,
        duration: String,
        language: String,
        tone: String
    ) -> Unit,
    onExportImage: (filePath: String, title: String) -> Unit,
    onExportText: (title: String, body: String, meta: String, format: ExportFormat) -> Unit,
    onCopyFeedback: () -> Unit,
    modifier: Modifier = Modifier
) {
    var modeIndex by remember(initialMode) { mutableIntStateOf(initialMode) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Media & Production Studio",
                style = MaterialTheme.typography.headlineMedium
            )

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = modeIndex == 0,
                    onClick = { modeIndex = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    icon = { Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp)) }
                ) {
                    Text("Image Studio")
                }
                SegmentedButton(
                    selected = modeIndex == 1,
                    onClick = { modeIndex = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    icon = { Icon(Icons.Rounded.Movie, contentDescription = null, modifier = Modifier.size(18.dp)) }
                ) {
                    Text("Video Studio")
                }
            }

            ActiveKeySwitcherBar(
                activeKey = activeKey,
                totalKeyCount = totalKeys,
                onOpenSwitcher = onOpenQuickSwitcher
            )

            if (modeIndex == 0) {
                ImageStudioSection(
                    activeKey = activeKey,
                    imageState = imageState,
                    onGenerate = onGenerateImageOrPrompt,
                    onExportImage = onExportImage,
                    onCopyFeedback = onCopyFeedback
                )
            } else {
                VideoStudioSection(
                    defaultLanguage = defaultLanguage,
                    videoState = videoGenerationState,
                    onGenerate = onGenerateVideoBlueprint,
                    onExportText = onExportText,
                    onCopyFeedback = onCopyFeedback
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ImageStudioSection(
    activeKey: ApiKeyProfileEntity?,
    imageState: ImageStudioUiState,
    onGenerate: (String, String, String, Boolean) -> Unit,
    onExportImage: (String, String) -> Unit,
    onCopyFeedback: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val styles = listOf("Cinematic", "3D Render", "Minimalist", "Editorial Photo", "Cyberpunk", "Watercolor", "Product Studio")
    val ratios = listOf("1:1", "16:9", "9:16", "4:3")

    var prompt by remember { mutableStateOf("") }
    var selectedStyle by remember { mutableStateOf(styles.first()) }
    var selectedRatio by remember { mutableStateOf(ratios.first()) }
    var renderRaster by remember(activeKey?.providerId) {
        mutableStateOf(activeKey?.providerType?.supportsImageGen == true)
    }

    OutlinedTextField(
        value = prompt,
        onValueChange = { prompt = it },
        label = { Text("Image Prompt / Subject") },
        placeholder = { Text("e.g. Futuristic creator desk illuminated by violet and cyan rim lights") },
        minLines = 3,
        maxLines = 6,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("image_prompt_input")
    )

    Text(text = "Style", style = MaterialTheme.typography.labelLarge)
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        styles.forEach { style ->
            FilterChip(
                selected = selectedStyle == style,
                onClick = { selectedStyle = style },
                label = { Text(style) }
            )
        }
    }

    Text(text = "Aspect Ratio", style = MaterialTheme.typography.labelLarge)
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ratios.forEach { ratio ->
            FilterChip(
                selected = selectedRatio == ratio,
                onClick = { selectedRatio = ratio },
                label = { Text(ratio) }
            )
        }
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                Text(
                    text = "Generate Raster Image (FLUX.1)",
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = if (activeKey?.providerType?.supportsImageGen == true) {
                        "Active key (${activeKey.providerType.displayName}) supports live image rendering"
                    } else {
                        "Switch to a free Hugging Face token in Key Space for raster PNG output, or keep off for Prompt Architect"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = renderRaster,
                onCheckedChange = { renderRaster = it }
            )
        }
    }

    StudioGradientButton(
        text = if (renderRaster) "Generate Image" else "Craft Studio Image Prompt",
        icon = Icons.Rounded.AutoAwesome,
        enabled = imageState !is ImageStudioUiState.Loading,
        onClick = { onGenerate(prompt, selectedStyle, selectedRatio, renderRaster) },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("image_studio_generate_button")
    )

    when (imageState) {
        is ImageStudioUiState.Idle -> Unit
        is ImageStudioUiState.Loading -> {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                    Text(text = imageState.message, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        is ImageStudioUiState.Error -> {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = imageState.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
        is ImageStudioUiState.PromptReady -> {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = imageState.infoNotice,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = imageState.refinedPrompt,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(imageState.refinedPrompt))
                            onCopyFeedback()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copy Refined Image Prompt")
                    }
                }
            }
        }
        is ImageStudioUiState.ImageReady -> {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = imageState.modelUsed,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                            color = StatusEmerald
                        )
                        Text(
                            text = "${imageState.latencyMs}ms",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    AsyncImage(
                        model = File(imageState.filePath),
                        contentDescription = "Generated studio image",
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                    )
                    OutlinedButton(
                        onClick = { onExportImage(imageState.filePath, "CreatorStudio Image") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save / Share PNG Image")
                    }
                }
            }
        }
    }
}

@Composable
private fun VideoStudioSection(
    defaultLanguage: String,
    videoState: GenerationUiState,
    onGenerate: (String, String, String, String, String) -> Unit,
    onExportText: (String, String, String, ExportFormat) -> Unit,
    onCopyFeedback: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var idea by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("60 seconds") }
    var selectedPlatform by remember { mutableStateOf("YouTube") }
    var selectedLanguage by remember(defaultLanguage) { mutableStateOf(defaultLanguage) }
    var selectedTone by remember { mutableStateOf(CreatorToolCatalog.tones.first()) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "Produces complete video ideas, scene plans, scripts, voice-over text, SRT subtitles, editing notes, and AI video prompts (does not fake MP4 rendering).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }

    OutlinedTextField(
        value = idea,
        onValueChange = { idea = it },
        label = { Text("Video Concept / Subject") },
        placeholder = { Text("e.g. How to switch 5 free AI API keys inside CreatorStudio") },
        minLines = 3,
        maxLines = 6,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("video_idea_input")
    )

    OutlinedTextField(
        value = duration,
        onValueChange = { duration = it },
        label = { Text("Target Runtime") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    )

    Text(text = "Platform", style = MaterialTheme.typography.labelLarge)
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf("YouTube", "YouTube Shorts", "TikTok", "Instagram Reels", "LinkedIn").forEach { plat ->
            FilterChip(
                selected = selectedPlatform == plat,
                onClick = { selectedPlatform = plat },
                label = { Text(plat) }
            )
        }
    }

    Text(text = "Language", style = MaterialTheme.typography.labelLarge)
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SupportedLanguage.entries.forEach { lang ->
            FilterChip(
                selected = selectedLanguage == lang.displayName,
                onClick = { selectedLanguage = lang.displayName },
                label = { Text(lang.displayName) }
            )
        }
    }

    Text(text = "Tone", style = MaterialTheme.typography.labelLarge)
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CreatorToolCatalog.tones.forEach { tone ->
            FilterChip(
                selected = selectedTone == tone,
                onClick = { selectedTone = tone },
                label = { Text(tone) }
            )
        }
    }

    StudioGradientButton(
        text = if (videoState is GenerationUiState.Loading) "Building Video Blueprint..." else "Generate Video Production Blueprint",
        icon = Icons.Rounded.Movie,
        enabled = videoState !is GenerationUiState.Loading,
        onClick = { onGenerate(idea, selectedPlatform, duration, selectedLanguage, selectedTone) },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("video_studio_generate_button")
    )

    when (videoState) {
        is GenerationUiState.Idle -> Unit
        is GenerationUiState.Loading -> {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                Text("Generating via ${videoState.providerName}...")
            }
        }
        is GenerationUiState.Error -> {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.14f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = videoState.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
        is GenerationUiState.Success -> {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "${videoState.providerLabel} • ${videoState.modelUsed} • ${videoState.latencyMs}ms",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                        color = StatusEmerald
                    )
                    Text(
                        text = videoState.outputText,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(videoState.outputText))
                            onCopyFeedback()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Copy Full Blueprint")
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ExportFormat.entries.forEach { format ->
                            OutlinedButton(
                                onClick = {
                                    onExportText(
                                        videoState.title,
                                        videoState.outputText,
                                        "${videoState.providerLabel} (${videoState.modelUsed})",
                                        format
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(format.label)
                            }
                        }
                    }
                }
            }
        }
    }
}
