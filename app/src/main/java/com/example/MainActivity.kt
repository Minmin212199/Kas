package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.RecapPeriod
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.ui.AppTab
import com.example.ui.KasTokoViewModel
import com.example.ui.components.AddEditTransactionSheet
import com.example.ui.components.PinVerificationDialog
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LedgerScreen
import com.example.ui.screens.RecapScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.KasTokoTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KasTokoTheme {
                KasTokoApp()
            }
        }
    }
}

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

@Composable
fun KasTokoApp(viewModel: KasTokoViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppTab.HOME.route
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showTransactionSheet by remember { mutableStateOf(false) }
    var sheetInitialType by remember { mutableStateOf(TransactionType.PENDAPATAN) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }

    var pendingProtectedAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    fun navigateToTab(tab: AppTab) {
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun runWithOptionalPin(action: () -> Unit) {
        val pin = state.shopSettings.ownerPin
        if (pin.isEmpty()) {
            action()
        } else {
            pendingProtectedAction = action
        }
    }

    fun openAddSheet(type: TransactionType) {
        editingTransaction = null
        sheetInitialType = type
        showTransactionSheet = true
    }

    fun openEditSheet(tx: TransactionEntity) {
        runWithOptionalPin {
            editingTransaction = tx
            sheetInitialType = tx.transactionType
            showTransactionSheet = true
        }
    }

    val destinations = remember {
        listOf(
            NavDestination(AppTab.HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home),
            NavDestination(AppTab.RECAP, R.string.nav_recap, Icons.Rounded.Assessment, Icons.Outlined.Assessment),
            NavDestination(AppTab.LEDGER, R.string.nav_ledger, Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong),
            NavDestination(AppTab.SETTINGS, R.string.nav_settings, Icons.Rounded.Groups, Icons.Outlined.Groups),
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                if (currentRoute != AppTab.SETTINGS.route) {
                    ExtendedFloatingActionButton(
                        onClick = { openAddSheet(TransactionType.PENDAPATAN) },
                        icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                        text = { Text(stringResource(R.string.action_add_transaction)) },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White,
                        modifier = Modifier.testTag("fab_add_transaction"),
                    )
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp,
                    ) {
                        destinations.forEach { dest ->
                            val selected = currentRoute == dest.tab.route
                            val label = stringResource(dest.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label,
                                    )
                                },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${dest.tab.route}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        destinations.forEach { dest ->
                            val selected = currentRoute == dest.tab.route
                            val label = stringResource(dest.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label,
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("nav_rail_${dest.tab.route}"),
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = AppTab.HOME.route,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp),
                    ) {
                        composable(AppTab.HOME.route) {
                            HomeScreen(
                                state = state,
                                onQuickAdd = { type -> openAddSheet(type) },
                                onTransactionClick = { tx -> openEditSheet(tx) },
                                onSeeAllLedger = { navigateToTab(AppTab.LEDGER) },
                                onOpenRecap = { navigateToTab(AppTab.RECAP) },
                                onOpenTeamSettings = { navigateToTab(AppTab.SETTINGS) },
                                onShareToday = {
                                    viewModel.selectRecapPeriod(RecapPeriod.HARIAN)
                                    viewModel.shareRecapText(context)
                                },
                            )
                        }

                        composable(AppTab.RECAP.route) {
                            RecapScreen(
                                state = state,
                                onSelectPeriod = { viewModel.selectRecapPeriod(it) },
                                onShiftPeriod = { viewModel.shiftPeriod(it) },
                                onResetPeriod = { viewModel.resetPeriod() },
                                onShareText = { viewModel.shareRecapText(context) },
                                onShareCsv = { viewModel.shareCsvReport(context, onlyCurrentRecap = true) },
                                onTransactionClick = { tx -> openEditSheet(tx) },
                            )
                        }

                        composable(AppTab.LEDGER.route) {
                            LedgerScreen(
                                state = state,
                                onSearchChange = { viewModel.updateLedgerSearch(it) },
                                onTypeFilterChange = { viewModel.updateLedgerTypeFilter(it) },
                                onRoleFilterChange = { viewModel.updateLedgerRoleFilter(it) },
                                onTransactionClick = { tx -> openEditSheet(tx) },
                                onAddNew = { openAddSheet(TransactionType.PENDAPATAN) },
                            )
                        }

                        composable(AppTab.SETTINGS.route) {
                            SettingsScreen(
                                state = state,
                                onUpdateShopName = { viewModel.updateShopName(it) },
                                onSelectActiveRecorder = { name, role ->
                                    viewModel.setActiveRecorder(name, role)
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Pencatat aktif diganti ke $name (${role.label})")
                                    }
                                },
                                onAddStaffMember = { name, role ->
                                    viewModel.addStaffMember(name, role)
                                    scope.launch {
                                        snackbarHostState.showSnackbar("$name ditambahkan ke tim toko")
                                    }
                                },
                                onDeleteStaffMember = { id -> viewModel.deleteStaffMember(id) },
                                onUpdateOwnerPin = { pin ->
                                    viewModel.updateOwnerPin(pin)
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            if (pin.isEmpty()) "PIN pengaman dinonaktifkan" else "PIN pengaman berhasil diperbarui",
                                        )
                                    }
                                },
                                onExportAllCsv = { viewModel.shareCsvReport(context, onlyCurrentRecap = false) },
                                onRequestProtectedAction = { action -> runWithOptionalPin(action) },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showTransactionSheet) {
        AddEditTransactionSheet(
            editingTransaction = editingTransaction,
            initialType = sheetInitialType,
            activeRecorderName = state.shopSettings.activeRecorderName,
            activeRecorderRole = state.shopSettings.activeRecorderRole,
            staffMembers = state.staffMembers,
            onDismiss = {
                showTransactionSheet = false
                editingTransaction = null
            },
            onSave = { tx ->
                viewModel.saveTransaction(tx)
                showTransactionSheet = false
                val wasEdit = editingTransaction != null
                editingTransaction = null
                scope.launch {
                    snackbarHostState.showSnackbar(
                        if (wasEdit) "Catatan berhasil diperbarui" else "Catatan berhasil disimpan offline",
                    )
                }
            },
            onDelete = { id ->
                viewModel.deleteTransaction(id)
                showTransactionSheet = false
                editingTransaction = null
                scope.launch {
                    snackbarHostState.showSnackbar("Catatan dihapus")
                }
            },
        )
    }

    val pendingAction = pendingProtectedAction
    if (pendingAction != null) {
        PinVerificationDialog(
            title = "Masukkan PIN Pemilik",
            subtitle = "Diperlukan untuk mengubah/menghapus catatan atau pengaturan toko.",
            expectedPin = state.shopSettings.ownerPin,
            onSuccess = {
                pendingProtectedAction = null
                pendingAction()
            },
            onDismiss = { pendingProtectedAction = null },
        )
    }
}
