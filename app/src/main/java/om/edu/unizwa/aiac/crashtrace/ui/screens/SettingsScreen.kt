package om.edu.unizwa.aiac.crashtrace.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import om.edu.unizwa.aiac.crashtrace.ui.MainViewModel
import om.edu.unizwa.aiac.crashtrace.ui.theme.AmberAccent
import om.edu.unizwa.aiac.crashtrace.ui.theme.CyanLightContainer
import om.edu.unizwa.aiac.crashtrace.ui.theme.CyanPrimary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    onNavigateToHistory: () -> Unit = {},
) {
    val roadCondition by viewModel.roadCondition.collectAsState()
    val frictionCoeffStr by viewModel.frictionCoeffStr.collectAsState()
    val tireWidthCmStr by viewModel.tireWidthCmStr.collectAsState()

    val analysisResult by viewModel.analysisResult.collectAsState()
    val speedKmh by viewModel.speedKmh.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()

    val standardTireWidthCm by viewModel.standardTireWidthCm.collectAsState()
    val calibrationCardAreaCm2 by viewModel.calibrationCardAreaCm2.collectAsState()
    val gpsAutoTaggingEnabled by viewModel.gpsAutoTaggingEnabled.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Inputs Section (Matching Screen 4 Mockup)
            OutlinedTextField(
                value = roadCondition,
                onValueChange = { viewModel.updateRoadCondition(it) },
                label = { Text("Road Condition:") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFF1F5F9),
                    unfocusedContainerColor = Color(0xFFF8FAFC),
                ),
                singleLine = true,
            )

            OutlinedTextField(
                value = frictionCoeffStr,
                onValueChange = { viewModel.updateFrictionCoeff(it) },
                label = { Text("Friction Coefficient (μ):") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFF1F5F9),
                    unfocusedContainerColor = Color(0xFFF8FAFC),
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
            )

            OutlinedTextField(
                value = tireWidthCmStr,
                onValueChange = { viewModel.updateTireWidth(it) },
                label = { Text("Tire Width:") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFF1F5F9),
                    unfocusedContainerColor = Color(0xFFF8FAFC),
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
            )

            // Result Card (Cyan/Golden border highlight card matching Screen 4 Mockup)
            val extractedLength = analysisResult?.skidLengthM ?: 0.0
            val displayLengthStr = if (extractedLength > 0) "$extractedLength m" else "14.20 m"
            val displaySpeedStr = if (speedKmh != null) "$speedKmh km/h" else "52.4 km/h"

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, AmberAccent, RoundedCornerShape(18.dp)),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CyanLightContainer),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Calibrated Length:", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1E293B))
                        Text(displayLengthStr, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = CyanPrimary)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Minimum Speed:", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1E293B))
                        Text(displaySpeedStr, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AmberAccent)
                    }
                }
            }

            // Recalculate & Save Case Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        viewModel.runAnalysis()
                        viewModel.calculateSpeed()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text("Recalculate", color = CyanPrimary, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        if (speedKmh == null) {
                            viewModel.calculateSpeed()
                        }
                        viewModel.saveCase {
                            onNavigateToHistory()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
                    enabled = !isSaving,
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                    } else {
                        Text("Save Case", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Default App Preferences Section
            Text("Default App Preferences", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            // Default Road Surface Presets
            Text("Default Road Surface", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val presets = listOf(
                    "Dry\n0.75" to 0.75,
                    "Wet\n0.45" to 0.45,
                    "Gravel\n0.55" to 0.55,
                    "Ice\n0.20" to 0.20,
                )
                presets.forEach { (label, coeff) ->
                    val isSelected = frictionCoeffStr == coeff.toString()
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.updateRoadCondition(label.split("\n")[0], coeff) },
                        label = { Text(label, fontSize = 12.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center) },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFFDE68A),
                            selectedLabelColor = Color(0xFF78350F),
                        ),
                    )
                }
            }

            // Standard Tire Width Control
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Standard Tire Width", fontWeight = FontWeight.Medium)
                Text("$standardTireWidthCm cm", fontWeight = FontWeight.Bold, color = AmberAccent)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { viewModel.setStandardTireWidth((standardTireWidthCm - 1.0).coerceAtLeast(10.0)) }) {
                    Icon(Icons.Default.Remove, contentDescription = null)
                }
                Slider(
                    value = standardTireWidthCm.toFloat(),
                    onValueChange = { viewModel.setStandardTireWidth(kotlin.math.round(it * 10.0) / 10.0) },
                    valueRange = 10f..45f,
                    modifier = Modifier.weight(1f),
                    colors = SliderDefaults.colors(thumbColor = AmberAccent, activeTrackColor = AmberAccent),
                )
                IconButton(onClick = { viewModel.setStandardTireWidth((standardTireWidthCm + 1.0).coerceAtMost(45.0)) }) {
                    Icon(Icons.Default.Add, contentDescription = null)
                }
            }

            // Calibration Card Area Control
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Calibration Card Area", fontWeight = FontWeight.Medium)
                    Text("(20x20 cm)", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
                Text("${calibrationCardAreaCm2.toInt()} cm²", fontWeight = FontWeight.Bold, color = CyanPrimary)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { viewModel.setCalibrationCardArea((calibrationCardAreaCm2 - 50.0).coerceAtLeast(100.0)) }) {
                    Icon(Icons.Default.Remove, contentDescription = null)
                }
                Slider(
                    value = calibrationCardAreaCm2.toFloat(),
                    onValueChange = { viewModel.setCalibrationCardArea(kotlin.math.round(it).toDouble()) },
                    valueRange = 100f..900f,
                    modifier = Modifier.weight(1f),
                    colors = SliderDefaults.colors(thumbColor = CyanPrimary, activeTrackColor = CyanPrimary),
                )
                IconButton(onClick = { viewModel.setCalibrationCardArea((calibrationCardAreaCm2 + 50.0).coerceAtMost(900.0)) }) {
                    Icon(Icons.Default.Add, contentDescription = null)
                }
            }

            // GPS Auto-Tagging Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("GPS Auto-Tagging", fontWeight = FontWeight.Medium)
                Switch(
                    checked = gpsAutoTaggingEnabled,
                    onCheckedChange = { viewModel.setGpsAutoTagging(it) },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = CyanPrimary),
                )
            }
        }
    }
}