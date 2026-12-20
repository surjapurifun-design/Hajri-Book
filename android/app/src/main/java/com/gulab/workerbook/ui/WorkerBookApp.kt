package com.gulab.workerbook.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gulab.workerbook.data.MAX_WORKERS
import com.gulab.workerbook.ui.screens.DailyHajriScreen
import com.gulab.workerbook.ui.screens.HisabScreen
import com.gulab.workerbook.ui.screens.WorkersScreen
import com.gulab.workerbook.ui.theme.NavyPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerBookApp(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    vm: WorkerBookViewModel = viewModel()
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        vm.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyPrimary,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                title = {
                    Column {
                        Text(
                            text = "Gulab Worker Book",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 20.sp
                        )
                        Text(
                            text = "Offline Hajri & Hisab",
                            fontSize = 11.sp,
                            color = Color(0xFFDBEAFE)
                        )
                    }
                },
                actions = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(end = 6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
                        ) {
                            Text(
                                text = "${state.data.workers.size}/$MAX_WORKERS\nMazdoor",
                                fontSize = 10.sp,
                                lineHeight = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        IconButton(onClick = onToggleTheme) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = "Toggle theme",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp
            ) {
                NavigationBarItem(
                    selected = state.activeTab == AppTab.DAILY,
                    onClick = { vm.selectTab(AppTab.DAILY) },
                    icon = { Icon(Icons.Rounded.Assignment, contentDescription = "Daily Hajri") },
                    label = { Text("Daily Hajri", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                )
                NavigationBarItem(
                    selected = state.activeTab == AppTab.WORKERS,
                    onClick = { vm.selectTab(AppTab.WORKERS) },
                    icon = { Icon(Icons.Rounded.Group, contentDescription = "Rate & Mazdoor") },
                    label = { Text("Rate & Mazdoor", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                )
                NavigationBarItem(
                    selected = state.activeTab == AppTab.HISAB,
                    onClick = {
                        vm.ensureValidMonthFilter()
                        vm.selectTab(AppTab.HISAB)
                    },
                    icon = { Icon(Icons.Rounded.ReceiptLong, contentDescription = "Hisab & PDF") },
                    label = { Text("Hisab & PDF", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                )
            }
        }
    ) { innerPadding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            when (state.activeTab) {
                AppTab.DAILY -> DailyHajriScreen(
                    data = state.data,
                    selectedDate = state.selectedDate,
                    onShiftDate = vm::shiftDate,
                    onSetDate = vm::setDate,
                    onStepHajri = vm::stepHajri,
                    onSetHajri = vm::setHajri,
                    onSetAdvance = vm::setAdvance,
                    onSetNote = vm::setNote,
                    onAddWorkerClick = { vm.selectTab(AppTab.WORKERS) },
                    modifier = Modifier.padding(innerPadding)
                )

                AppTab.WORKERS -> WorkersScreen(
                    workers = state.data.workers,
                    remainingSlots = state.remainingSlots,
                    editingWorker = state.editingWorker,
                    onSaveWorker = vm::saveWorker,
                    onEditWorker = vm::startEditingWorker,
                    onCancelEdit = vm::cancelEditingWorker,
                    onDeleteWorker = vm::deleteWorker,
                    modifier = Modifier.padding(innerPadding)
                )

                AppTab.HISAB -> HisabScreen(
                    data = state.data,
                    selectedMonth = state.selectedMonth,
                    availableMonths = state.availableMonths,
                    isGeneratingPdf = state.isGeneratingPdf,
                    onSelectMonth = vm::setMonthFilter,
                    onDownloadMonthlyPdf = { vm.exportMonthlyPdf(shareInsteadOfDownload = false) },
                    onShareMonthlyPdf = { vm.exportMonthlyPdf(shareInsteadOfDownload = true) },
                    onShareMonthlyWhatsApp = vm::shareMonthlyWhatsAppText,
                    onDownloadWorkerPdf = { worker -> vm.exportWorkerPdf(worker, shareInsteadOfDownload = false) },
                    onShareWorkerPdf = { worker -> vm.exportWorkerPdf(worker, shareInsteadOfDownload = true) },
                    onShareWorkerWhatsApp = vm::shareWorkerWhatsAppText,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}
