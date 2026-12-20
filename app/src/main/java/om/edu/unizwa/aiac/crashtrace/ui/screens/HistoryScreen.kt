package om.edu.unizwa.aiac.crashtrace.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.ui.draw.rotate
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import om.edu.unizwa.aiac.crashtrace.data.SkidCaseEntity
import om.edu.unizwa.aiac.crashtrace.ui.MainViewModel
import om.edu.unizwa.aiac.crashtrace.ui.theme.AmberAccent
import om.edu.unizwa.aiac.crashtrace.ui.theme.CyanPrimary
import om.edu.unizwa.aiac.crashtrace.util.CsvExporter
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HistoryScreen(
    viewModel: MainViewModel,
) {
    val context = LocalContext.current
    val savedCases by viewModel.savedCases.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedFilter by viewModel.selectedFilterCondition.collectAsState()

    var caseToDelete by remember { mutableStateOf<SkidCaseEntity?>(null) }
    var caseToInspect by remember { mutableStateOf<SkidCaseEntity?>(null) }

    Scaffold(
        floatingActionButton = {
            if (savedCases.isNotEmpty()) {
                FloatingActionButton(
                    onClick = { CsvExporter.exportAndShareCases(context, savedCases) },
                    containerColor = CyanPrimary,
                    shape = CircleShape,
                    modifier = Modifier.padding(bottom = 12.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 28.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Export CSV", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(10.dp))
                        Icon(Icons.Default.Share, contentDescription = "Export CSV", tint = Color.White)
                    }
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Search Bar Input (Light gray/cyan box matching Screen 2 Mockup)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                placeholder = { Text("Search", color = Color(0xFF94A3B8)) },
                trailingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = CyanPrimary) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFE2E8F0),
                    unfocusedContainerColor = Color(0xFFE2E8F0),
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                ),
                singleLine = true,
            )

            // Filter Chips (All, Dry, Wet, High Speed)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val filters = listOf("All", "Dry", "Wet", "High Speed")
                filters.forEach { cond ->
                    val selected = selectedFilter.equals(cond, ignoreCase = true) || (cond == "All" && selectedFilter == "All")
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.updateFilterCondition(if (cond == "All") "All" else cond) },
                        label = { Text(cond) },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanPrimary,
                            selectedLabelColor = Color.White,
                        ),
                    )
                }
            }

            if (savedCases.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (searchQuery.isNotBlank() || selectedFilter != "All") {
                            "No cases match current query/filter."
                        } else {
                            "No history records found.\nCapture a photo on Measure screen."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Gray,
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(savedCases, key = { it.id }) { case ->
                        CaseCardItem(
                            caseItem = case,
                            onClick = { caseToInspect = case },
                            onDelete = { caseToDelete = case },
                        )
                    }
                }
            }
        }
    }

    // Delete Confirmation Dialog
    if (caseToDelete != null) {
        AlertDialog(
            onDismissRequest = { caseToDelete = null },
            title = { Text("Delete Case Record?") },
            text = { Text("Are you sure you want to delete '${caseToDelete!!.caseTitle}'?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteCase(caseToDelete!!)
                        caseToDelete = null
                    },
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { caseToDelete = null }) {
                    Text("Cancel")
                }
            },
        )
    }

    // Detail Dialog
    if (caseToInspect != null) {
        val c = caseToInspect!!
        val dateFormat = SimpleDateFormat("dd MMM yyyy  hh:mm a", Locale.getDefault())
        AlertDialog(
            onDismissRequest = { caseToInspect = null },
            title = { Text(c.caseTitle, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Date & Time: ${dateFormat.format(Date(c.timestamp))}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    Text("Road Surface: ${c.roadCondition} (Friction μ = ${c.frictionCoeff})")
                    Text("Tire Width: ${c.tireWidthCm} cm")
                    Text("Length: ${c.skidLengthM} m  |  Speed: ${c.estimatedSpeedKmh} km/h", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = CyanPrimary)

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.DarkGray)
                        Spacer(modifier = Modifier.width(4.dp))
                        val gpsText = if (c.latitude != null && c.longitude != null) {
                            "${c.latitude}° N, ${c.longitude}° E"
                        } else {
                            "Location Unavailable (GPS Null)"
                        }
                        Text(gpsText, style = MaterialTheme.typography.bodySmall)
                    }

                    if (c.maskImagePath.isNotBlank()) {
                        val file = File(c.maskImagePath)
                        if (file.exists()) {
                            val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                            if (bitmap != null) {
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = "Mask",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Crop,
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { caseToInspect = null }) {
                    Text("Close", fontWeight = FontWeight.Bold)
                }
            },
        )
    }
}

@Composable
private fun CaseCardItem(
    caseItem: SkidCaseEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val isHighSpeed = caseItem.estimatedSpeedKmh >= 70.0
    val badgeColor = if (isHighSpeed) Color(0xFFDC2626) else AmberAccent
    val badgeLabel = if (isHighSpeed) "HIGH" else "NORMAL"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 96.dp)
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Left Vertical Badge Strip
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .fillMaxHeight()
                    .background(badgeColor, RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = badgeLabel,
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier
                        .wrapContentWidth(unbounded = true)
                        .rotate(-90f),
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = caseItem.caseTitle,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                val gpsText = if (caseItem.latitude != null && caseItem.longitude != null) {
                    "GPS ${caseItem.latitude}° / ${caseItem.longitude}°"
                } else {
                    "GPS unavailable"
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp),
                        tint = Color.DarkGray,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = gpsText,
                        fontSize = 12.sp,
                        color = Color(0xFF64748B),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Bottom row: 14.20 m | 52.4 km/h
                Text(
                    text = "${caseItem.skidLengthM} m  |  ${caseItem.estimatedSpeedKmh} km/h",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD97706),
                )
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.padding(end = 8.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = Color(0xFFCBD5E1),
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}