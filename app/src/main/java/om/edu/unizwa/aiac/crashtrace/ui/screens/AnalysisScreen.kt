package om.edu.unizwa.aiac.crashtrace.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import om.edu.unizwa.aiac.crashtrace.ui.MainViewModel
import om.edu.unizwa.aiac.crashtrace.ui.theme.AmberAccent
import om.edu.unizwa.aiac.crashtrace.ui.theme.CyanPrimary

@Composable
fun AnalysisScreen(
    viewModel: MainViewModel,
    onNavigateToHistory: () -> Unit,
) {
    val capturedBitmap by viewModel.capturedBitmap.collectAsState()
    val analysisResult by viewModel.analysisResult.collectAsState()
    val isAnalyzing by viewModel.isAnalyzing.collectAsState()
    val analysisError by viewModel.analysisError.collectAsState()

    val caseTitle by viewModel.caseTitle.collectAsState()
    val roadCondition by viewModel.roadCondition.collectAsState()
    val frictionCoeffStr by viewModel.frictionCoeffStr.collectAsState()
    val tireWidthCmStr by viewModel.tireWidthCmStr.collectAsState()

    val speedKmh by viewModel.speedKmh.collectAsState()
    val speedError by viewModel.speedError.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Main Binary Mask Preview Container (Large Rounded Black Card)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black),
                contentAlignment = Alignment.Center,
            ) {
                if (isAnalyzing) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Processing Binary Mask...", color = Color.White, fontSize = 13.sp)
                    }
                } else if (analysisResult?.maskBitmap != null) {
                    Image(
                        bitmap = analysisResult!!.maskBitmap!!.asImageBitmap(),
                        contentDescription = "Python Mask",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit,
                    )
                } else if (capturedBitmap != null) {
                    Image(
                        bitmap = capturedBitmap!!.asImageBitmap(),
                        contentDescription = "Photo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                } else {
                    Text(
                        text = analysisError ?: "No Image Loaded",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 14.sp,
                    )
                }
            }

            if (analysisError != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.Error, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = analysisError!!,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }

            // Outlined Parameter Inputs (matching Mockup Screen 2)
            OutlinedTextField(
                value = caseTitle,
                onValueChange = { viewModel.updateCaseTitle(it) },
                label = { Text("Incident Location / Case Title") },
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
                label = { Text("Estimated Friction Coefficient") },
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
                value = roadCondition,
                onValueChange = { viewModel.updateRoadCondition(it) },
                label = { Text("Road Condition") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFF1F5F9),
                    unfocusedContainerColor = Color(0xFFF8FAFC),
                ),
                singleLine = true,
            )

            // Road Condition Presets Chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val presets = listOf(
                    "Dry" to 0.75,
                    "Wet" to 0.45,
                    "Gravel" to 0.55,
                    "Ice" to 0.20,
                )
                presets.forEach { (cond, coeff) ->
                    val selected = roadCondition.equals(cond, ignoreCase = true)
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.updateRoadCondition(cond, coeff) },
                        label = { Text(cond) },
                        shape = RoundedCornerShape(10.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    )
                }
            }

            OutlinedTextField(
                value = tireWidthCmStr,
                onValueChange = { viewModel.updateTireWidth(it) },
                label = { Text("Tire Width (cm)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFF1F5F9),
                    unfocusedContainerColor = Color(0xFFF8FAFC),
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
            )

            // Results Highlight Card (White Card with Golden Glowing Border - Screen 2 Mockup)
            val extractedLength = analysisResult?.skidLengthM ?: 0.0
            val displaySpeedStr = if (speedKmh != null) "$speedKmh km/h" else "-- km/h"
            val displayLengthStr = if (extractedLength > 0) "$extractedLength m" else "-- m"

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.5.dp, AmberAccent, RoundedCornerShape(18.dp)),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Calculated Length:",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF334155),
                        )
                        Text(
                            text = displayLengthStr,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Estimated Minimum Speed:",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF334155),
                        )
                        Text(
                            text = displaySpeedStr,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.Black,
                        )
                    }
                }
            }

            if (speedError != null) {
                Text(
                    text = speedError!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Bottom Actions Row: Recalculate (Left Text Button) | Save Case (Right Blue Pill Button)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = {
                        viewModel.runAnalysis()
                        viewModel.calculateSpeed()
                    },
                ) {
                    Text(
                        text = "Recalculate",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyanPrimary,
                    )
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
                        .height(48.dp)
                        .padding(start = 12.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
                    enabled = !isSaving,
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                    } else {
                        Text(
                            text = "Save Case",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }
                }
            }
        }
    }
}