package com.example.ui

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import com.example.data.TestScore
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.IndigoPulse
import com.example.ui.theme.RoseCoral
import kotlin.math.roundToInt

@Composable
fun TestsScreen(
    tests: List<TestScore>,
    isAdmin: Boolean,
    onDeleteTest: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTest by remember { mutableStateOf<TestScore?>(null) }
    var targetNextScore by remember { mutableFloatStateOf(88f) }

    val avgPct = if (tests.isNotEmpty()) tests.map { it.percentage }.average().toFloat() else 0f
    val bestRank = tests.minOfOrNull { it.rank.toInt() }
    val avgPercentile = if (tests.isNotEmpty()) tests.map { it.percentile }.average() else 0.0
    val projectedAvg = if (tests.isNotEmpty()) {
        (tests.map { it.percentage }.sum() + targetNextScore) / (tests.size + 1)
    } else targetNextScore
    val delta = projectedAvg - avgPct

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Performance Analytics",
                subtitle = "Score trend, percentiles & target predictor"
            )
        }

        // Top KPI Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricChip(
                    icon = Icons.Rounded.TrendingUp,
                    label = "Average",
                    value = "${avgPct.toInt()}%",
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                MetricChip(
                    icon = Icons.Rounded.EmojiEvents,
                    label = "Best Rank",
                    value = if (bestRank != null) "#$bestRank" else "—",
                    accent = AmberGold,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Trend Chart Card
        item {
            GlassCard(borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Score Progression",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Avg ${"%.1f".format(avgPercentile)}%ile • Dashed = 75% benchmark",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusBadge("${tests.size} TESTS", IndigoPulse)
                    }
                    Spacer(Modifier.height(10.dp))
                    ScoreTrendChart(
                        tests = tests,
                        accentColor = MaterialTheme.colorScheme.primary,
                        benchmarkPercent = 75f
                    )
                }
            }
        }

        // Extra Cool Feature: Target Score Predictor
        item {
            GlassCard(borderColor = EmeraldMint.copy(alpha = 0.3f)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AutoGraph,
                                contentDescription = null,
                                tint = EmeraldMint,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Next-Test Predictor",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        StatusBadge(
                            text = "${if (delta >= 0) "+" else ""}${"%.1f".format(delta)}%",
                            accent = if (delta >= 0) EmeraldMint else RoseCoral
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "If you score ${targetNextScore.roundToInt()}% on your next test, your overall average becomes ${"%.1f".format(projectedAvg)}%.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Slider(
                        value = targetNextScore,
                        onValueChange = { targetNextScore = it },
                        valueRange = 30f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = EmeraldMint,
                            activeTrackColor = EmeraldMint
                        ),
                        modifier = Modifier.testTag("score_predictor_slider")
                    )
                }
            }
        }

        item {
            SectionHeader(
                title = "Exam Scorecards",
                subtitle = "Tap any exam for detailed class comparison"
            )
        }

        if (tests.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Rounded.Insights,
                    title = "No scorecards yet",
                    message = "Test scores added by your admin will appear here with rank trends."
                )
            }
        } else {
            items(tests, key = { it.id }) { test ->
                val pct = test.percentage
                val accent = when {
                    pct >= 80f -> EmeraldMint
                    pct >= 65f -> MaterialTheme.colorScheme.primary
                    else -> AmberGold
                }
                GlassCard(
                    onClick = { selectedTest = test },
                    borderColor = accent.copy(alpha = 0.25f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = test.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${test.subject} • ${test.dateLabel}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${test.obtainedMarks}/${test.totalMarks}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = accent
                                )
                                Text(
                                    text = "Rank #${test.rank}/${test.totalStudents}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isAdmin) {
                                IconButton(onClick = { onDeleteTest(test.id, test.title) }) {
                                    Icon(
                                        Icons.Rounded.Delete,
                                        contentDescription = "Delete test",
                                        tint = RoseCoral,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { (pct / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = accent,
                            trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                        )
                    }
                }
            }
        }
    }

    selectedTest?.let { test ->
        val avgRatio = if (test.totalMarks > 0) test.classAvg.toFloat() / test.totalMarks.toFloat() else 0f
        AlertDialog(
            onDismissRequest = { selectedTest = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = {
                Text(test.title, style = MaterialTheme.typography.titleLarge)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "${test.subject} • ${test.dateLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusBadge("${test.percentage.toInt()}%", EmeraldMint)
                        StatusBadge("${"%.1f".format(test.percentile)}%ile", IndigoPulse)
                        StatusBadge("Rank #${test.rank}", AmberGold)
                    }
                    Text(
                        "You: ${test.obtainedMarks}/${test.totalMarks}",
                        style = MaterialTheme.typography.labelLarge
                    )
                    LinearProgressIndicator(
                        progress = { (test.percentage / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                        color = EmeraldMint
                    )
                    Text(
                        "Class Avg: ${test.classAvg}/${test.totalMarks}",
                        style = MaterialTheme.typography.labelLarge
                    )
                    LinearProgressIndicator(
                        progress = { avgRatio.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (test.remarks.isNotBlank()) {
                        Text(
                            "Faculty Remarks: ${test.remarks}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedTest = null }) {
                    Text("Close", color = MaterialTheme.colorScheme.primary)
                }
            }
        )
    }
}
