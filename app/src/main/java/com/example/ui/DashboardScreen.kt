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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.BunkCalculator
import com.example.data.FeeInstallment
import com.example.data.LectureSlot
import com.example.data.NoticeItem
import com.example.data.StudentAccount
import com.example.data.SubjectItem
import com.example.data.TestScore
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.IndigoPulse
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoseCoral
import com.example.ui.theme.subjectAccentColor
import java.text.NumberFormat
import java.util.Locale

@Composable
fun DashboardScreen(
    activeAccount: StudentAccount?,
    isAdmin: Boolean,
    isInspectingOther: Boolean,
    subjects: List<SubjectItem>,
    lectures: List<LectureSlot>,
    tests: List<TestScore>,
    fees: List<FeeInstallment>,
    notices: List<NoticeItem>,
    onOpenBunkCalc: () -> Unit,
    onOpenFocus: () -> Unit,
    onOpenNotices: () -> Unit,
    onOpenFees: () -> Unit,
    onOpenTests: () -> Unit,
    onOpenClasses: () -> Unit,
    onOpenAdmin: () -> Unit,
    onResetToSelf: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalAttended = subjects.sumOf { it.attendedClasses.toInt() }
    val totalClasses = subjects.sumOf { it.totalClasses.toInt() }
    val overallPct = if (totalClasses > 0) (totalAttended.toFloat() / totalClasses.toFloat()) * 100f else 100f
    val targetPct = (activeAccount?.targetAttendance ?: 75L).toInt()
    val overallBunk = BunkCalculator.calculate(totalAttended, totalClasses, targetPct)

    val avgScorePct = if (tests.isNotEmpty()) tests.map { it.percentage }.average().toFloat() else 0f
    val bestRank = tests.minOfOrNull { it.rank.toInt() }
    val pendingFees = fees.filter { it.status != "PAID" }.sumOf { it.amount }
    val unreadNotices = notices.count { !it.read }
    val todayLectures = lectures.filter { it.dayOfWeek == 1L }.ifEmpty { lectures.take(3) }
    val currency = NumberFormat.getIntegerInstance(Locale.US)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Admin Inspection Banner
        if (isInspectingOther && activeAccount != null) {
            item {
                GlassCard(
                    borderColor = EmeraldMint.copy(alpha = 0.5f),
                    containerColor = EmeraldMint.copy(alpha = 0.1f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = null,
                                tint = EmeraldMint,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Inspecting: ${activeAccount.fullName}",
                                style = MaterialTheme.typography.titleSmall,
                                color = EmeraldMint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            color = EmeraldMint.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(50),
                            onClick = onResetToSelf,
                            modifier = Modifier.testTag("reset_to_self_button")
                        ) {
                            Text(
                                text = "Back to Mine",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = EmeraldMint,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 8.2f)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_hero_dashboard_1798656020024)
                } else null
                AsyncImage(
                    model = R.drawable.img_hero_dashboard_1798656020024,
                    contentDescription = "Student dashboard hero art",
                    placeholder = previewPainter,
                    error = previewPainter,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    ObsidianBg.copy(alpha = 0.9f),
                                    ObsidianBg.copy(alpha = 0.55f),
                                    Color.Transparent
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
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = AmberGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "${activeAccount?.streakDays ?: 1}d streak • ${activeAccount?.xpPoints ?: 0} XP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                        if (isAdmin) {
                            StatusBadge("ADMIN", EmeraldMint)
                        }
                    }

                    Column {
                        Text(
                            text = activeAccount?.instituteName ?: "Apex Coaching Academy",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Hey, ${activeAccount?.fullName?.substringBefore(" ") ?: "Scholar"}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${activeAccount?.batchName ?: "JEE Zenith A1"} • Roll ${activeAccount?.rollNumber ?: "APX"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Primary Attendance & Status Card
        item {
            GlassCard(
                onClick = onOpenClasses,
                borderColor = (if (overallBunk.isSafe) EmeraldMint else RoseCoral).copy(alpha = 0.35f),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_attendance_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ArcGauge(
                        percentage = overallPct,
                        accentColor = if (overallBunk.isSafe) EmeraldMint else RoseCoral,
                        size = 86.dp,
                        strokeWidth = 9.dp,
                        centerLabel = "${overallPct.toInt()}%",
                        subLabel = "$totalAttended/$totalClasses"
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Overall Attendance",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (overallBunk.isSafe) {
                                "Safe buffer: you can skip ${overallBunk.canSkip} class${if (overallBunk.canSkip == 1) "" else "es"} and stay ≥ $targetPct%."
                            } else {
                                "Recovery mode: attend the next ${overallBunk.mustAttend} class${if (overallBunk.mustAttend == 1) "" else "es"} to reach $targetPct%."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (overallBunk.isSafe) EmeraldMint else RoseCoral
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusBadge(
                                text = "TARGET $targetPct%",
                                accent = MaterialTheme.colorScheme.primary
                            )
                            StatusBadge(
                                text = if (overallBunk.isSafe) "ON TRACK" else "ALERT",
                                accent = if (overallBunk.isSafe) EmeraldMint else RoseCoral
                            )
                        }
                    }
                }
            }
        }

        // 2x2 Quick Telemetry Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TelemetryCard(
                        icon = Icons.Rounded.TrendingUp,
                        title = "Avg Score",
                        value = if (tests.isNotEmpty()) "${avgScorePct.toInt()}%" else "—",
                        subtitle = if (bestRank != null) "Best Rank #$bestRank" else "No tests yet",
                        accent = IndigoPulse,
                        onClick = onOpenTests,
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryCard(
                        icon = Icons.Rounded.AccountBalanceWallet,
                        title = "Pending Fees",
                        value = if (pendingFees > 0) "₹${currency.format(pendingFees)}" else "Cleared",
                        subtitle = "${fees.count { it.status == "OVERDUE" }} overdue",
                        accent = if (pendingFees > 0) AmberGold else EmeraldMint,
                        onClick = onOpenFees,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TelemetryCard(
                        icon = Icons.Rounded.Schedule,
                        title = "Classes",
                        value = "${todayLectures.size} Today",
                        subtitle = "${subjects.size} enrolled",
                        accent = MaterialTheme.colorScheme.primary,
                        onClick = onOpenClasses,
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryCard(
                        icon = Icons.Rounded.Notifications,
                        title = "Notices",
                        value = "$unreadNotices Unread",
                        subtitle = "${notices.size} total alerts",
                        accent = if (unreadNotices > 0) RoseCoral else EmeraldMint,
                        onClick = onOpenNotices,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Quick Actions Row (Extra Cool Tools)
        item {
            Column {
                SectionHeader(title = "Power Tools", subtitle = "Built beyond standard Classpro")
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        icon = Icons.Rounded.Calculate,
                        label = "Bunk Calc",
                        accent = EmeraldMint,
                        onClick = onOpenBunkCalc,
                        modifier = Modifier.testTag("quick_bunk_calc")
                    )
                    QuickActionTile(
                        icon = Icons.Rounded.Timer,
                        label = "Focus Timer",
                        accent = IndigoPulse,
                        onClick = onOpenFocus,
                        modifier = Modifier.testTag("quick_focus_timer")
                    )
                    QuickActionTile(
                        icon = Icons.Rounded.AutoGraph,
                        label = "Predictor",
                        accent = MaterialTheme.colorScheme.primary,
                        onClick = onOpenTests,
                        modifier = Modifier.testTag("quick_predictor")
                    )
                    QuickActionTile(
                        icon = Icons.Rounded.Campaign,
                        label = "Notices",
                        accent = AmberGold,
                        onClick = onOpenNotices,
                        modifier = Modifier.testTag("quick_notices")
                    )
                    if (isAdmin) {
                        QuickActionTile(
                            icon = Icons.Rounded.VerifiedUser,
                            label = "Admin Hub",
                            accent = EmeraldMint,
                            onClick = onOpenAdmin,
                            modifier = Modifier.testTag("quick_admin_hub")
                        )
                    }
                }
            }
        }

        // Today's Schedule Peek
        item {
            SectionHeader(
                title = "Upcoming Lectures",
                subtitle = "Real-time coaching timetable",
                actionLabel = "Full Schedule",
                onActionClick = onOpenClasses
            )
        }
        if (todayLectures.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Rounded.Schedule,
                    title = "No lectures scheduled",
                    message = "Your timetable is clear for now."
                )
            }
        } else {
            items(todayLectures.size) { idx ->
                val slot = todayLectures[idx]
                val accent = subjectAccentColor(slot.colorKey)
                GlassCard(borderColor = accent.copy(alpha = 0.25f)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(46.dp)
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
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = slot.startTime,
                                style = MaterialTheme.typography.labelMedium,
                                color = accent
                            )
                            Spacer(Modifier.height(4.dp))
                            StatusBadge(slot.slotType, accent)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetryCard(
    icon: ImageVector,
    title: String,
    value: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        onClick = onClick,
        borderColor = accent.copy(alpha = 0.24f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Surface(
                color = accent.copy(alpha = 0.14f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .width(96.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = accent.copy(alpha = 0.15f),
                shape = CircleShape,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1
            )
        }
    }
}
