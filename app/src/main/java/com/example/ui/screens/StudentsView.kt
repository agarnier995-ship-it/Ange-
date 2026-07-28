package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Student

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentsView(
    students: List<Student>,
    classesList: List<String>,
    searchQuery: String,
    selectedClassFilter: String,
    onQueryChange: (String) -> Unit,
    onClassFilterChange: (String) -> Unit,
    onAddStudent: (Student) -> Unit,
    onUpdateStudent: (Student) -> Unit,
    onDeleteStudent: (Student) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedStudentForDetail by remember { mutableStateOf<Student?>(null) }
    var studentToEdit by remember { mutableStateOf<Student?>(null) }

    val filteredStudents = students.filter { student ->
        val matchesQuery = "${student.firstName} ${student.lastName}".contains(searchQuery, ignoreCase = true) ||
                student.parentContact.contains(searchQuery, ignoreCase = true)
        val matchesClass = selectedClassFilter == "Toutes" || student.className == selectedClassFilter
        matchesQuery && matchesClass
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header with Add button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "👨🎓 Gestion des Élèves",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${filteredStudents.size} élève(s) inscrit(s)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("add_student_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Ajouter un élève")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Ajouter")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_student_input"),
                placeholder = { Text("Rechercher un élève par nom...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = if (searchQuery.isNotEmpty()) {
                    { IconButton(onClick = { onQueryChange("") }) { Icon(Icons.Default.Close, contentDescription = "Effacer") } }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Class Filter Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedClassFilter == "Toutes",
                        onClick = { onClassFilterChange("Toutes") },
                        label = { Text("Toutes les classes") }
                    )
                }
                items(classesList) { className ->
                    FilterChip(
                        selected = selectedClassFilter == className,
                        onClick = { onClassFilterChange(className) },
                        label = { Text(className) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Student List
            if (filteredStudents.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.PersonSearch, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.outline)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Aucun élève trouvé", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredStudents, key = { it.id }) { student ->
                        StudentCard(
                            student = student,
                            onClick = { selectedStudentForDetail = student },
                            onEdit = { studentToEdit = student },
                            onDelete = { onDeleteStudent(student) }
                        )
                    }
                }
            }
        }

        // Add / Edit Dialogs & Detail Sheet
        if (showAddDialog) {
            StudentFormDialog(
                title = "Ajouter un élève",
                classesList = classesList,
                initialStudent = null,
                onDismiss = { showAddDialog = false },
                onSave = { newStudent ->
                    onAddStudent(newStudent)
                    showAddDialog = false
                }
            )
        }

        studentToEdit?.let { student ->
            StudentFormDialog(
                title = "Modifier l'élève",
                classesList = classesList,
                initialStudent = student,
                onDismiss = { studentToEdit = null },
                onSave = { updated ->
                    onUpdateStudent(updated)
                    studentToEdit = null
                }
            )
        }

        selectedStudentForDetail?.let { student ->
            StudentDetailDialog(
                student = student,
                onDismiss = { selectedStudentForDetail = null }
            )
        }
    }
}

@Composable
fun StudentCard(
    student: Student,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = if (student.gender == "F") Color(0xFFEC4899) else Color(0xFF3B82F6),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "${student.firstName.take(1)}${student.lastName.take(1)}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${student.firstName} ${student.lastName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Classe : ${student.className} • ${student.parentContact}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val isFullyPaid = student.paidFees >= student.totalFees
                Text(
                    text = if (isFullyPaid) "Frais : Soldés (${student.paidFees.toInt()} FCFA)" else "Reste à payer : ${(student.totalFees - student.paidFees).toInt()} FCFA",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isFullyPaid) Color(0xFF059669) else Color(0xFFDC2626)
                )
            }

            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Modifier", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Supprimer", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun StudentFormDialog(
    title: String,
    classesList: List<String>,
    initialStudent: Student?,
    onDismiss: () -> Unit,
    onSave: (Student) -> Unit
) {
    var firstName by remember { mutableStateOf(initialStudent?.firstName ?: "") }
    var lastName by remember { mutableStateOf(initialStudent?.lastName ?: "") }
    var className by remember { mutableStateOf(initialStudent?.className ?: if (classesList.isNotEmpty()) classesList.first() else "3ème A") }
    var gender by remember { mutableStateOf(initialStudent?.gender ?: "M") }
    var parentContact by remember { mutableStateOf(initialStudent?.parentContact ?: "") }
    var parentPhone by remember { mutableStateOf(initialStudent?.parentPhone ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = firstName,
                    onValueChange = { firstName = it },
                    label = { Text("Prénom(s)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = lastName,
                    onValueChange = { lastName = it },
                    label = { Text("Nom") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = className,
                    onValueChange = { className = it },
                    label = { Text("Classe") },
                    singleLine = true
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Genre : ", fontWeight = FontWeight.Bold)
                    FilterChip(
                        selected = gender == "M",
                        onClick = { gender = "M" },
                        label = { Text("Masculin") }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    FilterChip(
                        selected = gender == "F",
                        onClick = { gender = "F" },
                        label = { Text("Féminin") }
                    )
                }
                OutlinedTextField(
                    value = parentContact,
                    onValueChange = { parentContact = it },
                    label = { Text("Nom du Parent / Tuteur") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = parentPhone,
                    onValueChange = { parentPhone = it },
                    label = { Text("Téléphone du Parent") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (firstName.isNotBlank() && lastName.isNotBlank()) {
                        val student = initialStudent?.copy(
                            firstName = firstName,
                            lastName = lastName,
                            className = className,
                            gender = gender,
                            parentContact = parentContact,
                            parentPhone = parentPhone
                        ) ?: Student(
                            firstName = firstName,
                            lastName = lastName,
                            className = className,
                            gender = gender,
                            birthDate = "2010-01-01",
                            parentContact = parentContact,
                            parentPhone = parentPhone,
                            address = "Abidjan"
                        )
                        onSave(student)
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

@Composable
fun StudentDetailDialog(
    student: Student,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Badge, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Fiche Élève : ${student.firstName} ${student.lastName}")
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("🏫 Classe : ${student.className}", fontWeight = FontWeight.SemiBold)
                Text("👤 Genre : ${if (student.gender == "M") "Masculin" else "Féminin"}")
                Text("🎂 Date de naissance : ${student.birthDate}")
                Text("👨👩👧 Tuteur : ${student.parentContact}")
                Text("📞 Contact Parent : ${student.parentPhone}")
                Text("📍 Adresse : ${student.address}")
                Divider(modifier = Modifier.padding(vertical = 4.dp))
                Text("💰 Total Frais : ${student.totalFees.toInt()} FCFA")
                Text("✅ Payé : ${student.paidFees.toInt()} FCFA", color = Color(0xFF059669), fontWeight = FontWeight.Bold)
                Text("⚠️ Reste à payer : ${(student.totalFees - student.paidFees).toInt()} FCFA", color = Color(0xFFDC2626), fontWeight = FontWeight.Bold)
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Fermer") }
        }
    )
}
