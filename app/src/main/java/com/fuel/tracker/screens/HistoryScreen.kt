package com.fuel.tracker.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fuel.tracker.data.FuelEntry
import com.fuel.tracker.viewmodel.FuelViewModel
import kotlin.text.toDoubleOrNull

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    viewModel: FuelViewModel,
    onNavigateBack: () -> Unit
) {
    val canNavigateBack = true
    BackHandler(enabled = canNavigateBack) {
        onNavigateBack()
    }

    val entries by viewModel.allEntries.collectAsState()

    // State to handle the Edit Dialog
    var showEditDialog by remember { mutableStateOf(false) }
    var selectedEntryForEdit by remember { mutableStateOf<FuelEntry?>(null) }

    // Logic to open dialog
    fun openEditDialog(entry: FuelEntry) {
        selectedEntryForEdit = entry
        showEditDialog = true
    }

    // Background & Layout
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1A237E),
                        Color(0xFF283593)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Custom Top Bar with Status Bar Padding
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding(),
                color = Color.Transparent
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.2f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Wapas",
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Fuel History",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "${entries.size} Entries",
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            // History List
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(entries) { entry ->
                    EnhancedEntryCard(
                        entry = entry,
                        onEditClick = { openEditDialog(entry) } // Pass click event
                    )
                }
            }
        }

        // Show Edit Dialog if active
        if (showEditDialog && selectedEntryForEdit != null) {
            EditEntryDialog(
                entry = selectedEntryForEdit!!,
                onDismiss = { showEditDialog = false },
                onConfirm = { updatedEntry ->
                    viewModel.updateEntry(updatedEntry) // ViewModel mein update call karein
                    showEditDialog = false
                },
                onDelete = { entryToDelete ->
                    viewModel.deleteEntry(entryToDelete) // ViewModel mein delete call karein
                    showEditDialog = false
                }
            )
        }
    }
}

// Card Component with Edit Button
@Composable
fun EnhancedEntryCard(
    entry: FuelEntry,
    onEditClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // Header Row (Date + Edit Icon)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        tint = Color(0xFF1976D2),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = entry.date,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF424242)
                    )
                }

                // Edit Button
                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Mileage Badge
            if (entry.calculatedMileage > 0) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF4CAF50)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "${String.format("%.1f", entry.calculatedMileage)} km/L",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Divider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = Color.LightGray.copy(alpha = 0.5f)
            )

            // Info Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                InfoChip(
                    icon = "📏",
                    label = "Meter",
                    value = "${entry.odometerReading} km"
                )

                InfoChip(
                    icon = "💰",
                    label = "Kharcha",
                    value = "Rs ${String.format("%.0f", entry.totalCost)}"
                )
            }
        }
    }
}

// Helper Composable for Chips
@Composable
fun InfoChip(icon: String, label: String, value: String) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = "$icon $label",
            fontSize = 12.sp,
            color = Color.Gray
        )
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A237E)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditEntryDialog(
    entry: FuelEntry,
    onDismiss: () -> Unit,
    onConfirm: (FuelEntry) -> Unit,
    onDelete: (FuelEntry) -> Unit
) {
    var odometer by remember { mutableStateOf(entry.odometerReading.toString()) }
    var fuelPrice by remember { mutableStateOf(entry.pricePerLitre.toString()) }
    var totalCost by remember { mutableStateOf(entry.totalCost.toString()) }
    var fuelVolume by remember { mutableStateOf(entry.litres.toString()) }

    fun safeDouble(text: String, fallback: Double): Double {
        return text.trim().toDoubleOrNull() ?: fallback
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Edit Entry") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = odometer,
                    onValueChange = { odometer = it },
                    label = { Text("Odometer (km)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )

                OutlinedTextField(
                    value = fuelPrice,
                    onValueChange = { newVal ->
                        fuelPrice = newVal

                        // auto volume update if cost exists
                        val p = safeDouble(fuelPrice, entry.pricePerLitre)
                        val c = safeDouble(totalCost, entry.totalCost)
                        if (p > 0 && c > 0) {
                            fuelVolume = (c / p).toString()
                        }
                    },
                    label = { Text("Fuel Price (Rs/L)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )

                OutlinedTextField(
                    value = totalCost,
                    onValueChange = { newVal ->
                        totalCost = newVal

                        // auto volume update
                        val p = safeDouble(fuelPrice, entry.pricePerLitre)
                        val c = safeDouble(totalCost, entry.totalCost)
                        if (p > 0 && c > 0) {
                            fuelVolume = (c / p).toString()
                        }
                    },
                    label = { Text("Total Cost (Rs)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )

                // ✅ This was missing in your code (fuelVolume field)
                OutlinedTextField(
                    value = fuelVolume,
                    onValueChange = { newVal ->
                        fuelVolume = newVal

                        // auto cost update
                        val p = safeDouble(fuelPrice, entry.pricePerLitre)
                        val v = safeDouble(fuelVolume, entry.litres)
                        if (p > 0 && v > 0) {
                            totalCost = (v * p).toString()
                        }
                    },
                    label = { Text("Fuel Volume (Liters)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val newOdo = safeDouble(odometer, entry.odometerReading)
                    val newPrice = safeDouble(fuelPrice, entry.pricePerLitre)
                    val newCost = safeDouble(totalCost, entry.totalCost)
                    val newVolume = safeDouble(fuelVolume, entry.litres)

                    onConfirm(
                        entry.copy(
                            odometerReading = newOdo,
                            pricePerLitre = newPrice,
                            totalCost = newCost,
                            litres = newVolume
                        )
                    )
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { onDelete(entry) }) {
                    Text("Delete", color = Color.Red)
                }
                Spacer(modifier = Modifier.width(8.dp))
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}
