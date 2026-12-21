package com.gulab.workerbook.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gulab.workerbook.data.MONTH_FILTER_ALL
import com.gulab.workerbook.data.Worker
import com.gulab.workerbook.data.WorkerBookCalculations
import com.gulab.workerbook.data.WorkerBookData
import com.gulab.workerbook.ui.components.AnimatedOutlinedActionButton
import com.gulab.workerbook.ui.components.SummaryStatCard
import com.gulab.workerbook.ui.theme.AmberHighlight
import com.gulab.workerbook.ui.theme.GreenSoftBg
import com.gulab.workerbook.ui.theme.GreenSoftBorder
import com.gulab.workerbook.ui.theme.GreenSoftText
import com.gulab.workerbook.ui.theme.GreenSuccess
import com.gulab.workerbook.ui.theme.NavyPrimary
import com.gulab.workerbook.ui.theme.RedDanger
import com.gulab.workerbook.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HisabScreen(
    data: WorkerBookData,
    selectedMonth: String,
    availableMonths: List<String>,
    isGeneratingPdf: Boolean,
    onSelectMonth: (String) -> Unit,
    onDownloadMonthlyPdf: () -> Unit,
    onShareMonthlyPdf: () -> Unit,
    onShareMonthlyWhatsApp: () -> Unit,
    onDownloadWorkerPdf: (Worker) -> Unit,
    onShareWorkerPdf: (Worker) -> Unit,
    onShareWorkerWhatsApp: (Worker) -> Unit,
    modifier: Modifier = Modifier
) {
    var monthMenuExpanded by remember { mutableStateOf(false) }
    var detailWorker by remember { mutableStateOf<Worker?>(null) }

    val summary = remember(data, selectedMonth) {
        WorkerBookCalculations.calculateHisabSummary(data, selectedMonth)
    }
    val monthOptions = remember(availableMonths) {
        listOf(MONTH_FILTER_ALL) + availableMonths
    }
    val monthLabel = DateUtils.formatMonthLabel(selectedMonth)

    detailWorker?.let { worker ->
        WorkerAttendanceDetailDialog(
            data = data,
            worker = worker,
            monthFilter = selectedMonth,
            monthLabel = monthLabel,
            isGeneratingPdf = isGeneratingPdf,
            onDismiss = { detailWorker = null },
            onDownloadPdf = { onDownloadWorkerPdf(worker) },
            onSharePdf = { onShareWorkerPdf(worker) },
            onShareWhatsApp = { onShareWorkerWhatsApp(worker) }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Select Month card matching screenshot
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                tonalElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Select Month:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    ExposedDropdownMenuBox(
                        expanded = monthMenuExpanded,
                        onExpandedChange = { monthMenuExpanded = !monthMenuExpanded },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = monthLabel,
                            onValueChange = {},
                            readOnly = true,
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp),
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = monthMenuExpanded)
                            },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = monthMenuExpanded,
                            onDismissRequest = { monthMenuExpanded = false }
                        ) {
                            monthOptions.forEach { key ->
                                DropdownMenuItem(
                                    text = { Text(DateUtils.formatMonthLabel(key)) },
                                    onClick = {
                                        onSelectMonth(key)
                                        monthMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2x2 Summary Grid (properly fitted to screen width — zero overflow)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryStatCard(
                        label = "Month Total Hajri",
                        value = WorkerBookCalculations.formatHajri(summary.totalHajri),
                        valueColor = AmberHighlight,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatCard(
                        label = "Total Earned",
                        value = "₹${summary.totalEarned}",
                        valueColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryStatCard(
                        label = "Total Advance",
                        value = "₹${summary.totalAdvance}",
                        valueColor = RedDanger,
                        modifier = Modifier.weight(1f)
                    )
                    SummaryStatCard(
                        label = "Net Baki (बकाया)",
                        value = "₹${summary.netBaki}",
                        valueColor = if (summary.netBaki >= 0) MaterialTheme.colorScheme.primary else RedDanger,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // PDF & WhatsApp action bar
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AnimatedOutlinedActionButton(
                        onClick = onDownloadMonthlyPdf,
                        enabled = !isGeneratingPdf,
                        modifier = Modifier.weight(1f),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        borderColor = MaterialTheme.colorScheme.primary,
                        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 8.dp)
                    ) {
                        if (isGeneratingPdf) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(6.dp))
                        Text("PDF Download", fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }

                    AnimatedOutlinedActionButton(
                        onClick = onShareMonthlyPdf,
                        enabled = !isGeneratingPdf,
                        modifier = Modifier.weight(1f),
                        containerColor = GreenSuccess,
                        contentColor = Color.White,
                        borderColor = GreenSuccess,
                        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 8.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("PDF Share", fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }

                AnimatedOutlinedActionButton(
                    onClick = onShareMonthlyWhatsApp,
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = GreenSoftBg,
                    contentColor = GreenSoftText,
                    borderColor = GreenSoftBorder,
                    contentPadding = PaddingValues(vertical = 11.dp, horizontal = 12.dp)
                ) {
                    Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("WhatsApp par Text Hisab Bhejein", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Worker-by-Worker Hisab List Table matching screenshot
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                tonalElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Text(
                        text = "Worker-by-Worker Hisab List",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "हर मजदूर का अपना महीना हाजिरी व अलग हिसाब",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        Column(modifier = Modifier.width(610.dp)) {
                            // Table Header
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(vertical = 10.dp, horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("#", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(28.dp), color = MaterialTheme.colorScheme.onSurface)
                                Text("Worker Name", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(152.dp), color = MaterialTheme.colorScheme.onSurface)
                                Text("Rate", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(68.dp), color = MaterialTheme.colorScheme.onSurface)
                                Text("Total Hajri", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(82.dp), textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurface)
                                Text("Earned (कमाई)", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(105.dp), textAlign = TextAlign.End, color = MaterialTheme.colorScheme.onSurface)
                                Text("Advance", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(84.dp), textAlign = TextAlign.End, color = MaterialTheme.colorScheme.onSurface)
                                Text("Baki", fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.width(79.dp), textAlign = TextAlign.End, color = MaterialTheme.colorScheme.onSurface)
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                            if (summary.rows.isEmpty()) {
                                Text(
                                    text = "Abhi koi mazdoor add nahi hai.",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp)
                                )
                            } else {
                                summary.rows.forEachIndexed { idx, row ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 10.dp, horizontal = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${idx + 1}",
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.width(28.dp)
                                        )
                                        Column(
                                            modifier = Modifier.width(152.dp),
                                            verticalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Text(
                                                text = row.worker.name,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Surface(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .clickable { detailWorker = row.worker },
                                                shape = RoundedCornerShape(6.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Rounded.Assignment,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(12.dp),
                                                        tint = MaterialTheme.colorScheme.primary
                                                    )
                                                    Text(
                                                        text = "हाजिरी विवरण",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = "₹${row.worker.rate}",
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.width(68.dp)
                                        )
                                        Text(
                                            text = WorkerBookCalculations.formatHajri(row.totalHajri),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.primary,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.width(82.dp)
                                        )
                                        Text(
                                            text = "₹${row.totalEarned}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.width(105.dp)
                                        )
                                        Text(
                                            text = "₹${row.totalAdvance}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = RedDanger,
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.width(84.dp)
                                        )
                                        Text(
                                            text = "₹${row.netBaki}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (row.netBaki >= 0) MaterialTheme.colorScheme.primary else RedDanger,
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.width(79.dp)
                                        )
                                    }
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                                }

                                // Grand Total row matching screenshot: Total (सभी का कुल योग):
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .padding(vertical = 12.dp, horizontal = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Total (सभी का कुल योग):",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.width(248.dp)
                                    )
                                    Text(
                                        text = WorkerBookCalculations.formatHajri(summary.totalHajri),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.width(82.dp)
                                    )
                                    Text(
                                        text = "₹${summary.totalEarned}",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.width(105.dp)
                                    )
                                    Text(
                                        text = "₹${summary.totalAdvance}",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        color = RedDanger,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.width(84.dp)
                                    )
                                    Text(
                                        text = "₹${summary.netBaki}",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        color = if (summary.netBaki >= 0) GreenSuccess else RedDanger,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.width(79.dp)
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "← Table ko left/right swipe karke Advance aur Baki dekhein →",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    )
                }
            }
        }

        item { Spacer(Modifier.height(10.dp)) }
    }
}

@Composable
private fun WorkerAttendanceDetailDialog(
    data: WorkerBookData,
    worker: Worker,
    monthFilter: String,
    monthLabel: String,
    isGeneratingPdf: Boolean,
    onDismiss: () -> Unit,
    onDownloadPdf: () -> Unit,
    onSharePdf: () -> Unit,
    onShareWhatsApp: () -> Unit
) {
    val summary = remember(data, worker, monthFilter) {
        WorkerBookCalculations.calculateWorkerPeriodSummary(data, worker, monthFilter)
    }
    val entries = remember(data, worker, monthFilter) {
        WorkerBookCalculations.getWorkerDailyEntries(data, worker, monthFilter)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NavyPrimary)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${worker.name} — हाजिरी विवरण",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Rate: ₹${worker.rate}/hajri • $monthLabel",
                            color = Color(0xFFDBEAFE),
                            fontSize = 11.sp
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                // Summary bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Hajri", fontSize = 10.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text(WorkerBookCalculations.formatHajri(summary.totalHajri), fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = AmberHighlight)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Earned", fontSize = 10.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text("₹${summary.totalEarned}", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Advance", fontSize = 10.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text("₹${summary.totalAdvance}", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = RedDanger)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Baki", fontSize = 10.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text("₹${summary.netBaki}", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = if (summary.netBaki >= 0) GreenSuccess else RedDanger)
                    }
                }

                // Daily records list
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp, max = 340.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (entries.isEmpty()) {
                        Text(
                            text = "Is mahine mein abhi koi hajri ya advance entry nahi hai.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp)
                        )
                    } else {
                        entries.forEach { entry ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = DateUtils.formatDisplayDate(entry.date),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "₹${entry.earned}",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Hajri: ${WorkerBookCalculations.formatHajriCompact(entry.hajri)}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Advance: ₹${entry.advance}",
                                            fontSize = 12.sp,
                                            color = if (entry.advance > 0) RedDanger else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (entry.note.isNotBlank()) {
                                        Text(
                                            text = "Note: ${entry.note}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                // Individual worker PDF & WhatsApp buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AnimatedOutlinedActionButton(
                        onClick = onDownloadPdf,
                        enabled = !isGeneratingPdf,
                        modifier = Modifier.weight(1f),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        borderColor = MaterialTheme.colorScheme.primary,
                        contentPadding = PaddingValues(vertical = 10.dp, horizontal = 4.dp)
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    AnimatedOutlinedActionButton(
                        onClick = onSharePdf,
                        enabled = !isGeneratingPdf,
                        modifier = Modifier.weight(1f),
                        containerColor = GreenSuccess,
                        contentColor = Color.White,
                        borderColor = GreenSuccess,
                        contentPadding = PaddingValues(vertical = 10.dp, horizontal = 4.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Share", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    AnimatedOutlinedActionButton(
                        onClick = onShareWhatsApp,
                        modifier = Modifier.weight(1f),
                        containerColor = GreenSoftBg,
                        contentColor = GreenSoftText,
                        borderColor = GreenSoftBorder,
                        contentPadding = PaddingValues(vertical = 10.dp, horizontal = 4.dp)
                    ) {
                        Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("WhatsApp", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
