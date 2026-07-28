package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Attendance
import com.example.data.Student

@Composable
fun AttendanceView(
    students: List<Student>,
    attendanceList: List<Attendance>,
    onAddAttendance: (Attendance) -> Unit
) {
    var showMarkDialog by remember { mutableStateOf(false) }

    val presents = attendanceList.count { it.status == "Présent" }
    val absents = attendanceList.count { it.status == "Absent" }
    val retards = attendanceList.count { it.status == "Retard" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "📋 Suivi des Présences",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Bilan du jour : $presents Présent(s), $absents Absent(s), $retards Retard(s)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = { showMarkDialog = true },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("mark_attendance_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Pointer")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (attendanceList.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Aucun pointage effectué aujourd'hui")
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(attendanceList, key = { it.id }) { att ->
                    AttendanceCard(att = att)
                }
            }
        }
    }

    if (showMarkDialog) {
        AddAttendanceDialog(
            students = students,
            onDismiss = { showMarkDialog = false },
            onSave = { newAtt ->
                onAddAttendance(newAtt)
                showMarkDialog = false
            }
        )
    }
}

@Composable
fun AttendanceCard(att: Attendance) {
    val statusColor = when (att.status) {
        "Présent" -> Color(0xFF059669)
        "Absent" -> Color(0xFFDC2626)
        else -> Color(0xFFD97706)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = att.studentName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(text = "Classe : ${att.className} • Date : ${att.date}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (att.reason.isNotBlank()) {
                    Text(text = "Motif : ${att.reason}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }

            Surface(
                color = statusColor.copy(alpha = 0.15f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = att.status,
                    fontWeight = FontWeight.Bold,
                    color = statusColor,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun AddAttendanceDialog(
    students: List<Student>,
    onDismiss: () -> Unit,
    onSave: (Attendance) -> Unit
) {
    var selectedStudent by remember { mutableStateOf(students.firstOrNull()) }
    var status by remember { mutableStateOf("Présent") }
    var reason by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pointer Présence / Absence") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Sélectionner l'élève :", fontWeight = FontWeight.Bold)
                students.forEach { st ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = selectedStudent?.id == st.id, onClick = { selectedStudent = st })
                        Text("${st.firstName} ${st.lastName} (${st.className})")
                    }
                }

                Text("Statut du jour :", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = status == "Présent", onClick = { status = "Présent" }, label = { Text("Présent") })
                    FilterChip(selected = status == "Absent", onClick = { status = "Absent" }, label = { Text("Absent") })
                    FilterChip(selected = status == "Retard", onClick = { status = "Retard" }, label = { Text("Retard") })
                }

                if (status != "Présent") {
                    OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Motif ou justification") })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val st = selectedStudent
                    if (st != null) {
                        onSave(
                            Attendance(
                                studentId = st.id,
                                studentName = "${st.firstName} ${st.lastName}",
                                className = st.className,
                                date = "2026-07-27",
                                status = status,
                                reason = reason
                            )
                        )
                    }
                }
            ) {
                Text("Enregistrer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}
