package com.gulab.workerbook.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gulab.workerbook.BuildConfig
import com.gulab.workerbook.R
import com.gulab.workerbook.data.MAX_WORKERS
import com.gulab.workerbook.ui.components.AnimatedThemeBackdrop
import com.gulab.workerbook.ui.screens.DailyHajriScreen
import com.gulab.workerbook.ui.screens.HisabScreen
import com.gulab.workerbook.ui.screens.WorkersScreen
import com.gulab.workerbook.ui.theme.AppThemeStyle
import com.gulab.workerbook.ui.theme.GreenSoftBg
import com.gulab.workerbook.ui.theme.GreenSoftBorder
import com.gulab.workerbook.ui.theme.GreenSoftText
import com.gulab.workerbook.ui.theme.ThemeAnimation
import com.gulab.workerbook.util.ShareUtils
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerBookApp(
    currentTheme: AppThemeStyle,
    onSelectTheme: (AppThemeStyle) -> Unit,
    vm: WorkerBookViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val state by vm.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showAppInfoDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        vm.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val shareApp = {
        val message = "Sn Sharma Hajri Book — Offline Mazdoor Hajri, Advance, Hisab & PDF App " +
            "(Up to $MAX_WORKERS Workers).\nApne doston aur thekedaron ke saath share karein!"
        ShareUtils.shareWhatsAppText(context, message, "Sn Sharma Hajri Book Share karein")
    }

    if (showAppInfoDialog) {
        AlertDialog(
            onDismissRequest = { showAppInfoDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.app_logo),
                        contentDescription = "Sn Sharma Hajri Book icon",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Text("Sn Sharma Hajri Book", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            },
            text = {
                Text(
                    text = "Version ${BuildConfig.VERSION_NAME}\nUp to $MAX_WORKERS Workers • 5 Live Animated + 6 Classic Themes\n100% Offline Native Android App — aapka saara hajri aur hisab data surakshit tarike se phone mein save rehta hai (bina ads, bina internet).",
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showAppInfoDialog = false }) {
                    Text("OK", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.width(300.dp)
            ) {
                // Drawer header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(currentTheme.headerColor)
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.app_logo),
                            contentDescription = "Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Column {
                            Text(
                                text = "Sn Sharma Hajri Book",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${state.data.workers.size} / $MAX_WORKERS Mazdoor • Settings",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 11.sp
                            )
                        }
                    }
                    IconButton(onClick = { scope.launch { drawerState.close() } }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close menu", tint = Color.White)
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "LIVE ANIMATED THEMES (5)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    ThemePickerGrid(
                        themes = AppThemeStyle.animatedThemes,
                        currentTheme = currentTheme,
                        isAnimatedSection = true,
                        onSelectTheme = onSelectTheme
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "CLASSIC SOLID THEMES (6)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    ThemePickerGrid(
                        themes = AppThemeStyle.solidThemes,
                        currentTheme = currentTheme,
                        isAnimatedSection = false,
                        onSelectTheme = onSelectTheme
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                    // App Share option
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                scope.launch { drawerState.close() }
                                shareApp()
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = GreenSoftBg,
                        border = BorderStroke(1.dp, GreenSoftBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, tint = GreenSoftText)
                            Column {
                                Text("App Share Karein", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = GreenSoftText)
                                Text("Doston aur thekedaron ko bhejein", fontSize = 11.sp, color = GreenSoftText.copy(alpha = 0.85f))
                            }
                        }
                    }

                    // App Info option
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                scope.launch { drawerState.close() }
                                showAppInfoDialog = true
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text("App Info & Version", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                                Text("v${BuildConfig.VERSION_NAME} • Max $MAX_WORKERS Workers", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = currentTheme.headerColor,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White,
                        actionIconContentColor = Color.White
                    ),
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Rounded.Menu, contentDescription = "Open settings menu")
                        }
                    },
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(end = 4.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.app_logo),
                                contentDescription = "Sn Sharma Hajri Book logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Sn Sharma\nHajri Book",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 18.sp,
                                textAlign = TextAlign.Start,
                                maxLines = 2
                            )
                        }
                    },
                    actions = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(end = 8.dp)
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
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }

                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showAppInfoDialog = true },
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
                            ) {
                                Text(
                                    text = "App\nInfo",
                                    fontSize = 10.sp,
                                    lineHeight = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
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
                    tonalElevation = 2.dp
                ) {
                    val navColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    NavigationBarItem(
                        selected = state.activeTab == AppTab.DAILY,
                        onClick = { vm.selectTab(AppTab.DAILY) },
                        icon = { Icon(Icons.Rounded.Assignment, contentDescription = "Daily Hajri") },
                        label = { Text("Daily Hajri", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = navColors
                    )
                    NavigationBarItem(
                        selected = state.activeTab == AppTab.WORKERS,
                        onClick = { vm.selectTab(AppTab.WORKERS) },
                        icon = { Icon(Icons.Rounded.Group, contentDescription = "Rate & Mazdoor") },
                        label = { Text("Rate & Mazdoor", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = navColors
                    )
                    NavigationBarItem(
                        selected = state.activeTab == AppTab.HISAB,
                        onClick = {
                            vm.ensureValidMonthFilter()
                            vm.selectTab(AppTab.HISAB)
                        },
                        icon = { Icon(Icons.Rounded.ReceiptLong, contentDescription = "Hisab & PDF") },
                        label = { Text("Hisab & PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                        colors = navColors
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Live animated background ONLY behind content (header & bottom bar stay solid)
                if (currentTheme.animation != ThemeAnimation.NONE) {
                    AnimatedThemeBackdrop(
                        animation = currentTheme.animation,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                if (state.isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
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
                            onAddWorkerClick = { vm.selectTab(AppTab.WORKERS) }
                        )

                        AppTab.WORKERS -> WorkersScreen(
                            workers = state.data.workers,
                            remainingSlots = state.remainingSlots,
                            editingWorker = state.editingWorker,
                            onSaveWorker = vm::saveWorker,
                            onEditWorker = vm::startEditingWorker,
                            onCancelEdit = vm::cancelEditingWorker,
                            onDeleteWorker = vm::deleteWorker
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
                            onShareWorkerWhatsApp = vm::shareWorkerWhatsAppText
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemePickerGrid(
    themes: List<AppThemeStyle>,
    currentTheme: AppThemeStyle,
    isAnimatedSection: Boolean,
    onSelectTheme: (AppThemeStyle) -> Unit
) {
    val themeRows = themes.chunked(2)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        themeRows.forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                pair.forEach { style ->
                    val selected = style == currentTheme
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectTheme(style) },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(26.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .background(style.headerColor)
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .background(style.swatchBottom),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isAnimatedSection) {
                                        Text(
                                            text = "LIVE",
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.Black.copy(alpha = 0.65f)
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = style.displayName,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = style.subtitle,
                                        fontSize = 9.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (selected) {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(style.headerColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
