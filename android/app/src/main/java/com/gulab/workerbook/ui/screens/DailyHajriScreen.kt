package com.gulab.workerbook.ui.screens

import android.app.DatePickerDialog
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gulab.workerbook.data.AttendanceRecord
import com.gulab.workerbook.data.Worker
import com.gulab.workerbook.data.WorkerBookCalculations
import com.gulab.workerbook.data.WorkerBookData
import com.gulab.workerbook.data.WorkerMonthSummary
import com.gulab.workerbook.ui.components.AnimatedOutlinedActionButton
import com.gulab.workerbook.ui.components.SummaryStatCard
import com.gulab.workerbook.ui.theme.AbsentBorderGray
import com.gulab.workerbook.ui.theme.GreenSuccess
import com.gulab.workerbook.ui.theme.RedDanger
import com.gulab.workerbook.ui.theme.RedSoftBg
import com.gulab.workerbook.ui.theme.RedSoftBorder
import com.gulab.workerbook.util.DateUtils
import kotlin.math.roundToInt

@Composable
fun DailyHajriScreen(
    data: WorkerBookData,
    selectedDate: String,
    onShiftDate: (Int) -> Unit,
    onSetDate: (String) -> Unit,
    onStepHajri: (Int, Double) -> Unit,
    onSetHajri: (Int, Double) -> Unit,
    onSetAdvance: (Int, Int) -> Unit,
    onSetNote: (Int, String) -> Unit,
    onAddWorkerClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val daySummary = remember(data, selectedDate) {
        WorkerBookCalculations.calculateDaySummary(data, selectedDate)
    }
    val monthPrefix = selectedDate.take(7)

    val openDatePicker = {
        val (y, m, d) = DateUtils.parseYearMonthDay(selectedDate)
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                onSetDate(DateUtils.fromDatePickerMillis(year, month, dayOfMonth))
            },
            y,
            m,
            d
        ).show()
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
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AnimatedOutlinedActionButton(
                        onClick = { onShiftDate(-1) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ) {
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous day", modifier = Modifier.size(18.dp))
                        Text("Prev", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = openDatePicker),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Rounded.CalendarMonth,
                                contentDescription = "Select date",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = DateUtils.formatDisplayDate(selectedDate),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    AnimatedOutlinedActionButton(
                        onClick = { onShiftDate(1) },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ) {
                        Text("Next", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Icon(Icons.Rounded.ChevronRight, contentDescription = "Next day", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryStatCard(
                    label = "Today Hajri",
                    value = WorkerBookCalculations.formatHajri(daySummary.totalHajri),
                    valueColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                SummaryStatCard(
                    label = "Today Wages",
                    value = "₹${daySummary.totalWages}",
                    valueColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                SummaryStatCard(
                    label = "Today Advance",
                    value = "₹${daySummary.totalAdvance}",
                    valueColor = RedDanger,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (data.workers.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Abhi koi mazdoor add nahi hai",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Daily hajri lagane ke liye pehle Rate & Mazdoor tab se mazdoor add karein.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        AnimatedOutlinedActionButton(
                            onClick = onAddWorkerClick,
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            borderColor = MaterialTheme.colorScheme.primary
                        ) {
                            Text("+ Add Mazdoor", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            itemsIndexed(
                items = data.workers,
                key = { _, worker -> "${selectedDate}_${worker.id}" }
            ) { index, worker ->
                val record = WorkerBookCalculations.recordFor(data, selectedDate, worker.id)
                val monthSummary = WorkerBookCalculations.calculateWorkerPeriodSummary(
                    data = data,
                    worker = worker,
                    monthFilter = monthPrefix
                )
                WorkerDailyCard(
                    index = index + 1,
                    worker = worker,
                    selectedDate = selectedDate,
                    record = record,
                    monthSummary = monthSummary,
                    onStepHajri = { delta -> onStepHajri(worker.id, delta) },
                    onSetHajri = { value -> onSetHajri(worker.id, value) },
                    onSetAdvance = { adv -> onSetAdvance(worker.id, adv) },
                    onSetNote = { note -> onSetNote(worker.id, note) }
                )
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun WorkerDailyCard(
    index: Int,
    worker: Worker,
    selectedDate: String,
    record: AttendanceRecord,
    monthSummary: WorkerMonthSummary,
    onStepHajri: (Double) -> Unit,
    onSetHajri: (Double) -> Unit,
    onSetAdvance: (Int) -> Unit,
    onSetNote: (String) -> Unit
) {
    val isPresent = record.hajri > 0.0
    val earnToday = (record.hajri * worker.rate).roundToInt()
    val accentColor by animateColorAsState(
        targetValue = if (isPresent) GreenSuccess else AbsentBorderGray,
        label = "worker_presence_accent"
    )

    var hajriText by remember(selectedDate, worker.id) {
        mutableStateOf(WorkerBookCalculations.formatHajri(record.hajri))
    }
    var advText by remember(selectedDate, worker.id) {
        mutableStateOf(if (record.advance == 0) "" else record.advance.toString())
    }
    var noteText by remember(selectedDate, worker.id) {
        mutableStateOf(record.note)
    }

    LaunchedEffect(record.hajri) {
        val currentParsed = hajriText.toDoubleOrNull()
        if (currentParsed == null || WorkerBookCalculations.sanitizeHajri(currentParsed) != record.hajri) {
            hajriText = WorkerBookCalculations.formatHajri(record.hajri)
        }
    }

    LaunchedEffect(record.advance) {
        val currentParsed = advText.toIntOrNull() ?: 0
        if (currentParsed != record.advance) {
            advText = if (record.advance == 0) "" else record.advance.toString()
        }
    }

    LaunchedEffect(record.note) {
        if (noteText != record.note) {
            noteText = record.note
        }
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(accentColor)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$index",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = worker.name,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = buildString {
                                    append("Rate: ₹${worker.rate}/दिन")
                                    if (worker.phone.isNotBlank()) append(" • ${worker.phone}")
                                },
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Text(
                        text = "आज: ₹$earnToday",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // Month summary strip
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "माह हाजिरी: ${WorkerBookCalculations.formatHajri(monthSummary.totalHajri)}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "कमाई: ₹${monthSummary.totalEarned}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "बकाया: ₹${monthSummary.netBaki}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (monthSummary.netBaki >= 0) MaterialTheme.colorScheme.onPrimaryContainer else RedDanger
                        )
                    }
                }

                // Controls row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1.45f)) {
                        Text(
                            text = "आज की हाजिरी (Hajri)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            AnimatedOutlinedActionButton(
                                onClick = {
                                    hajriText = "0.0"
                                    onSetHajri(0.0)
                                },
                                containerColor = if (isPresent) RedSoftBg else RedDanger,
                                contentColor = if (isPresent) RedDanger else Color.White,
                                borderColor = RedSoftBorder,
                                contentPadding = PaddingValues(horizontal = 7.dp, vertical = 8.dp)
                            ) {
                                Text("Abs", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            AnimatedOutlinedActionButton(
                                onClick = { onStepHajri(-0.5) },
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.size(34.dp),
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Decrease hajri", modifier = Modifier.size(16.dp))
                            }

                            OutlinedTextField(
                                value = hajriText,
                                onValueChange = { raw ->
                                    if (raw.isEmpty() || raw.matches(Regex("^\\d{0,2}(\\.\\d{0,1})?$"))) {
                                        hajriText = raw
                                        raw.toDoubleOrNull()?.let { parsed ->
                                            onSetHajri(parsed)
                                        } ?: if (raw.isEmpty()) {
                                            onSetHajri(0.0)
                                        } else Unit
                                    }
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    textAlign = TextAlign.Center,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.weight(1f)
                            )

                            AnimatedOutlinedActionButton(
                                onClick = { onStepHajri(0.5) },
                                contentPadding = PaddingValues(0.dp),
                                modifier = Modifier.size(34.dp),
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Increase hajri", modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(0.95f)) {
                        Text(
                            text = "आज का एडवांस (₹)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                        )
                        OutlinedTextField(
                            value = advText,
                            onValueChange = { raw ->
                                val digits = raw.filter { it.isDigit() }.take(7)
                                advText = digits
                                onSetAdvance(digits.toIntOrNull() ?: 0)
                            },
                            singleLine = true,
                            placeholder = { Text("₹ 0", fontSize = 13.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                OutlinedTextField(
                    value = noteText,
                    onValueChange = {
                        noteText = it
                        onSetNote(it)
                    },
                    singleLine = true,
                    placeholder = { Text("काम का विवरण / Note", fontSize = 13.sp) },
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isPresent) "Status: ${WorkerBookCalculations.formatHajri(record.hajri)} Hajri" else "Status: Absent",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isPresent) GreenSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "आज एडवांस: ₹${record.advance}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (record.advance > 0) RedDanger else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
