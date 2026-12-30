package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AdminConfig
import com.example.data.FeeInstallment
import com.example.data.FocusSession
import com.example.data.NoticeItem
import com.example.data.StudentAccount
import com.example.ui.theme.AmberGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.IndigoPulse
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoseCoral
import java.text.NumberFormat
import java.util.Locale

@Composable
fun HubScreen(
    subTab: Int,
    activeAccount: StudentAccount?,
    isAdmin: Boolean,
    fees: List<FeeInstallment>,
    notices: List<NoticeItem>,
    focusSessions: List<FocusSession>,
    timerDurationSeconds: Int,
    timerRemainingSeconds: Int,
    timerRunning: Boolean,
    timerModeLabel: String,
    timerSubject: String,
    onSubTabChanged: (Int) -> Unit,
    onMarkNoticeRead: (String) -> Unit,
    onMarkAllNoticesRead: () -> Unit,
    onSelectTimerMode: (Int, String) -> Unit,
    onSelectTimerSubject: (String) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onCompleteTimerEarly: () -> Unit,
    onSelectAccent: (String) -> Unit,
    onAdminMarkFeePaid: (String) -> Unit,
    onAdminDeleteSubDoc: (String, String, String) -> Unit,
    onOpenAdmin: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val tabs = listOf("Fees", "Notices", "Focus", "Profile")
            tabs.forEachIndexed { idx, label ->
                val selected = subTab == idx
                Surface(
                    onClick = { onSubTabChanged(idx) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("hub_tab_$idx")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) ObsidianBg else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Surface(
                onClick = onOpenAdmin,
                shape = RoundedCornerShape(14.dp),
                color = if (isAdmin) EmeraldMint.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, if (isAdmin) EmeraldMint else MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("hub_tab_admin")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AdminPanelSettings,
                        contentDescription = null,
                        tint = if (isAdmin) EmeraldMint else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Admin",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (isAdmin) EmeraldMint else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        when (subTab) {
            0 -> FeesPane(fees, isAdmin, onAdminMarkFeePaid, onAdminDeleteSubDoc)
            1 -> NoticesPane(notices, isAdmin, onMarkNoticeRead, onMarkAllNoticesRead, onAdminDeleteSubDoc)
            2 -> FocusPane(
                sessions = focusSessions,
                durationSeconds = timerDurationSeconds,
                remainingSeconds = timerRemainingSeconds,
                isRunning = timerRunning,
                modeLabel = timerModeLabel,
                selectedSubject = timerSubject,
                onSelectMode = onSelectTimerMode,
                onSelectSubject = onSelectTimerSubject,
                onToggle = onToggleTimer,
                onReset = onResetTimer,
                onCompleteEarly = onCompleteTimerEarly
            )
            else -> ProfilePane(activeAccount, isAdmin, onSelectAccent, onOpenAdmin, onSignOut)
        }
    }
}

@Composable
private fun FeesPane(
    fees: List<FeeInstallment>,
    isAdmin: Boolean,
    onAdminMarkFeePaid: (String) -> Unit,
    onAdminDeleteSubDoc: (String, String, String) -> Unit
) {
    var receiptFee by remember { mutableStateOf<FeeInstallment?>(null) }
    val currency = NumberFormat.getIntegerInstance(Locale.US)
    val total = fees.sumOf { it.amount }
    val paid = fees.filter { it.status == "PAID" }.sumOf { it.amount }
    val pending = (total - paid).coerceAtLeast(0L)
    val progress = if (total > 0) paid.toFloat() / total.toFloat() else 1f

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GlassCard(borderColor = EmeraldMint.copy(alpha = 0.35f)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Fee Summary", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Paid ₹${currency.format(paid)} of ₹${currency.format(total)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusBadge(
                            text = if (pending == 0L) "CLEARED" else "₹${currency.format(pending)} DUE",
                            accent = if (pending == 0L) EmeraldMint else AmberGold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                        color = EmeraldMint,
                        trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                    )
                }
            }
        }

        if (fees.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    title = "No fee installments",
                    message = "Fee schedules and receipts will appear here."
                )
            }
        } else {
            items(fees, key = { it.id }) { fee ->
                val accent = when (fee.status) {
                    "PAID" -> EmeraldMint
                    "OVERDUE" -> RoseCoral
                    else -> AmberGold
                }
                GlassCard(
                    onClick = { if (fee.status == "PAID") receiptFee = fee },
                    borderColor = accent.copy(alpha = 0.25f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(fee.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    text = if (fee.status == "PAID") "Paid ${fee.paidDate} • ${fee.paymentMode}" else "Due ${fee.dueDate}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    "₹${currency.format(fee.amount)}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(Modifier.height(4.dp))
                                StatusBadge(fee.status, accent)
                            }
                        }
                        if (fee.status == "PAID" || isAdmin) {
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (fee.status == "PAID") {
                                    TextButton(onClick = { receiptFee = fee }) {
                                        Icon(Icons.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Receipt")
                                    }
                                }
                                if (isAdmin && fee.status != "PAID") {
                                    TextButton(onClick = { onAdminMarkFeePaid(fee.id) }) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldMint, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Mark Paid", color = EmeraldMint)
                                    }
                                }
                                if (isAdmin) {
                                    IconButton(onClick = { onAdminDeleteSubDoc("fees", fee.id, fee.title) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete fee", tint = RoseCoral, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    receiptFee?.let { fee ->
        AlertDialog(
            onDismissRequest = { receiptFee = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            icon = { Icon(Icons.Rounded.ReceiptLong, contentDescription = null, tint = EmeraldMint) },
            title = { Text("Digital Receipt", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(fee.title, style = MaterialTheme.typography.titleMedium)
                    Text("Receipt No: ${fee.receiptNo.ifBlank { "RCP-VERIFIED" }}", style = MaterialTheme.typography.labelMedium)
                    Text("Amount Paid: ₹${currency.format(fee.amount)}", style = MaterialTheme.typography.bodyMedium)
                    Text("Paid On: ${fee.paidDate}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Payment Mode: ${fee.paymentMode}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    StatusBadge("VERIFIED PAYMENT", EmeraldMint)
                }
            },
            confirmButton = {
                TextButton(onClick = { receiptFee = null }) { Text("Done") }
            }
        )
    }
}

@Composable
private fun NoticesPane(
    notices: List<NoticeItem>,
    isAdmin: Boolean,
    onMarkNoticeRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onAdminDeleteSubDoc: (String, String, String) -> Unit
) {
    val unread = notices.count { !it.read }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Institute Notices",
                subtitle = "$unread unread alert${if (unread == 1) "" else "s"}",
                actionLabel = if (unread > 0) "Mark All Read" else null,
                onActionClick = onMarkAllRead
            )
        }
        if (notices.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Rounded.Campaign,
                    title = "All caught up",
                    message = "No announcements right now."
                )
            }
        } else {
            items(notices, key = { it.id }) { notice ->
                val accent = when (notice.category) {
                    "EXAM" -> RoseCoral
                    "FEES" -> AmberGold
                    "SCHEDULE" -> MaterialTheme.colorScheme.primary
                    else -> IndigoPulse
                }
                GlassCard(
                    onClick = { if (!notice.read) onMarkNoticeRead(notice.id) },
                    borderColor = if (!notice.read) accent.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                StatusBadge(notice.category, accent)
                                if (notice.pinned) {
                                    Icon(Icons.Rounded.PushPin, contentDescription = "Pinned", tint = AmberGold, modifier = Modifier.size(14.dp))
                                }
                                if (!notice.read) {
                                    StatusBadge("NEW", MaterialTheme.colorScheme.primary)
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(notice.dateLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (isAdmin) {
                                    IconButton(onClick = { onAdminDeleteSubDoc("notices", notice.id, notice.title) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete notice", tint = RoseCoral, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(notice.title, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            notice.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (notice.read) {
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.DoneAll, contentDescription = null, tint = EmeraldMint, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Read", style = MaterialTheme.typography.labelSmall, color = EmeraldMint)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FocusPane(
    sessions: List<FocusSession>,
    durationSeconds: Int,
    remainingSeconds: Int,
    isRunning: Boolean,
    modeLabel: String,
    selectedSubject: String,
    onSelectMode: (Int, String) -> Unit,
    onSelectSubject: (String) -> Unit,
    onToggle: () -> Unit,
    onReset: () -> Unit,
    onCompleteEarly: () -> Unit
) {
    val progress = if (durationSeconds > 0) remainingSeconds.toFloat() / durationSeconds.toFloat() else 0f
    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val totalFocusMins = sessions.sumOf { it.durationMinutes.toInt() }
    val accent = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 11f)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_focus_zen_1798656020165)
                } else null
                AsyncImage(
                    model = R.drawable.img_focus_zen_1798656020165,
                    contentDescription = "Focus timer calm dark halo",
                    placeholder = previewPainter,
                    error = previewPainter,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(ObsidianBg.copy(alpha = 0.45f), ObsidianBg.copy(alpha = 0.85f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(modifier = Modifier.size(168.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.size(168.dp)) {
                            val strokePx = 10.dp.toPx()
                            val inset = strokePx / 2f
                            val arcSize = Size(size.width - strokePx, size.height - strokePx)
                            drawArc(
                                color = track,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(strokePx, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = accent,
                                startAngle = -90f,
                                sweepAngle = progress * 360f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(strokePx, cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "%02d:%02d".format(mins, secs),
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "$selectedSubject • $modeLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onToggle,
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = ObsidianBg),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("focus_play_pause")
                        ) {
                            Icon(if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (isRunning) "Pause" else "Start Focus")
                        }
                        OutlinedButton(
                            onClick = onReset,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Reset timer")
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Timer Mode", style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        15 to "Sprint 15m",
                        25 to "Pomodoro 25m",
                        50 to "Deep Work 50m"
                    ).forEach { (m, label) ->
                        FilterChip(
                            selected = modeLabel == label,
                            onClick = { onSelectMode(m, label) },
                            label = { Text(label) }
                        )
                    }
                }
                Text("Focus Subject", style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Physics", "Chemistry", "Mathematics", "Computer Sci", "English").forEach { subj ->
                        FilterChip(
                            selected = selectedSubject == subj,
                            onClick = { onSelectSubject(subj) },
                            label = { Text(subj) }
                        )
                    }
                }
                TextButton(onClick = onCompleteEarly) {
                    Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Log Completed Session Now (+XP)")
                }
            }
        }

        item {
            GlassCard(borderColor = IndigoPulse.copy(alpha = 0.3f)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Weekly Focus Minutes", style = MaterialTheme.typography.titleMedium)
                        StatusBadge("${totalFocusMins}m TOTAL", IndigoPulse)
                    }
                    Spacer(Modifier.height(10.dp))
                    WeeklyFocusBarChart(sessions = sessions, accentColor = IndigoPulse)
                }
            }
        }
    }
}

@Composable
private fun ProfilePane(
    account: StudentAccount?,
    isAdmin: Boolean,
    onSelectAccent: (String) -> Unit,
    onOpenAdmin: () -> Unit,
    onSignOut: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard(borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = CircleShape,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier.size(62.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = account?.initials ?: "ST",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(account?.fullName ?: "Student", style = MaterialTheme.typography.titleLarge)
                        Text(
                            account?.email ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusBadge(account?.role ?: "STUDENT", if (isAdmin) EmeraldMint else MaterialTheme.colorScheme.primary)
                            StatusBadge("LVL ${((account?.xpPoints ?: 0L) / 250L) + 1}", AmberGold)
                        }
                    }
                }
            }
        }

        item {
            GlassCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.School, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Academic Identity", style = MaterialTheme.typography.titleMedium)
                    }
                    ProfileInfoRow("Institute", account?.instituteName ?: "Apex Coaching Academy")
                    ProfileInfoRow("Batch", account?.batchName ?: "—")
                    ProfileInfoRow("Roll Number", account?.rollNumber ?: "—")
                    ProfileInfoRow("Phone", account?.phone?.ifBlank { "Not set" } ?: "Not set")
                    ProfileInfoRow("Parent Contact", account?.parentPhone?.ifBlank { "Not set" } ?: "Not set")
                }
            }
        }

        item {
            GlassCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Obsidian Accent Theme", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(
                            "CYAN" to ElectricCyan,
                            "INDIGO" to IndigoPulse,
                            "EMERALD" to EmeraldMint,
                            "AMBER" to AmberGold
                        ).forEach { (key, color) ->
                            val selected = (account?.accentKey ?: "CYAN") == key
                            Surface(
                                onClick = { onSelectAccent(key) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) color.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) color else MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("accent_$key")
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Box(modifier = Modifier.size(16.dp).clip(CircleShape).background(color))
                                    Spacer(Modifier.height(2.dp))
                                    Text(key.take(3), style = MaterialTheme.typography.labelSmall, color = color)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            GlassCard(
                onClick = onOpenAdmin,
                borderColor = (if (isAdmin) EmeraldMint else MaterialTheme.colorScheme.outline).copy(alpha = 0.5f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.AdminPanelSettings,
                        contentDescription = null,
                        tint = if (isAdmin) EmeraldMint else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Admin Account Manager", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (isAdmin) "Authorized • Add/edit/delete any account info" else "Locked to ${AdminConfig.ADMIN_EMAIL}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isAdmin) EmeraldMint else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, RoseCoral.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseCoral),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Sign Out", style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onBackground)
    }
}
