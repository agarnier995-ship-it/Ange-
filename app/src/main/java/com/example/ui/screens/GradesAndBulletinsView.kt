package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Grade
import com.example.data.Student

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GradesAndBulletinsView(
    students: List<Student>,
    grades: List<Grade>,
    onAddGrade: (Grade) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) } // 0: Saisie & Notes, 1: Bulletins Scolaires
    var showAddGradeDialog by remember { mutableStateOf(false) }
    var selectedStudentForReport by remember { mutableStateOf<Student?>(null) }
    var snackbarHostState = remember { SnackbarHostState() }
    var coroutineScope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = "📝 Notes & Bulletins Scolaires",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Saisie des Notes") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Génération de Bulletin") }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (selectedTab == 0) {
                // Saisie des Notes View
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Dernières notes évaluées",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Button(
                        onClick = { showAddGradeDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("add_grade_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Saisir Note")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (grades.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Aucune note enregistrée")
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(grades, key = { it.id }) { grade ->
                            GradeCard(grade = grade)
                        }
                    }
                }
            } else {
                // Bulletins Scolaires View
                Text(
                    text = "Sélectionnez un élève pour générer son bulletin officiel :",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (students.isEmpty()) {
                    Text("Aucun élève disponible")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(students, key = { it.id }) { student ->
                            val studentGrades = grades.filter { it.studentId == student.id }
                            val totalScore = studentGrades.sumOf { it.score * it.coefficient }
                            val totalCoef = studentGrades.sumOf { it.coefficient }
                            val average = if (totalCoef > 0) totalScore / totalCoef else 0.0

                            Card(
                                onClick = { selectedStudentForReport = student },
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = "${student.firstName} ${student.lastName}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Classe : ${student.className} • ${studentGrades.size} évaluation(s)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Surface(
                                        color = if (average >= 10.0) Color(0xFFD1FAE5) else Color(0xFFFEE2E2),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = String.format("%.2f / 20", average),
                                            fontWeight = FontWeight.Bold,
                                            color = if (average >= 10.0) Color(0xFF047857) else Color(0xFFB91C1C),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddGradeDialog) {
        AddGradeDialog(
            students = students,
            onDismiss = { showAddGradeDialog = false },
            onSave = { newGrade ->
                onAddGrade(newGrade)
                showAddGradeDialog = false
            }
        )
    }

    selectedStudentForReport?.let { student ->
        ReportCardModal(
            student = student,
            grades = grades.filter { it.studentId == student.id },
            onDismiss = { selectedStudentForReport = null }
        )
    }
}

@Composable
fun GradeCard(grade: Grade) {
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
            Column(modifier = Modifier.weight(1f)) {
                Text(text = grade.studentName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(text = "${grade.subject} • Coef : ${grade.coefficient} • ${grade.term}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                Text(text = "Appréciation : \"${grade.teacherComment}\"", style = MaterialTheme.typography.labelSmall, fontStyle = FontStyle.Italic, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Surface(
                color = if (grade.score >= 10.0) Color(0xFFECFDF5) else Color(0xFFFEF2F2),
                shape = RoundedCornerShape(10.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, if (grade.score >= 10) Color(0xFF10B981) else Color(0xFFEF4444))
            ) {
                Text(
                    text = "${grade.score} / 20",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = if (grade.score >= 10.0) Color(0xFF047857) else Color(0xFFB91C1C),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun AddGradeDialog(
    students: List<Student>,
    onDismiss: () -> Unit,
    onSave: (Grade) -> Unit
) {
    var selectedStudent by remember { mutableStateOf(students.firstOrNull()) }
    var subject by remember { mutableStateOf("Mathématiques") }
    var scoreText by remember { mutableStateOf("15.0") }
    var coefText by remember { mutableStateOf("2") }
    var comment by remember { mutableStateOf("Bon travail") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Saisir une Note") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Élève :", fontWeight = FontWeight.Bold)
                students.forEach { st ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp)
                    ) {
                        RadioButton(
                            selected = selectedStudent?.id == st.id,
                            onClick = { selectedStudent = st }
                        )
                        Text("${st.firstName} ${st.lastName} (${st.className})")
                    }
                }

                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Matière") })
                OutlinedTextField(value = scoreText, onValueChange = { scoreText = it }, label = { Text("Note sur 20") })
                OutlinedTextField(value = coefText, onValueChange = { coefText = it }, label = { Text("Coefficient") })
                OutlinedTextField(value = comment, onValueChange = { comment = it }, label = { Text("Observation de l'enseignant") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val st = selectedStudent
                    val score = scoreText.toDoubleOrNull() ?: 10.0
                    val coef = coefText.toIntOrNull() ?: 1
                    if (st != null) {
                        onSave(
                            Grade(
                                studentId = st.id,
                                studentName = "${st.firstName} ${st.lastName}",
                                className = st.className,
                                subject = subject,
                                term = "1er Trimestre",
                                score = score,
                                coefficient = coef,
                                teacherComment = comment
                            )
                        )
                    }
                }
            ) {
                Text("Enregistrer Note")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}

@Composable
fun ReportCardModal(
    student: Student,
    grades: List<Grade>,
    onDismiss: () -> Unit
) {
    val totalScore = grades.sumOf { it.score * it.coefficient }
    val totalCoef = grades.sumOf { it.coefficient }
    val generalAverage = if (totalCoef > 0) totalScore / totalCoef else 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("📄 BULLETIN SCOLAIRE - 1ER TRIMESTRE", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("${student.firstName} ${student.lastName} • ${student.className}", style = MaterialTheme.typography.bodySmall)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Text("Discipline / Matières :", fontWeight = FontWeight.Bold, color = Color.Black)
                Spacer(modifier = Modifier.height(6.dp))

                if (grades.isEmpty()) {
                    Text("Aucune note saisie pour ce trimestre", color = Color.Gray, fontSize = 12.sp)
                } else {
                    grades.forEach { g ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${g.subject} (Coef ${g.coefficient})", fontSize = 13.sp, color = Color.Black)
                            Text("${g.score} / 20", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
                        }
                    }
                }

                Divider(modifier = Modifier.padding(vertical = 8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("MOYENNE GÉNÉRALE :", fontWeight = FontWeight.Bold, color = Color.Black)
                    Text(String.format("%.2f / 20", generalAverage), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("RANG DE L'ÉLÈVE :", fontWeight = FontWeight.Bold, color = Color.Black)
                    Text("1er / 35 élèves", fontWeight = FontWeight.Bold, color = Color(0xFFD97706))
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    color = Color(0xFFF1F5F9),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text("Appréciation Générale du Conseil :", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Black)
                        Text(
                            text = if (generalAverage >= 14) "Félicitations du Conseil de Classe. Élève très sérieux et assidu." else "Travail satisfaisant, poursuivre ainsi.",
                            fontSize = 11.sp,
                            fontStyle = FontStyle.Italic,
                            color = Color(0xFF334155)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.End
                ) {
                    Text("Signature du Directeur :", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    Text("Dr. GARNIER Augustin", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("[Tampon Établissement Certifié]", fontSize = 10.sp, color = Color.Gray)
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Télécharger PDF")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Fermer") }
        }
    )
}
