package com.gulab.workerbook.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    val summary = remember(data, selectedMonth) {
        WorkerBookCalculations.calculateHisabSummary(data, selectedMonth)
    }
    val monthOptions = remember(availableMonths) {
        listOf(MONTH_FILTER_ALL) + availableMonths
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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
                            value = DateUtils.formatMonthLabel(selectedMonth),
                            onValueChange = {},
                            readOnly = true,
                            singleLine = true,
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
                        Text("PDF Download", fontSize = 13.sp, fontWeight = FontWeight.Bold)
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
                        Text("PDF Share", fontSize = 13.sp, fontWeight = FontWeight.Bold)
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

        item {
            Column(modifier = Modifier.padding(horizontal = 2.dp)) {
                Text(
                    text = "Worker-by-Worker Hisab List",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "हर मजदूर का अपना महीना हाजिरी व अलग हिसाब / PDF",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (summary.rows.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Text(
                        text = "Abhi koi mazdoor add nahi hai.",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            itemsIndexed(
                items = summary.rows,
                key = { _, row -> "${selectedMonth}_${row.worker.id}" }
            ) { idx, row ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    tonalElevation = 1.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${idx + 1}. ${row.worker.name}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Rate: ₹${row.worker.rate}/hajri" +
                                        if (row.worker.phone.isNotBlank()) " • ${row.worker.phone}" else "",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "Baki: ₹${row.netBaki}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (row.netBaki >= 0) MaterialTheme.colorScheme.primary else RedDanger,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Hajri: ${WorkerBookCalculations.formatHajri(row.totalHajri)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AmberHighlight
                            )
                            Text(
                                text = "Earned: ₹${row.totalEarned}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Advance: ₹${row.totalAdvance}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = RedDanger
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AnimatedOutlinedActionButton(
                                onClick = { onDownloadWorkerPdf(row.worker) },
                                enabled = !isGeneratingPdf,
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(vertical = 7.dp, horizontal = 6.dp)
                            ) {
                                Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            AnimatedOutlinedActionButton(
                                onClick = { onShareWorkerPdf(row.worker) },
                                enabled = !isGeneratingPdf,
                                modifier = Modifier.weight(1f),
                                contentColor = GreenSuccess,
                                borderColor = GreenSoftBorder,
                                contentPadding = PaddingValues(vertical = 7.dp, horizontal = 6.dp)
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Share PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            AnimatedOutlinedActionButton(
                                onClick = { onShareWorkerWhatsApp(row.worker) },
                                modifier = Modifier.weight(1f),
                                containerColor = GreenSoftBg,
                                contentColor = GreenSoftText,
                                borderColor = GreenSoftBorder,
                                contentPadding = PaddingValues(vertical = 7.dp, horizontal = 6.dp)
                            ) {
                                Icon(Icons.Rounded.Chat, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("WhatsApp", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}
