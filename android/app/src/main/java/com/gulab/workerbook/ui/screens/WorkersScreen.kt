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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gulab.workerbook.data.MAX_WORKERS
import com.gulab.workerbook.data.Worker
import com.gulab.workerbook.ui.components.AnimatedOutlinedActionButton
import com.gulab.workerbook.ui.theme.RedDanger
import com.gulab.workerbook.ui.theme.RedSoftBg
import com.gulab.workerbook.ui.theme.RedSoftBorder

@Composable
fun WorkersScreen(
    workers: List<Worker>,
    remainingSlots: Int,
    editingWorker: Worker?,
    onSaveWorker: (String, String, String) -> String?,
    onEditWorker: (Worker) -> Unit,
    onCancelEdit: () -> Unit,
    onDeleteWorker: (Worker) -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var rate by remember { mutableStateOf("500") }
    var phone by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }
    var workerPendingDelete by remember { mutableStateOf<Worker?>(null) }

    LaunchedEffect(editingWorker) {
        if (editingWorker != null) {
            name = editingWorker.name
            rate = editingWorker.rate.toString()
            phone = editingWorker.phone
            formError = null
        } else {
            name = ""
            rate = "500"
            phone = ""
            formError = null
        }
    }

    workerPendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { workerPendingDelete = null },
            title = { Text("Mazdoor Delete Karein?", fontWeight = FontWeight.Bold) },
            text = {
                Text("\"${target.name}\" aur unki saari hajri/advance entries delete ho jayengi. Kya aap confirm karte hain?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteWorker(target)
                        workerPendingDelete = null
                    }
                ) {
                    Text("Delete", color = RedDanger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { workerPendingDelete = null }) {
                    Text("Cancel")
                }
            }
        )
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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (editingWorker != null) "Edit Mazdoor" else "Add Mazdoor (Max $MAX_WORKERS)",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$remainingSlots slots available",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            formError = null
                        },
                        label = { Text("Worker Name *") },
                        placeholder = { Text("e.g. Ramesh Kumar") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = rate,
                            onValueChange = {
                                rate = it.filter { ch -> ch.isDigit() }.take(6)
                                formError = null
                            },
                            label = { Text("Rate / 1 Hajri (₹) *") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = {
                                phone = it.filter { ch -> ch.isDigit() || ch == '+' }.take(13)
                                formError = null
                            },
                            label = { Text("Phone (Optional)") },
                            placeholder = { Text("9876543210") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    formError?.let { err ->
                        Text(
                            text = err,
                            color = RedDanger,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (editingWorker != null) {
                            AnimatedOutlinedActionButton(
                                onClick = onCancelEdit,
                                modifier = Modifier.weight(0.42f),
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Cancel", fontWeight = FontWeight.SemiBold)
                            }
                        }

                        AnimatedOutlinedActionButton(
                            onClick = {
                                val error = onSaveWorker(name, rate, phone)
                                if (error != null) {
                                    formError = error
                                } else {
                                    name = ""
                                    rate = "500"
                                    phone = ""
                                    formError = null
                                }
                            },
                            enabled = editingWorker != null || remainingSlots > 0,
                            modifier = Modifier.weight(1f),
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            borderColor = MaterialTheme.colorScheme.primary
                        ) {
                            Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (editingWorker != null) "Save Changes" else "+ Add Mazdoor",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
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
                        text = "Worker & Rate List (${workers.size}/$MAX_WORKERS)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (workers.isEmpty()) {
                        Text(
                            text = "Koi mazdoor list mein nahi hai.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp)
                        )
                    } else {
                        workers.forEachIndexed { idx, worker ->
                            if (idx > 0) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${idx + 1}. ${worker.name}",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = buildString {
                                            append("Rate: ₹${worker.rate}/hajri")
                                            if (worker.phone.isNotBlank()) append(" • ${worker.phone}")
                                        },
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    AnimatedOutlinedActionButton(
                                        onClick = { onEditWorker(worker) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    ) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit ${worker.name}", modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Edit", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }

                                    AnimatedOutlinedActionButton(
                                        onClick = { workerPendingDelete = worker },
                                        containerColor = RedSoftBg,
                                        contentColor = RedDanger,
                                        borderColor = RedSoftBorder,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete ${worker.name}", modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Del", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}
