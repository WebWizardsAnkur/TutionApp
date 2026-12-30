package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AdminConfig
import com.example.data.StudentAccount
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.IndigoPulse
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoseCoral

@Composable
fun AdminScreen(
    isAdmin: Boolean,
    currentUserId: String,
    selectedAccountId: String,
    accounts: List<StudentAccount>,
    onBack: () -> Unit,
    onSelectAndInspect: (String) -> Unit,
    onCreateAccount: (String, String, String, String, String, String, String, Long, String, Boolean) -> Unit,
    onUpdateAccount: (String, String, String, String, String, String, String, String, Long, String) -> Unit,
    onDeleteAccount: (String, String) -> Unit,
    onAddSubject: (String, String, String, String, Long, Long, String) -> Unit,
    onAddTest: (String, String, String, Long, Long, Long, Long, Long, Double, String) -> Unit,
    onAddMaterial: (String, String, String, String, String, String) -> Unit,
    onAddFee: (String, Long, String, String) -> Unit,
    onAddNotice: (String, String, String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var search by remember { mutableStateOf("") }
    var editingAccount by remember { mutableStateOf<StudentAccount?>(null) }
    var showCreateAccount by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf<StudentAccount?>(null) }
    var activeRecordDialog by remember { mutableStateOf<String?>(null) } // SUBJECT, TEST, MATERIAL, FEE, NOTICE

    val filtered = remember(accounts, search) {
        val q = search.trim()
        if (q.isEmpty()) accounts
        else accounts.filter {
            it.fullName.contains(q, ignoreCase = true) ||
                it.email.contains(q, ignoreCase = true) ||
                it.rollNumber.contains(q, ignoreCase = true) ||
                it.batchName.contains(q, ignoreCase = true)
        }
    }

    val selectedAccount = accounts.firstOrNull { it.id == selectedAccountId }

    Column(modifier = modifier.fillMaxSize()) {
        // Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Admin Command", style = MaterialTheme.typography.titleLarge)
                Text(
                    if (isAdmin) "Verified • ${AdminConfig.ADMIN_EMAIL}" else "Restricted Area",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isAdmin) EmeraldMint else RoseCoral,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (isAdmin) {
                Button(
                    onClick = { showCreateAccount = true },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldMint, contentColor = ObsidianBg),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("admin_add_account_button")
                ) {
                    Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add")
                }
            }
        }

        if (!isAdmin) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                GlassCard(borderColor = RoseCoral.copy(alpha = 0.45f)) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = RoseCoral,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text("Admin Access Locked", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Only a verified Google Sign-In with ${AdminConfig.ADMIN_EMAIL} can add, edit, or delete account records. Firestore security rules enforce this check server-side.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(onClick = onBack) { Text("Return to Portal") }
                    }
                }
            }
            return
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Quick Add Records to Currently Selected Account
            item {
                GlassCard(borderColor = EmeraldMint.copy(alpha = 0.4f)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = EmeraldMint, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Quick Add to: ${selectedAccount?.fullName ?: "Active Account"}",
                                style = MaterialTheme.typography.titleSmall,
                                color = EmeraldMint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            QuickAddChip(Icons.Rounded.School, "Subject") { activeRecordDialog = "SUBJECT" }
                            QuickAddChip(Icons.Rounded.Add, "Test") { activeRecordDialog = "TEST" }
                            QuickAddChip(Icons.Rounded.FolderSpecial, "Material") { activeRecordDialog = "MATERIAL" }
                            QuickAddChip(Icons.Rounded.ReceiptLong, "Fee") { activeRecordDialog = "FEE" }
                            QuickAddChip(Icons.Rounded.Campaign, "Notice") { activeRecordDialog = "NOTICE" }
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search accounts by name, email, roll...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("admin_search_input")
                )
            }

            item {
                SectionHeader(
                    title = "All Accounts (${filtered.size})",
                    subtitle = "Tap eye to inspect • Edit or delete any account"
                )
            }

            items(filtered, key = { it.id }) { acct ->
                val isSelected = acct.id == selectedAccountId
                GlassCard(
                    borderColor = if (isSelected) EmeraldMint else MaterialTheme.colorScheme.outline
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = if (isSelected) EmeraldMint.copy(alpha = 0.2f) else MaterialTheme.colorScheme.primaryContainer,
                                shape = CircleShape,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        acct.initials,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isSelected) EmeraldMint else MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        acct.fullName,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (isSelected) StatusBadge("ACTIVE", EmeraldMint)
                                }
                                Text(
                                    acct.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "${acct.batchName} • ${acct.rollNumber} • ${acct.role}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IndigoPulse,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { onSelectAndInspect(acct.id) }) {
                                Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Inspect")
                            }
                            TextButton(onClick = { editingAccount = acct }) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, tint = AmberGold, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Edit", color = AmberGold)
                            }
                            if (acct.id != currentUserId) {
                                TextButton(onClick = { confirmDelete = acct }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = null, tint = RoseCoral, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Delete", color = RoseCoral)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateAccount) {
        AccountEditorDialog(
            title = "Add Student Account",
            existing = null,
            onDismiss = { showCreateAccount = false },
            onSave = { name, email, roll, batch, inst, phone, parent, target, role, seed ->
                onCreateAccount(name, email, roll, batch, inst, phone, parent, target, role, seed)
                showCreateAccount = false
            }
        )
    }

    editingAccount?.let { acct ->
        AccountEditorDialog(
            title = "Edit Account Info",
            existing = acct,
            onDismiss = { editingAccount = null },
            onSave = { name, email, roll, batch, inst, phone, parent, target, role, _ ->
                onUpdateAccount(acct.id, name, email, roll, batch, inst, phone, parent, target, role)
                editingAccount = null
            }
        )
    }

    confirmDelete?.let { acct ->
        AlertDialog(
            onDismissRequest = { confirmDelete = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text("Delete ${acct.fullName}?") },
            text = {
                Text("This permanently deletes this account and all of its subjects, tests, attendance, materials, fees, notices, and focus logs.")
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = null }) { Text("Cancel") }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteAccount(acct.id, acct.fullName)
                        confirmDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoseCoral, contentColor = ObsidianBg)
                ) {
                    Text("Delete Forever")
                }
            }
        )
    }

    when (activeRecordDialog) {
        "SUBJECT" -> QuickSubjectDialog(
            onDismiss = { activeRecordDialog = null },
            onSave = { n, c, f, r, a, t, col ->
                onAddSubject(n, c, f, r, a, t, col)
                activeRecordDialog = null
            }
        )
        "TEST" -> QuickTestDialog(
            onDismiss = { activeRecordDialog = null },
            onSave = { title, subj, date, obt, tot, avg, rank, totalStu, perc, rem ->
                onAddTest(title, subj, date, obt, tot, avg, rank, totalStu, perc, rem)
                activeRecordDialog = null
            }
        )
        "MATERIAL" -> QuickMaterialDialog(
            onDismiss = { activeRecordDialog = null },
            onSave = { title, subj, cat, size, by, sum ->
                onAddMaterial(title, subj, cat, size, by, sum)
                activeRecordDialog = null
            }
        )
        "FEE" -> QuickFeeDialog(
            onDismiss = { activeRecordDialog = null },
            onSave = { title, amt, due, status ->
                onAddFee(title, amt, due, status)
                activeRecordDialog = null
            }
        )
        "NOTICE" -> QuickNoticeDialog(
            onDismiss = { activeRecordDialog = null },
            onSave = { title, body, cat, pinned ->
                onAddNotice(title, body, cat, pinned)
                activeRecordDialog = null
            }
        )
    }
}

@Composable
private fun QuickAddChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, EmeraldMint.copy(alpha = 0.35f)),
        modifier = Modifier.height(48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = EmeraldMint, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("+ $label", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onBackground)
        }
    }
}

@Composable
private fun AccountEditorDialog(
    title: String,
    existing: StudentAccount?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, String, Long, String, Boolean) -> Unit
) {
    var name by remember { mutableStateOf(existing?.fullName ?: "") }
    var email by remember { mutableStateOf(existing?.email ?: "") }
    var roll by remember { mutableStateOf(existing?.rollNumber ?: "APX-2026-") }
    var batch by remember { mutableStateOf(existing?.batchName ?: "JEE Zenith A1") }
    var inst by remember { mutableStateOf(existing?.instituteName ?: "Apex Coaching Academy") }
    var phone by remember { mutableStateOf(existing?.phone ?: "") }
    var parent by remember { mutableStateOf(existing?.parentPhone ?: "") }
    var target by remember { mutableStateOf((existing?.targetAttendance ?: 75L).toString()) }
    var role by remember { mutableStateOf(existing?.role ?: "STUDENT") }
    var seedStarter by remember { mutableStateOf(existing == null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name*") }, singleLine = true)
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email*") }, singleLine = true)
                OutlinedTextField(value = roll, onValueChange = { roll = it }, label = { Text("Roll Number") }, singleLine = true)
                OutlinedTextField(value = batch, onValueChange = { batch = it }, label = { Text("Batch Name") }, singleLine = true)
                OutlinedTextField(value = inst, onValueChange = { inst = it }, label = { Text("Institute") }, singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true)
                OutlinedTextField(value = parent, onValueChange = { parent = it }, label = { Text("Parent Phone") }, singleLine = true)
                OutlinedTextField(value = target, onValueChange = { target = it.filter(Char::isDigit) }, label = { Text("Target Attendance %") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("STUDENT", "ADMIN").forEach { r ->
                        FilterChip(selected = role == r, onClick = { role = r }, label = { Text(r) })
                    }
                }
                if (existing == null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = seedStarter, onCheckedChange = { seedStarter = it })
                        Text("Seed sample subjects, tests & fees", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        confirmButton = {
            Button(
                onClick = {
                    val t = target.toLongOrNull()?.coerceIn(50L, 100L) ?: 75L
                    onSave(name, email, roll, batch, inst, phone, parent, t, role, seedStarter)
                },
                enabled = name.isNotBlank() && email.contains("@")
            ) { Text("Save") }
        }
    )
}

@Composable
private fun QuickSubjectDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, Long, Long, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("SUB-205") }
    var faculty by remember { mutableStateOf("") }
    var room by remember { mutableStateOf("Hall 201") }
    var attended by remember { mutableStateOf("10") }
    var total by remember { mutableStateOf("12") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = { Text("Add Subject") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Subject Name*") }, singleLine = true)
                OutlinedTextField(code, { code = it }, label = { Text("Code") }, singleLine = true)
                OutlinedTextField(faculty, { faculty = it }, label = { Text("Faculty") }, singleLine = true)
                OutlinedTextField(room, { room = it }, label = { Text("Room") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(attended, { attended = it.filter(Char::isDigit) }, label = { Text("Attended") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(total, { total = it.filter(Char::isDigit) }, label = { Text("Total") }, singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        confirmButton = {
            Button(
                onClick = { onSave(name, code, faculty, room, attended.toLongOrNull() ?: 0L, total.toLongOrNull() ?: 0L, "CYAN") },
                enabled = name.isNotBlank()
            ) { Text("Add") }
        }
    )
}

@Composable
private fun QuickTestDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, Long, Long, Long, Long, Long, Double, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("Physics") }
    var obtained by remember { mutableStateOf("82") }
    var total by remember { mutableStateOf("100") }
    var rank by remember { mutableStateOf("5") }
    var remarks by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = { Text("Add Test Score") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Exam Title*") }, singleLine = true)
                OutlinedTextField(subject, { subject = it }, label = { Text("Subject") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(obtained, { obtained = it.filter(Char::isDigit) }, label = { Text("Marks") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(total, { total = it.filter(Char::isDigit) }, label = { Text("Out of") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(rank, { rank = it.filter(Char::isDigit) }, label = { Text("Rank") }, singleLine = true)
                OutlinedTextField(remarks, { remarks = it }, label = { Text("Remarks") })
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        confirmButton = {
            Button(
                onClick = {
                    val tot = (total.toLongOrNull() ?: 100L).coerceAtLeast(1L)
                    val obt = (obtained.toLongOrNull() ?: 0L).coerceIn(0L, tot)
                    val r = (rank.toLongOrNull() ?: 1L).coerceAtLeast(1L)
                    val pct = ((100.0 - (r * 0.8))).coerceIn(10.0, 99.9)
                    onSave(title, subject, "Dec 30, 2026", obt, tot, (tot * 0.65).toLong(), r, 128L, pct, remarks)
                },
                enabled = title.isNotBlank()
            ) { Text("Add") }
        }
    )
}

@Composable
private fun QuickMaterialDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("Physics") }
    var cat by remember { mutableStateOf("NOTES") }
    var summary by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = { Text("Add Study Material") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Title*") }, singleLine = true)
                OutlinedTextField(subject, { subject = it }, label = { Text("Subject") }, singleLine = true)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("NOTES", "FORMULA", "DPP", "ANSWER_KEY").forEach { c ->
                        FilterChip(selected = cat == c, onClick = { cat = c }, label = { Text(c) })
                    }
                }
                OutlinedTextField(summary, { summary = it }, label = { Text("Key formulas / summary") })
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        confirmButton = {
            Button(
                onClick = { onSave(title, subject, cat, "2.0 MB", "Admin", summary) },
                enabled = title.isNotBlank()
            ) { Text("Publish") }
        }
    )
}

@Composable
private fun QuickFeeDialog(
    onDismiss: () -> Unit,
    onSave: (String, Long, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("10000") }
    var due by remember { mutableStateOf("Feb 15, 2027") }
    var status by remember { mutableStateOf("PENDING") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = { Text("Add Fee Installment") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Installment Title*") }, singleLine = true)
                OutlinedTextField(amount, { amount = it.filter(Char::isDigit) }, label = { Text("Amount (₹)") }, singleLine = true)
                OutlinedTextField(due, { due = it }, label = { Text("Due Date") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("PENDING", "PAID", "OVERDUE").forEach { s ->
                        FilterChip(selected = status == s, onClick = { status = s }, label = { Text(s) })
                    }
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        confirmButton = {
            Button(
                onClick = { onSave(title, amount.toLongOrNull() ?: 0L, due, status) },
                enabled = title.isNotBlank()
            ) { Text("Add") }
        }
    )
}

@Composable
private fun QuickNoticeDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, Boolean) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var cat by remember { mutableStateOf("EXAM") }
    var pinned by remember { mutableStateOf(true) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = { Text("Publish Notice") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Headline*") }, singleLine = true)
                OutlinedTextField(body, { body = it }, label = { Text("Details*") })
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("EXAM", "SCHEDULE", "FEES", "EVENT").forEach { c ->
                        FilterChip(selected = cat == c, onClick = { cat = c }, label = { Text(c) })
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = pinned, onCheckedChange = { pinned = it })
                    Text("Pin to top")
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        confirmButton = {
            Button(
                onClick = { onSave(title, body, cat, pinned) },
                enabled = title.isNotBlank() && body.isNotBlank()
            ) { Text("Post") }
        }
    )
}
