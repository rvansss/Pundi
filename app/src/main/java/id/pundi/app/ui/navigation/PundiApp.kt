package id.pundi.app.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import id.pundi.app.R
import kotlinx.coroutines.launch
import id.pundi.app.ui.components.showUndo
import id.pundi.app.ui.detail.DetailScreen
import id.pundi.app.ui.detail.UndoDeleteViewModel
import id.pundi.app.ui.edit.EditTransactionScreen
import id.pundi.app.ui.budget.BudgetEditScreen
import id.pundi.app.ui.budget.BudgetScreen
import id.pundi.app.ui.category.KelolaKategoriScreen
import id.pundi.app.ui.history.HistoryScreen
import id.pundi.app.ui.report.ReportScreen
import id.pundi.app.ui.home.HomeScreen
import id.pundi.app.ui.importer.ConfirmReceiptScreen
import id.pundi.app.ui.importer.ImportSettingsScreen
import id.pundi.app.ui.importer.InboxScreen
import id.pundi.app.ui.importer.UnreadableReceiptScreen
import id.pundi.app.ui.importer.ReadingReceiptScreen
import id.pundi.app.ui.importer.SavedReceiptScreen
import id.pundi.app.ui.importer.SavedReceiptViewModel
import id.pundi.app.ui.quickadd.QuickAddScreen

@Composable
fun PundiApp(navController: NavHostController = rememberNavController()) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val showBottomBar = PundiTab.entries.any { tab -> destination?.hierarchy?.any { it.route == tab.route } == true }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val savedMessage = stringResource(R.string.quickadd_tersimpan)
    val failedMessage = stringResource(R.string.quickadd_gagal)
    val editSavedMessage = stringResource(R.string.edit_tersimpan)
    val editFailedMessage = stringResource(R.string.edit_gagal)
    val deletedMessage = stringResource(R.string.detail_dihapus)
    val undoLabel = stringResource(R.string.detail_urungkan)
    val deleteFailedMessage = stringResource(R.string.detail_hapus_gagal)
    val budgetSavedMessage = stringResource(R.string.budget_edit_tersimpan)
    val undoViewModel: UndoDeleteViewModel = hiltViewModel()

    // Bagikan → Pundi (ShareReceiverActivity) menitipkan teks ke PendingShare; buka Membaca Bukti bila belum di sana.
    val shareEntry: ShareEntryViewModel = hiltViewModel()
    val hasPendingShare by shareEntry.hasPendingShare.collectAsStateWithLifecycle(initialValue = false)
    LaunchedEffect(hasPendingShare) {
        if (hasPendingShare && navController.currentDestination?.route != PundiRoute.MEMBACA_BUKTI) {
            navController.navigate(PundiRoute.MEMBACA_BUKTI) { launchSingleTop = true }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = { if (showBottomBar) PundiBottomBar(navController) },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = PundiTab.Beranda.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            PundiTab.entries.forEach { tab ->
                composable(tab.route) {
                    when (tab) {
                        PundiTab.Riwayat -> HistoryScreen(
                            onTransactionClick = { navController.navigate(PundiRoute.detail(it)) },
                            onAddTransaction = { navController.navigate(PundiRoute.CATAT) },
                        )
                        PundiTab.Anggaran -> BudgetScreen(onAturAnggaran = { navController.navigate(PundiRoute.ATUR_ANGGARAN) })
                        PundiTab.Beranda -> HomeScreen(
                            onCatat = { navController.navigate(PundiRoute.CATAT) },
                            onAnggaran = { navController.navigateToTab(PundiTab.Anggaran) },
                            onLaporan = { navController.navigateToTab(PundiTab.Laporan) },
                            onLihatSemua = { navController.navigateToTab(PundiTab.Riwayat) },
                            onAturAnggaran = { navController.navigate(PundiRoute.ATUR_ANGGARAN) },
                            onTransactionClick = { navController.navigate(PundiRoute.detail(it)) },
                        )
                        PundiTab.Laporan -> ReportScreen()
                    }
                }
            }
            composable(PundiRoute.DETAIL, arguments = listOf(navArgument("id") { type = NavType.StringType })) {
                DetailScreen(
                    onBack = { navController.popBackStack() },
                    onEdit = { navController.navigate(PundiRoute.edit(it)) },
                    onDeleted = { id ->
                        navController.popBackStack()
                        scope.launch {
                            if (snackbarHostState.showUndo(deletedMessage, undoLabel)) undoViewModel.undo(id)
                        }
                    },
                    onDeleteFailed = { scope.launch { snackbarHostState.showSnackbar(deleteFailedMessage) } },
                )
            }
            composable(PundiRoute.EDIT, arguments = listOf(navArgument("id") { type = NavType.StringType })) {
                EditTransactionScreen(
                    onClose = { navController.popBackStack() },
                    onSaved = {
                        navController.popBackStack()
                        scope.launch { snackbarHostState.showSnackbar(editSavedMessage) }
                    },
                    onSaveFailed = { scope.launch { snackbarHostState.showSnackbar(editFailedMessage) } },
                )
            }
            composable(PundiRoute.ATUR_ANGGARAN) {
                BudgetEditScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = {
                        navController.popBackStack()
                        scope.launch { snackbarHostState.showSnackbar(budgetSavedMessage) }
                    },
                    onMessage = { scope.launch { snackbarHostState.showSnackbar(it) } },
                )
            }
            composable(PundiRoute.KELOLA_KATEGORI) {
                KelolaKategoriScreen(
                    onBack = { navController.popBackStack() },
                    onMessage = { scope.launch { snackbarHostState.showSnackbar(it) } },
                )
            }
            composable(PundiRoute.MEMBACA_BUKTI) {
                ReadingReceiptScreen(
                    onClose = { navController.popBackStack() },
                    onSelesai = {
                        navController.navigate(PundiRoute.KONFIRMASI_IMPOR) {
                            popUpTo(PundiRoute.MEMBACA_BUKTI) { inclusive = true }
                        }
                    },
                    onTersimpanOtomatis = { id ->
                        navController.navigate(PundiRoute.berhasilImpor(id)) {
                            popUpTo(PundiRoute.MEMBACA_BUKTI) { inclusive = true }
                        }
                    },
                    onTidakTerbaca = {
                        navController.navigate(PundiRoute.TIDAK_TERBACA) { popUpTo(PundiRoute.MEMBACA_BUKTI) { inclusive = true } }
                    },
                )
            }
            composable(PundiRoute.TIDAK_TERBACA) {
                UnreadableReceiptScreen(
                    onClose = { navController.popBackStack() },
                    onIsiManual = { navController.navigate(PundiRoute.CATAT) { popUpTo(PundiRoute.TIDAK_TERBACA) { inclusive = true } } },
                    onGambarBaru = { navController.navigate(PundiRoute.MEMBACA_BUKTI) { popUpTo(PundiRoute.TIDAK_TERBACA) { inclusive = true } } },
                )
            }
            composable(PundiRoute.KONFIRMASI_IMPOR) {
                ConfirmReceiptScreen(
                    onClose = { navController.popBackStack() },
                    onSaved = { id ->
                        navController.navigate(PundiRoute.berhasilImpor(id)) {
                            popUpTo(PundiRoute.KONFIRMASI_IMPOR) { inclusive = true }
                        }
                    },
                    onSaveFailed = { scope.launch { snackbarHostState.showSnackbar(failedMessage) } },
                )
            }
            composable(
                PundiRoute.BERHASIL_IMPOR,
                arguments = listOf(navArgument(SavedReceiptViewModel.ID_ARG) { type = NavType.StringType }),
            ) {
                SavedReceiptScreen(
                    onBeranda = { navController.navigateToTab(PundiTab.Beranda) },
                    onKotakMasuk = {
                        navController.navigate(PundiRoute.KOTAK_MASUK) { popUpTo(PundiRoute.BERHASIL_IMPOR) { inclusive = true } }
                    },
                )
            }
            composable(PundiRoute.IMPOR_OTOMATIS) {
                ImportSettingsScreen(onBack = { navController.popBackStack() })
            }
            composable(PundiRoute.KOTAK_MASUK) {
                InboxScreen(onBack = { navController.popBackStack() })
            }
            composable(PundiRoute.CATAT) {
                QuickAddScreen(
                    onClose = { navController.popBackStack() },
                    onSaved = {
                        navController.popBackStack()
                        scope.launch { snackbarHostState.showSnackbar(savedMessage) }
                    },
                    onSaveFailed = { scope.launch { snackbarHostState.showSnackbar(failedMessage) } },
                )
            }
        }
    }
}

private fun NavHostController.navigateToTab(tab: PundiTab) {
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
private fun PundiBottomBar(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination

    NavigationBar {
        PundiTab.entries.forEachIndexed { index, tab ->
            if (index == PundiTab.entries.size / 2) {
                CatatButton(onClick = { navController.navigate(PundiRoute.CATAT) })
            }
            NavigationBarItem(
                selected = destination?.hierarchy?.any { it.route == tab.route } == true,
                onClick = { navController.navigateToTab(tab) },
                icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                label = { Text(stringResource(tab.label)) },
            )
        }
    }
}

@Composable
private fun RowScope.CatatButton(onClick: () -> Unit) {
    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
        FilledIconButton(onClick = onClick) {
            Icon(painterResource(R.drawable.ic_nav_catat), contentDescription = stringResource(R.string.nav_catat))
        }
    }
}

