package com.example.ui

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AttendanceLog
import com.example.data.BunkCalculator
import com.example.data.LectureSlot
import com.example.data.SubjectItem
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoseCoral
import com.example.ui.theme.subjectAccentColor
import kotlin.math.roundToInt

@Composable
fun ClassesScreen(
    initialSubTab: Int,
    targetAttendance: Int,
    isAdmin: Boolean,
    subjects: List<SubjectItem>,
    lectures: List<LectureSlot>,
    attendanceLogs: List<AttendanceLog>,
    onSubTabChanged: (Int) -> Unit,
    onMarkAttendance: (SubjectItem, String) -> Unit,
    onTargetChanged: (Int) -> Unit,
    onAdminDeleteSubDoc: (String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedDay by remember { mutableIntStateOf(1) }
    var simAttend by remember { mutableIntStateOf(0) }
    var simSkip by remember { mutableIntStateOf(0) }

    Column(modifier = modifier.fillMaxSize()) {
        // Segmented Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Timetable", "Attendance", "Bunk Calc").forEachIndexed { idx, label ->
                val selected = initialSubTab == idx
                Surface(
                    onClick = { onSubTabChanged(idx) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(
                        1.dp,
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("classes_tab_$idx")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) ObsidianBg else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        when (initialSubTab) {
            0 -> TimetablePane(
                lectures = lectures,
                selectedDay = selectedDay,
                isAdmin = isAdmin,
                onSelectDay = { selectedDay = it },
                onDeleteLecture = { id, name -> onAdminDeleteSubDoc("lectures", id, name) }
            )
            1 -> AttendancePane(
                subjects = subjects,
                logs = attendanceLogs,
                targetAttendance = targetAttendance,
                isAdmin = isAdmin,
                onMarkAttendance = onMarkAttendance,
                onDeleteLog = { id, name -> onAdminDeleteSubDoc("attendance", id, name) },
                onDeleteSubject = { id, name -> onAdminDeleteSubDoc("subjects", id, name) }
            )
            else -> BunkCalcPane(
                subjects = subjects,
                targetAttendance = targetAttendance,
                simAttend = simAttend,
                simSkip = simSkip,
                onTargetChanged = onTargetChanged,
                onSimAttendDelta = { simAttend = (simAttend + it).coerceIn(0, 40) },
                onSimSkipDelta = { simSkip = (simSkip + it).coerceIn(0, 40) },
                onResetSim = {
                    simAttend = 0
                    simSkip = 0
                }
            )
        }
    }
}

@Composable
private fun TimetablePane(
    lectures: List<LectureSlot>,
    selectedDay: Int,
    isAdmin: Boolean,
    onSelectDay: (Int) -> Unit,
    onDeleteLecture: (String, String) -> Unit
) {
    val days = listOf(1 to "Mon", 2 to "Tue", 3 to "Wed", 4 to "Thu", 5 to "Fri", 6 to "Sat")
    val daySlots = lectures.filter { it.dayOfWeek.toInt() == selectedDay }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                days.forEach { (num, label) ->
                    val selected = selectedDay == num
                    Surface(
                        onClick = { onSelectDay(num) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .width(64.dp)
                            .height(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        if (daySlots.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Rounded.CalendarMonth,
                    title = "Free day!",
                    message = "No coaching classes scheduled for this day."
                )
            }
        } else {
            items(daySlots, key = { it.id }) { slot ->
                val accent = subjectAccentColor(slot.colorKey)
                GlassCard(borderColor = accent.copy(alpha = 0.28f)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(66.dp)
                        ) {
                            Text(
                                text = slot.startTime.replace(" AM", "").replace(" PM", ""),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = accent
                            )
                            Text(
                                text = slot.endTime,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(50.dp)
                                .clip(RoundedCornerShape(50))
                                .background(accent)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = slot.subjectName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${slot.faculty} • ${slot.room}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(6.dp))
                            StatusBadge(slot.slotType, accent)
                        }
                        if (isAdmin) {
                            IconButton(
                                onClick = { onDeleteLecture(slot.id, slot.subjectName) }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = "Delete lecture",
                                    tint = RoseCoral,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AttendancePane(
    subjects: List<SubjectItem>,
    logs: List<AttendanceLog>,
    targetAttendance: Int,
    isAdmin: Boolean,
    onMarkAttendance: (SubjectItem, String) -> Unit,
    onDeleteLog: (String, String) -> Unit,
    onDeleteSubject: (String, String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Subject Attendance",
                subtitle = "Quick check-in updates live counts in cloud"
            )
        }
        items(subjects, key = { it.id }) { subj ->
            val accent = subjectAccentColor(subj.colorKey)
            val pct = subj.percentage
            val isSafe = pct >= targetAttendance
            GlassCard(borderColor = accent.copy(alpha = 0.25f)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = subj.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${subj.code} • ${subj.faculty}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${pct.toInt()}%",
                            style = MaterialTheme.typography.titleLarge,
                            color = if (isSafe) EmeraldMint else RoseCoral
                        )
                        if (isAdmin) {
                            IconButton(onClick = { onDeleteSubject(subj.id, subj.name) }) {
                                Icon(
                                    Icons.Rounded.Delete,
                                    contentDescription = "Delete subject",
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
                        color = if (isSafe) accent else RoseCoral,
                        trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${subj.attendedClasses}/${subj.totalClasses} classes",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            MiniStatusAction("P", EmeraldMint) { onMarkAttendance(subj, "PRESENT") }
                            MiniStatusAction("L", AmberGold) { onMarkAttendance(subj, "LATE") }
                            MiniStatusAction("A", RoseCoral) { onMarkAttendance(subj, "ABSENT") }
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            SectionHeader(title = "Recent Check-ins", subtitle = "${logs.size} recorded sessions")
        }
        if (logs.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Rounded.CheckCircle,
                    title = "No logs yet",
                    message = "Tap P, L, or A on any subject to record attendance."
                )
            }
        } else {
            items(logs.take(15), key = { it.id }) { log ->
                val statusColor = when (log.status) {
                    "PRESENT" -> EmeraldMint
                    "LATE" -> AmberGold
                    else -> RoseCoral
                }
                GlassCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = log.subjectName,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${log.dateLabel} • ${log.timeLabel}" + if (log.remarks.isNotBlank()) " — ${log.remarks}" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        StatusBadge(log.status, statusColor)
                        if (isAdmin) {
                            IconButton(onClick = { onDeleteLog(log.id, log.subjectName) }) {
                                Icon(
                                    Icons.Rounded.Delete,
                                    contentDescription = "Delete log",
                                    tint = RoseCoral,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStatusAction(
    label: String,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = accent.copy(alpha = 0.14f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = Modifier
            .size(width = 48.dp, height = 48.dp)
            .testTag("mark_status_$label")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
        }
    }
}

@Composable
private fun BunkCalcPane(
    subjects: List<SubjectItem>,
    targetAttendance: Int,
    simAttend: Int,
    simSkip: Int,
    onTargetChanged: (Int) -> Unit,
    onSimAttendDelta: (Int) -> Unit,
    onSimSkipDelta: (Int) -> Unit,
    onResetSim: () -> Unit
) {
    val baseAttended = subjects.sumOf { it.attendedClasses.toInt() }
    val baseTotal = subjects.sumOf { it.totalClasses.toInt() }
    val simAttendedTotal = baseAttended + simAttend
    val simClassesTotal = baseTotal + simAttend + simSkip
    val simResult = BunkCalculator.calculate(simAttendedTotal, simClassesTotal, targetAttendance)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard(
                borderColor = (if (simResult.isSafe) EmeraldMint else RoseCoral).copy(alpha = 0.45f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ArcGauge(
                            percentage = simResult.projectedPercent,
                            accentColor = if (simResult.isSafe) EmeraldMint else RoseCoral,
                            size = 86.dp,
                            centerLabel = "${simResult.projectedPercent.toInt()}%",
                            subLabel = "PROJ"
                        )
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Smart Bunk Simulator",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (simResult.isSafe) {
                                    "You can safely skip ${simResult.canSkip} more lecture${if (simResult.canSkip == 1) "" else "s"}!"
                                } else {
                                    "Attend ${simResult.mustAttend} consecutive lecture${if (simResult.mustAttend == 1) "" else "s"} to recover."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (simResult.isSafe) EmeraldMint else RoseCoral
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Simulated: $simAttendedTotal / $simClassesTotal classes",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Target Threshold",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "$targetAttendance%",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = targetAttendance.toFloat(),
                        onValueChange = { onTargetChanged(it.roundToInt()) },
                        valueRange = 50f..95f,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("bunk_target_slider")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StepperBox(
                            label = "Attend next",
                            count = simAttend,
                            accent = EmeraldMint,
                            onMinus = { onSimAttendDelta(-1) },
                            onPlus = { onSimAttendDelta(1) },
                            modifier = Modifier.weight(1f)
                        )
                        StepperBox(
                            label = "Skip next",
                            count = simSkip,
                            accent = RoseCoral,
                            onMinus = { onSimSkipDelta(-1) },
                            onPlus = { onSimSkipDelta(1) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (simAttend > 0 || simSkip > 0) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Reset simulation",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .align(Alignment.End)
                                .clickable(onClick = onResetSim)
                                .padding(horizontal = 8.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Per-Subject Forecast",
                subtitle = "Exact skip or recovery margin at $targetAttendance%"
            )
        }
        items(subjects, key = { it.id }) { subj ->
            val res = BunkCalculator.calculate(subj.attendedClasses.toInt(), subj.totalClasses.toInt(), targetAttendance)
            GlassCard(
                borderColor = (if (res.isSafe) EmeraldMint else RoseCoral).copy(alpha = 0.25f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = subj.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${subj.attendedClasses}/${subj.totalClasses} (${subj.percentage.toInt()}%)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StatusBadge(
                        text = if (res.isSafe) "SKIP ${res.canSkip}" else "NEED ${res.mustAttend}",
                        accent = if (res.isSafe) EmeraldMint else RoseCoral
                    )
                }
            }
        }
    }
}

@Composable
private fun StepperBox(
    label: String,
    count: Int,
    accent: androidx.compose.ui.graphics.Color,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onMinus) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease $label", tint = accent)
                }
                Text(
                    text = "$count",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = accent
                )
                IconButton(onClick = onPlus) {
                    Icon(Icons.Rounded.Add, contentDescription = "Increase $label", tint = accent)
                }
            }
        }
    }
}
