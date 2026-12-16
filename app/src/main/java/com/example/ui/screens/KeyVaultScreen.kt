package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ApiKeyProfileEntity
import com.example.data.model.KeyHealthStatus
import com.example.data.model.ProviderType
import com.example.ui.components.ActiveKeySwitcherBar
import com.example.ui.components.KeyHealthPill
import com.example.ui.components.ProviderAvatarBadge
import com.example.ui.components.StudioGradientButton
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.VioletPrimary

@Composable
fun KeyVaultScreen(
    keys: List<ApiKeyProfileEntity>,
    activeKey: ApiKeyProfileEntity?,
    testingKeyIds: Set<Long>,
    autoFailoverEnabled: Boolean,
    onSwitchKey: (ApiKeyProfileEntity) -> Unit,
    onTestKey: (ApiKeyProfileEntity) -> Unit,
    onTestAllKeys: () -> Unit,
    onAddKey: (
        label: String,
        provider: ProviderType,
        rawKey: String,
        baseUrl: String,
        model: String,
        makeActive: Boolean
    ) -> Unit,
    onUpdateKey: (
        existing: ApiKeyProfileEntity,
        label: String,
        rawKeyOrNull: String?,
        baseUrl: String,
        model: String,
        makeActive: Boolean
    ) -> Unit,
    onDeleteKey: (ApiKeyProfileEntity) -> Unit,
    onToggleAutoFailover: (Boolean) -> Unit,
    onOpenQuickSwitcher: () -> Unit,
    onOpenStudio: () -> Unit,
    openAddDialogRequested: Boolean,
    onAddDialogConsumed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showAddEditSheet by remember { mutableStateOf(false) }
    var editingProfile by remember { mutableStateOf<ApiKeyProfileEntity?>(null) }
    var preselectedProvider by remember { mutableStateOf(ProviderType.GEMINI) }
    var confirmDeleteTarget by remember { mutableStateOf<ApiKeyProfileEntity?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    if (openAddDialogRequested) {
        editingProfile = null
        preselectedProvider = ProviderType.GEMINI
        showAddEditSheet = true
        onAddDialogConsumed()
    }

    val filteredCatalog = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            ProviderType.entries
        } else {
            val q = searchQuery.trim().lowercase()
            ProviderType.entries.filter {
                it.displayName.lowercase().contains(q) ||
                    it.freeTierSummary.lowercase().contains(q) ||
                    it.curatedModels.any { m -> m.lowercase().contains(q) }
            }
        }
    }

    val healthyCount = remember(keys) {
        keys.count { it.healthStatus == KeyHealthStatus.CONNECTED }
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
                KeySpaceHeroCard(
                    keyCount = keys.size,
                    healthyCount = healthyCount,
                    onAddFreeKey = {
                        editingProfile = null
                        preselectedProvider = ProviderType.GEMINI
                        showAddEditSheet = true
                    },
                    onOpenStudio = onOpenStudio
                )
            }

            item {
                ActiveKeySwitcherBar(
                    activeKey = activeKey,
                    totalKeyCount = keys.size,
                    onOpenSwitcher = onOpenQuickSwitcher
                )
            }

            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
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
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = "Auto-Switch on 429 Rate Limit",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Automatically rotates to your next healthy free key if a provider hits free RPM limits",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = autoFailoverEnabled,
                            onCheckedChange = onToggleAutoFailover,
                            modifier = Modifier.testTag("auto_failover_switch")
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Your Encrypted Key Slots (${keys.size})",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "AES-256-GCM hardware-backed Android Keystore",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (keys.isNotEmpty()) {
                            OutlinedButton(
                                onClick = onTestAllKeys,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("test_all_keys_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Test all keys",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("Test All")
                            }
                        }
                    }
                }
            }

            if (keys.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "Store & Switch All Your Free AI Keys Here",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Tap any provider below to grab a free API key from its official portal, then paste it into your vault to switch models anytime.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            StudioGradientButton(
                                text = "+ Add First Free API Key",
                                icon = Icons.Rounded.Add,
                                onClick = {
                                    editingProfile = null
                                    preselectedProvider = ProviderType.GEMINI
                                    showAddEditSheet = true
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("empty_vault_add_button")
                            )
                        }
                    }
                }
            } else {
                items(keys, key = { it.id }) { profile ->
                    StoredKeyCard(
                        profile = profile,
                        isTesting = profile.id in testingKeyIds,
                        onSwitch = { onSwitchKey(profile) },
                        onTest = { onTestKey(profile) },
                        onEdit = {
                            editingProfile = profile
                            preselectedProvider = profile.providerType
                            showAddEditSheet = true
                        },
                        onDelete = { confirmDeleteTarget = profile }
                    )
                }
            }

            item {
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Supported Free API Providers",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Official key portals, documentation, and free model presets",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search providers or free models (e.g. Llama, DeepSeek, Gemini)...") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("provider_search_input")
                    )
                }
            }

            items(filteredCatalog, key = { it.name }) { provider ->
                val savedCount = keys.count { it.providerType == provider }
                ProviderCatalogCard(
                    provider = provider,
                    savedCount = savedCount,
                    onAddKeyForProvider = {
                        editingProfile = null
                        preselectedProvider = provider
                        showAddEditSheet = true
                    },
                    onOpenUrl = { url ->
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        }
                    }
                )
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    if (showAddEditSheet) {
        AddEditKeyBottomSheet(
            editing = editingProfile,
            initialProvider = preselectedProvider,
            onSave = { label, provider, rawKey, baseUrl, model, makeActive ->
                val currentEditing = editingProfile
                if (currentEditing == null) {
                    onAddKey(label, provider, rawKey, baseUrl, model, makeActive)
                } else {
                    onUpdateKey(
                        currentEditing,
                        label,
                        rawKey.takeIf { it.isNotBlank() },
                        baseUrl,
                        model,
                        makeActive
                    )
                }
                showAddEditSheet = false
            },
            onDismiss = { showAddEditSheet = false }
        )
    }

    confirmDeleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { confirmDeleteTarget = null },
            title = { Text("Delete API Key Slot?") },
            text = {
                Text("Remove \"${target.label}\" (${target.maskedKey}) from your encrypted vault? This cannot be undone.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteKey(target)
                        confirmDeleteTarget = null
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteTarget = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun KeySpaceHeroCard(
    keyCount: Int,
    healthyCount: Int,
    onAddFreeKey: () -> Unit,
    onOpenStudio: () -> Unit
) {
    val gradient = Brush.linearGradient(
        colors = listOf(
            VioletPrimary.copy(alpha = 0.25f),
            CyanSecondary.copy(alpha = 0.16f)
        )
    )
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, VioletPrimary.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .background(gradient)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = VioletPrimary.copy(alpha = 0.25f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Encrypted Key Vault",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(8.dp).size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Free API Key Space",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Hold, test & switch all free LLM & image keys in one place",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatChip(label = "Stored Keys", value = "$keyCount", modifier = Modifier.weight(1f))
                StatChip(label = "Verified", value = "$healthyCount", modifier = Modifier.weight(1f))
                StatChip(label = "Free Providers", value = "${ProviderType.entries.size}", modifier = Modifier.weight(1f))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StudioGradientButton(
                    text = "+ Add Free Key",
                    icon = Icons.Rounded.Add,
                    onClick = onAddFreeKey,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hero_add_key_button")
                )
                OutlinedButton(
                    onClick = onOpenStudio,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag("hero_open_studio_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Open Studio")
                }
            }
        }
    }
}

@Composable
private fun StatChip(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StoredKeyCard(
    profile: ApiKeyProfileEntity,
    isTesting: Boolean,
    onSwitch: () -> Unit,
    onTest: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stored_key_card_${profile.id}"),
        shape = RoundedCornerShape(18.dp),
        color = if (profile.isActive) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.28f)
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        border = BorderStroke(
            width = if (profile.isActive) 1.5.dp else 1.dp,
            color = if (profile.isActive) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProviderAvatarBadge(providerType = profile.providerType, sizeDp = 42)
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = profile.label,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (profile.isActive) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = StatusEmerald.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = "ACTIVE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StatusEmerald,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "${profile.providerType.displayName} • ${profile.maskedKey}",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                KeyHealthPill(status = profile.healthStatus, latencyMs = profile.lastLatencyMs)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Model: ${profile.selectedModel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${profile.requestCount} calls",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (profile.statusDetail.isNotBlank()) {
                Text(
                    text = profile.statusDetail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (profile.isActive) {
                    OutlinedButton(
                        onClick = {},
                        enabled = false,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = StatusEmerald,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text("Active Key")
                    }
                } else {
                    StudioGradientButton(
                        text = "Use Key",
                        icon = Icons.Rounded.SwapHoriz,
                        onClick = onSwitch,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("use_key_button_${profile.id}")
                    )
                }

                OutlinedButton(
                    onClick = onTest,
                    enabled = !isTesting,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("test_key_button_${profile.id}")
                ) {
                    if (isTesting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Test API key",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(if (isTesting) "Testing" else "Test")
                }

                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(48.dp).testTag("edit_key_button_${profile.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit key"
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(48.dp).testTag("delete_key_button_${profile.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete key",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun ProviderCatalogCard(
    provider: ProviderType,
    savedCount: Int,
    onAddKeyForProvider: () -> Unit,
    onOpenUrl: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("provider_catalog_${provider.name}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProviderAvatarBadge(providerType = provider, sizeDp = 40)
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = provider.displayName,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = provider.badge,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = provider.freeTierSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                provider.curatedModels.forEach { model ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Text(
                            text = model,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { onOpenUrl(provider.keyPortalUrl) },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Get Free Key")
                }
                TextButton(
                    onClick = { onOpenUrl(provider.docsUrl) },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Docs")
                }
                Spacer(Modifier.weight(1f))
                OutlinedButton(
                    onClick = onAddKeyForProvider,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("catalog_add_${provider.name}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (savedCount > 0) "Add Another ($savedCount)" else "Add Key")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditKeyBottomSheet(
    editing: ApiKeyProfileEntity?,
    initialProvider: ProviderType,
    onSave: (
        label: String,
        provider: ProviderType,
        rawKey: String,
        baseUrl: String,
        model: String,
        makeActive: Boolean
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedProvider by remember(editing, initialProvider) {
        mutableStateOf(editing?.providerType ?: initialProvider)
    }
    var label by remember(editing, initialProvider) {
        mutableStateOf(editing?.label ?: "${initialProvider.displayName} Free")
    }
    var rawKey by remember(editing) { mutableStateOf("") }
    var showKey by remember { mutableStateOf(false) }
    var selectedModel by remember(editing, initialProvider) {
        mutableStateOf(editing?.selectedModel ?: initialProvider.defaultModel)
    }
    var baseUrl by remember(editing, initialProvider) {
        mutableStateOf(editing?.baseUrl ?: initialProvider.defaultBaseUrl)
    }
    var makeActive by remember(editing) {
        mutableStateOf(editing?.isActive ?: true)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (editing == null) "Add Free API Key" else "Edit Key Slot",
                style = MaterialTheme.typography.headlineSmall
            )

            if (editing == null) {
                Text(
                    text = "Provider",
                    style = MaterialTheme.typography.labelLarge
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProviderType.entries.forEach { provider ->
                        FilterChip(
                            selected = selectedProvider == provider,
                            onClick = {
                                selectedProvider = provider
                                label = "${provider.displayName} Free"
                                selectedModel = provider.defaultModel
                                baseUrl = provider.defaultBaseUrl
                            },
                            label = { Text(provider.displayName) }
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = selectedProvider.freeTierSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(12.dp)
                )
            }

            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                label = { Text("Slot Label") },
                placeholder = { Text("e.g. Groq Main Free Key") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("key_label_input")
            )

            OutlinedTextField(
                value = rawKey,
                onValueChange = { rawKey = it },
                label = {
                    Text(
                        if (editing == null) "API Key (${selectedProvider.keyPrefixHint})"
                        else "Replace API Key (leave blank to keep ${editing.maskedKey})"
                    )
                },
                placeholder = { Text(selectedProvider.keyPrefixHint) },
                singleLine = true,
                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showKey = !showKey }) {
                        Icon(
                            imageVector = if (showKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = "Toggle key visibility"
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("api_key_secret_input")
            )

            Text(
                text = "Quick-Pick Free Model",
                style = MaterialTheme.typography.labelLarge
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                selectedProvider.curatedModels.forEach { preset ->
                    FilterChip(
                        selected = selectedModel == preset,
                        onClick = { selectedModel = preset },
                        label = { Text(preset, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            OutlinedTextField(
                value = selectedModel,
                onValueChange = { selectedModel = it },
                label = { Text("Model ID") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("model_id_input")
            )

            AnimatedVisibility(visible = selectedProvider == ProviderType.CUSTOM || editing != null) {
                OutlinedTextField(
                    value = baseUrl,
                    onValueChange = { baseUrl = it },
                    label = { Text("Base Endpoint URL") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("base_url_input")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Switch to this key immediately",
                    style = MaterialTheme.typography.bodyMedium
                )
                Switch(
                    checked = makeActive,
                    onCheckedChange = { makeActive = it }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).heightIn(min = 50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Cancel")
                }
                StudioGradientButton(
                    text = if (editing == null) "Save & Test" else "Save Changes",
                    onClick = {
                        onSave(label, selectedProvider, rawKey, baseUrl, selectedModel, makeActive)
                    },
                    enabled = editing != null || rawKey.isNotBlank(),
                    modifier = Modifier
                        .weight(1.3f)
                        .testTag("save_api_key_button")
                )
            }
        }
    }
}
