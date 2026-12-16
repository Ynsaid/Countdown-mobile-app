package com.example.countdownapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.countdownapp.data.DayStatus
import com.example.countdownapp.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddictionDetailScreen(
    viewModel: MainViewModel,
    programId: String,
    onBack: () -> Unit
) {
    val programs by viewModel.addictionPrograms.collectAsState()
    val program = programs.find { it.id == programId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(program?.title ?: "120-Day Challenge") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (program == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Program not found")
            }
        } else {
            val passedCount = program.dayStatuses.values.count { it == DayStatus.PASSED }
            val failedCount = program.dayStatuses.values.count { it == DayStatus.FAILED }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Passed", color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold)
                            Text("$passedCount / 120", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Failed", color = Color(0xFFE57373), fontWeight = FontWeight.Bold)
                            Text("$failedCount / 120", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Tap any day square to toggle status (Grey ➔ Green ➔ Red)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.height(12.dp))

                // 120 Small Square Grid
                LazyVerticalGrid(
                    columns = GridCells.Fixed(8),
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(120) { index ->
                        val dayNumber = index + 1
                        val status = program.dayStatuses[dayNumber] ?: DayStatus.PENDING

                        val backgroundColor = when (status) {
                            DayStatus.PENDING -> Color(0xFFE0E0E0)
                            DayStatus.PASSED -> Color(0xFF4CAF50)
                            DayStatus.FAILED -> Color(0xFFE57373)
                        }

                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(backgroundColor)
                                .clickable {
                                    viewModel.cycleDayStatus(program.id, dayNumber)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            when (status) {
                                DayStatus.PASSED -> Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Passed",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                DayStatus.FAILED -> Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Failed",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                DayStatus.PENDING -> Text(
                                    text = "$dayNumber",
                                    fontSize = 10.sp,
                                    color = Color.DarkGray
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
