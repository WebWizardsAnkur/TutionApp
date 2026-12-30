package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FolderSpecial
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AdminConfig
import com.example.data.ClassProRepository
import com.example.data.StudentAccount
import com.example.data.UiState
import com.example.ui.AdminScreen
import com.example.ui.AuthScreen
import com.example.ui.ClassProViewModel
import com.example.ui.ClassesScreen
import com.example.ui.DashboardScreen
import com.example.ui.HubScreen
import com.example.ui.LoadingPane
import com.example.ui.TestsScreen
import com.example.ui.VaultScreen
import com.example.ui.signOutUser
import com.example.ui.theme.ClassProDarkTheme
import com.example.ui.theme.EmeraldMint
import com.example.ui.theme.ObsidianBg
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppRoot()
        }
    }
}

private data class NavTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val NAV_TABS = listOf(
    NavTab("Home", Icons.Rounded.Home, Icons.Outlined.Home),
    NavTab("Classes", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth),
    NavTab("Tests", Icons.Rounded.Insights, Icons.Outlined.Insights),
    NavTab("Vault", Icons.Rounded.FolderSpecial, Icons.Outlined.FolderSpecial),
    NavTab("Hub", Icons.Rounded.GridView, Icons.Outlined.GridView),
)

@Composable
private fun AppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        ClassProDarkTheme(accentKey = "CYAN") {
            AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
        }
    } else {
        val uid = user.uid
        val email = user.email ?: ""
        val isAdmin = user.isEmailVerified && AdminConfig.isAdminEmail(email)
        key(uid) {
            ClassProPortalHost(
                currentUserId = uid,
                currentUserEmail = email,
                isAdmin = isAdmin
            )
        }
    }
}

@Composable
private fun ClassProPortalHost(
    currentUserId: String,
    currentUserEmail: String,
    isAdmin: Boolean
) {
    val vm: ClassProViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                ClassProViewModel(
                    repository = ClassProRepository(db),
                    currentUserId = currentUserId,
                    currentUserEmail = currentUserEmail,
                    isAdmin = isAdmin
                )
            }
        }
    )

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val selectedAccountId by vm.selectedAccountId.collectAsStateWithLifecycle()
    val bootstrapError by vm.bootstrapError.collectAsStateWithLifecycle()
    val accountsState by vm.accountsState.collectAsStateWithLifecycle()
    val subjectsState by vm.subjectsState.collectAsStateWithLifecycle()
    val lecturesState by vm.lecturesState.collectAsStateWithLifecycle()
    val attendanceState by vm.attendanceState.collectAsStateWithLifecycle()
    val testsState by vm.testsState.collectAsStateWithLifecycle()
    val materialsState by vm.materialsState.collectAsStateWithLifecycle()
    val feesState by vm.feesState.collectAsStateWithLifecycle()
    val noticesState by vm.noticesState.collectAsStateWithLifecycle()
    val focusState by vm.focusState.collectAsStateWithLifecycle()

    val timerDuration by vm.timerDurationSeconds.collectAsStateWithLifecycle()
    val timerRemaining by vm.timerRemainingSeconds.collectAsStateWithLifecycle()
    val timerRunning by vm.timerRunning.collectAsStateWithLifecycle()
    val timerMode by vm.timerModeLabel.collectAsStateWithLifecycle()
    val timerSubject by vm.timerSubject.collectAsStateWithLifecycle()

    var currentTab by remember { mutableIntStateOf(0) }
    var classesSubTab by remember { mutableIntStateOf(0) }
    var hubSubTab by remember { mutableIntStateOf(0) }
    var showAdminScreen by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        vm.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val accounts = (accountsState as? UiState.Success)?.data ?: emptyList()
    val activeAccount: StudentAccount? = accounts.firstOrNull { it.id == selectedAccountId }
        ?: accounts.firstOrNull { it.id == currentUserId }
    val subjects = (subjectsState as? UiState.Success)?.data ?: emptyList()
    val lectures = (lecturesState as? UiState.Success)?.data ?: emptyList()
    val logs = (attendanceState as? UiState.Success)?.data ?: emptyList()
    val tests = (testsState as? UiState.Success)?.data ?: emptyList()
    val materials = (materialsState as? UiState.Success)?.data ?: emptyList()
    val fees = (feesState as? UiState.Success)?.data ?: emptyList()
    val notices = (noticesState as? UiState.Success)?.data ?: emptyList()
    val focusSessions = (focusState as? UiState.Success)?.data ?: emptyList()
    val unreadNotices = notices.count { !it.read }
    val accentKey = activeAccount?.accentKey ?: "CYAN"

    ClassProDarkTheme(accentKey = accentKey) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = ObsidianBg,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    if (!showAdminScreen) {
                        Surface(
                            color = ObsidianBg,
                            tonalElevation = 0.dp,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "ClassPro Dark",
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = if (isAdmin) "Admin Mode • ${accounts.size} accounts" else (activeAccount?.batchName ?: "Student Portal"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isAdmin) EmeraldMint else MaterialTheme.colorScheme.primary
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isAdmin) {
                                        Surface(
                                            onClick = { showAdminScreen = true },
                                            color = EmeraldMint.copy(alpha = 0.14f),
                                            shape = RoundedCornerShape(50),
                                            border = BorderStroke(1.dp, EmeraldMint.copy(alpha = 0.5f)),
                                            modifier = Modifier.testTag("topbar_admin_button")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    Icons.Rounded.AdminPanelSettings,
                                                    contentDescription = "Open admin panel",
                                                    tint = EmeraldMint,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    "Admin",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = EmeraldMint
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(4.dp))
                                    }
                                    IconButton(
                                        onClick = {
                                            showAdminScreen = false
                                            currentTab = 4
                                            hubSubTab = 1
                                        },
                                        modifier = Modifier.testTag("topbar_notices_button")
                                    ) {
                                        BadgedBox(
                                            badge = {
                                                if (unreadNotices > 0) {
                                                    Badge { Text("$unreadNotices") }
                                                }
                                            }
                                        ) {
                                            Icon(
                                                Icons.Rounded.Notifications,
                                                contentDescription = "Notifications",
                                                tint = MaterialTheme.colorScheme.onBackground
                                            )
                                        }
                                    }
                                    Surface(
                                        onClick = {
                                            showAdminScreen = false
                                            currentTab = 4
                                            hubSubTab = 3
                                        },
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                        modifier = Modifier
                                            .size(48.dp)
                                            .padding(4.dp)
                                            .testTag("topbar_profile_button")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                activeAccount?.initials ?: "ST",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                bottomBar = {
                    if (!useRail && !showAdminScreen) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            tonalElevation = 4.dp
                        ) {
                            NAV_TABS.forEachIndexed { idx, tab ->
                                val selected = currentTab == idx
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = idx },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${tab.label.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail && !showAdminScreen) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                            Spacer(Modifier.weight(1f))
                            NAV_TABS.forEachIndexed { idx, tab ->
                                val selected = currentTab == idx
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = idx },
                                    icon = {
                                        Icon(
                                            if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) }
                                )
                            }
                            Spacer(Modifier.weight(1f))
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        if (bootstrapError != null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Could not initialize profile", style = MaterialTheme.typography.titleMedium)
                                Text(bootstrapError ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                                TextButton(onClick = { vm.retryBootstrap() }) { Text("Retry") }
                            }
                        } else if (showAdminScreen) {
                            AdminScreen(
                                isAdmin = isAdmin,
                                currentUserId = currentUserId,
                                selectedAccountId = selectedAccountId,
                                accounts = accounts,
                                onBack = { showAdminScreen = false },
                                onSelectAndInspect = { id ->
                                    vm.selectAccount(id)
                                    showAdminScreen = false
                                    currentTab = 0
                                },
                                onCreateAccount = vm::adminCreateAccount,
                                onUpdateAccount = vm::adminUpdateAccount,
                                onDeleteAccount = vm::adminDeleteAccount,
                                onAddSubject = vm::adminAddSubject,
                                onAddTest = vm::adminAddTestScore,
                                onAddMaterial = vm::adminAddMaterial,
                                onAddFee = vm::adminAddFee,
                                onAddNotice = vm::adminAddNotice
                            )
                        } else if (accountsState is UiState.Loading && accounts.isEmpty()) {
                            LoadingPane("Loading your ClassPro Dark portal...")
                        } else {
                            when (currentTab) {
                                0 -> DashboardScreen(
                                    activeAccount = activeAccount,
                                    isAdmin = isAdmin,
                                    isInspectingOther = isAdmin && selectedAccountId != currentUserId,
                                    subjects = subjects,
                                    lectures = lectures,
                                    tests = tests,
                                    fees = fees,
                                    notices = notices,
                                    onOpenBunkCalc = { currentTab = 1; classesSubTab = 2 },
                                    onOpenFocus = { currentTab = 4; hubSubTab = 2 },
                                    onOpenNotices = { currentTab = 4; hubSubTab = 1 },
                                    onOpenFees = { currentTab = 4; hubSubTab = 0 },
                                    onOpenTests = { currentTab = 2 },
                                    onOpenClasses = { currentTab = 1; classesSubTab = 0 },
                                    onOpenAdmin = { showAdminScreen = true },
                                    onResetToSelf = { vm.selectAccount(currentUserId) }
                                )
                                1 -> ClassesScreen(
                                    initialSubTab = classesSubTab,
                                    targetAttendance = (activeAccount?.targetAttendance ?: 75L).toInt(),
                                    isAdmin = isAdmin,
                                    subjects = subjects,
                                    lectures = lectures,
                                    attendanceLogs = logs,
                                    onSubTabChanged = { classesSubTab = it },
                                    onMarkAttendance = vm::markAttendance,
                                    onTargetChanged = vm::setTargetAttendance,
                                    onAdminDeleteSubDoc = vm::adminDeleteSubDoc
                                )
                                2 -> TestsScreen(
                                    tests = tests,
                                    isAdmin = isAdmin,
                                    onDeleteTest = { id, title -> vm.adminDeleteSubDoc("tests", id, title) }
                                )
                                3 -> VaultScreen(
                                    materials = materials,
                                    isAdmin = isAdmin,
                                    onToggleBookmark = vm::toggleMaterialBookmark,
                                    onToggleDownloaded = vm::toggleMaterialDownloaded,
                                    onToggleReviewed = { mat -> vm.toggleMaterialReviewed(mat, activeAccount?.xpPoints ?: 0L) },
                                    onDeleteMaterial = { id, title -> vm.adminDeleteSubDoc("materials", id, title) }
                                )
                                4 -> HubScreen(
                                    subTab = hubSubTab,
                                    activeAccount = activeAccount,
                                    isAdmin = isAdmin,
                                    fees = fees,
                                    notices = notices,
                                    focusSessions = focusSessions,
                                    timerDurationSeconds = timerDuration,
                                    timerRemainingSeconds = timerRemaining,
                                    timerRunning = timerRunning,
                                    timerModeLabel = timerMode,
                                    timerSubject = timerSubject,
                                    onSubTabChanged = { hubSubTab = it },
                                    onMarkNoticeRead = vm::markNoticeRead,
                                    onMarkAllNoticesRead = { vm.markAllNoticesRead(notices) },
                                    onSelectTimerMode = vm::selectTimerMode,
                                    onSelectTimerSubject = vm::selectTimerSubject,
                                    onToggleTimer = { vm.toggleTimer(activeAccount?.xpPoints ?: 0L) },
                                    onResetTimer = vm::resetTimer,
                                    onCompleteTimerEarly = { vm.completeFocusSession(activeAccount?.xpPoints ?: 0L) },
                                    onSelectAccent = vm::setAccentTheme,
                                    onAdminMarkFeePaid = vm::adminMarkFeePaid,
                                    onAdminDeleteSubDoc = vm::adminDeleteSubDoc,
                                    onOpenAdmin = { showAdminScreen = true },
                                    onSignOut = {
                                        signOutUser(credentialManager, scope)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
