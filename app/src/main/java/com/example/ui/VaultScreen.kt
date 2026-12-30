package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.StudyMaterial
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.IndigoPulse
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoseCoral
import com.example.ui.theme.VioletGlow

@Composable
fun VaultScreen(
    materials: List<StudyMaterial>,
    isAdmin: Boolean,
    onToggleBookmark: (StudyMaterial) -> Unit,
    onToggleDownloaded: (StudyMaterial) -> Unit,
    onToggleReviewed: (StudyMaterial) -> Unit,
    onDeleteMaterial: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var search by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("ALL") }
    var previewMaterial by remember { mutableStateOf<StudyMaterial?>(null) }

    val filters = listOf(
        "ALL" to "All",
        "FORMULA" to "Formula",
        "DPP" to "DPP",
        "NOTES" to "Notes",
        "ANSWER_KEY" to "Answer Key",
        "SAVED" to "Saved"
    )

    val filtered = remember(materials, search, selectedFilter) {
        materials.filter { m ->
            val matchFilter = when (selectedFilter) {
                "ALL" -> true
                "SAVED" -> m.bookmarked
                else -> m.category == selectedFilter
            }
            val q = search.trim()
            val matchQuery = q.isEmpty() ||
                m.title.contains(q, ignoreCase = true) ||
                m.subject.contains(q, ignoreCase = true)
            matchFilter && matchQuery
        }
    }

    val reviewedCount = materials.count { it.reviewed }
    val reviewProgress = if (materials.isNotEmpty()) reviewedCount.toFloat() / materials.size.toFloat() else 0f

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Study Vault",
                subtitle = "Notes, answer keys, DPPs & flash formula decks"
            )
        }

        // Review Mastery Progress Card
        item {
            GlassCard(borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Revision Mastery",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "$reviewedCount / ${materials.size} reviewed",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldMint
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { reviewProgress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50)),
                        color = EmeraldMint,
                        trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                    )
                }
            }
        }

        // Search Bar
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search notes, subjects, DPPs...") },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null)
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("vault_search_input")
            )
        }

        // Filter Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { (key, label) ->
                    val selected = selectedFilter == key
                    FilterChip(
                        selected = selected,
                        onClick = { selectedFilter = key },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Rounded.FolderSpecial,
                    title = "No matching resources",
                    message = "Try a different filter or search keyword."
                )
            }
        } else {
            items(filtered, key = { it.id }) { mat ->
                val catColor = when (mat.category) {
                    "FORMULA" -> MaterialTheme.colorScheme.primary
                    "DPP" -> AmberGold
                    "ANSWER_KEY" -> EmeraldMint
                    else -> VioletGlow
                }
                GlassCard(
                    onClick = { previewMaterial = mat },
                    borderColor = catColor.copy(alpha = 0.25f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.Top) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    StatusBadge(mat.category.replace("_", " "), catColor)
                                    if (mat.reviewed) {
                                        StatusBadge("REVIEWED", EmeraldMint)
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = mat.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${mat.subject} • ${mat.uploadedBy} • ${mat.fileSizeLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row {
                                IconButton(onClick = { onToggleBookmark(mat) }) {
                                    Icon(
                                        imageVector = if (mat.bookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        contentDescription = "Toggle bookmark",
                                        tint = if (mat.bookmarked) AmberGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(onClick = { onToggleDownloaded(mat) }) {
                                    Icon(
                                        imageVector = if (mat.downloaded) Icons.Rounded.DownloadDone else Icons.Rounded.FileDownload,
                                        contentDescription = "Toggle offline save",
                                        tint = if (mat.downloaded) EmeraldMint else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                if (isAdmin) {
                                    IconButton(onClick = { onDeleteMaterial(mat.id, mat.title) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = "Delete material",
                                            tint = RoseCoral,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = mat.summaryText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    previewMaterial?.let { mat ->
        AlertDialog(
            onDismissRequest = { previewMaterial = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            icon = {
                Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            },
            title = { Text(mat.title, style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusBadge(mat.subject, IndigoPulse)
                        StatusBadge(mat.fileSizeLabel, MaterialTheme.colorScheme.primary)
                    }
                    Text(
                        text = "Uploaded by ${mat.uploadedBy} • ${mat.dateLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = mat.summaryText.ifBlank { "Resource summary available after faculty upload." },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { previewMaterial = null }) {
                    Text("Close")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onToggleReviewed(mat)
                        previewMaterial = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (mat.reviewed) MaterialTheme.colorScheme.surfaceVariant else EmeraldMint,
                        contentColor = if (mat.reviewed) MaterialTheme.colorScheme.onBackground else ObsidianBg
                    )
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (mat.reviewed) "Mark Unread" else "Reviewed (+25 XP)")
                }
            }
        )
    }
}
