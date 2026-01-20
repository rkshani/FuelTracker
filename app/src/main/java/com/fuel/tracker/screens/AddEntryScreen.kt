package com.abid.fueltracker.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.fuel.tracker.viewmodel.FuelViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEntryScreen(
    viewModel: FuelViewModel,
    onNavigateBack: () -> Unit
) {
    val canNavigateBack = true
    BackHandler(enabled = canNavigateBack ){
        onNavigateBack()
    }
    var odometerReading by remember { mutableStateOf("") }
    var pricePerLitre by remember { mutableStateOf("") }
    var litres by remember { mutableStateOf("") }
    var showSuccess by remember { mutableStateOf(false) }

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
            // Custom Top Bar
            Surface(
                modifier = Modifier.fillMaxWidth().statusBarsPadding(),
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
                    Text(
                        text = "Naya Entry",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            // Form Card
            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 8.dp),
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFF5F5F5)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Spacer(modifier = Modifier.height(8.dp))

                    // Odometer Field
                    StyledTextField(
                        value = odometerReading,
                        onValueChange = { odometerReading = it },
                        label = "Meter Reading",
                        icon = "📏",
                        suffix = "km",
                        keyboardType = KeyboardType.Number
                    )

                    // Price Field
                    StyledTextField(
                        value = pricePerLitre,
                        onValueChange = { pricePerLitre = it },
                        label = "Fuel Price (Per Litre)",
                        icon = "⛽",
                        suffix = "Rs/L",
                        keyboardType = KeyboardType.Decimal
                    )

                    // Litres Field
                    StyledTextField(
                        value = litres,
                        onValueChange = { litres = it },
                        label = "Litres Bharwaye",
                        icon = "🔢",
                        suffix = "L",
                        keyboardType = KeyboardType.Decimal
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Calculate Total
                    val totalCost = (pricePerLitre.toDoubleOrNull() ?: 0.0) *
                            (litres.toDoubleOrNull() ?: 0.0)

                    if (totalCost > 0) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFE3F2FD)
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Kul Qeemat:",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Rs ${String.format("%.2f", totalCost)}",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1976D2)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Save Button
                    Button(
                        onClick = {
                            val odometer = odometerReading.toDoubleOrNull()
                            val price = pricePerLitre.toDoubleOrNull()
                            val litresValue = litres.toDoubleOrNull()

                            if (odometer != null && price != null && litresValue != null) {
                                viewModel.addEntry(odometer, price, litresValue)
                                showSuccess = true
                                kotlinx.coroutines.GlobalScope.launch {
                                    kotlinx.coroutines.delay(1500)
                                    onNavigateBack()
                                }
                            }
                        },
                        enabled = odometerReading.isNotBlank() &&
                                pricePerLitre.isNotBlank() &&
                                litres.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .shadow(8.dp, RoundedCornerShape(16.dp)),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4CAF50),
                            disabledContainerColor = Color.Gray
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "SAVE KAREIN",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }

        // Success Animation
        if (showSuccess) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .size(120.dp)
                        .shadow(16.dp, RoundedCornerShape(24.dp)),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "✅", fontSize = 64.sp)
                    }
                }
            }
        }
    }
}
