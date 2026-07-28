package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Payment
import com.example.data.Student

@Composable
fun PaymentsView(
    students: List<Student>,
    payments: List<Payment>,
    onAddPayment: (Payment) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedReceipt by remember { mutableStateOf<Payment?>(null) }

    val totalCollected = payments.sumOf { it.amount }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Summary Header Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "💰 Encaissements Scolaires Total",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "${totalCollected.toInt()} FCFA",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Button(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("add_payment_btn")
                ) {
                    Icon(Icons.Default.AddCard, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Nouveau Paiement")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Historique des Reçus & Transcations",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (payments.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Aucun paiement enregistré")
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(payments, key = { it.id }) { payment ->
                    PaymentCard(
                        payment = payment,
                        onClick = { selectedReceipt = payment }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddPaymentDialog(
            students = students,
            onDismiss = { showAddDialog = false },
            onSave = { newPayment ->
                onAddPayment(newPayment)
                showAddDialog = false
            }
        )
    }

    selectedReceipt?.let { payment ->
        ReceiptDialog(
            payment = payment,
            onDismiss = { selectedReceipt = null }
        )
    }
}

@Composable
fun PaymentCard(
    payment: Payment,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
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
                Text(text = payment.studentName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(text = "Reçu Nº : ${payment.receiptNumber} • ${payment.paymentMethod}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                Text(text = "${payment.note} • ${payment.date}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Surface(
                color = Color(0xFFD1FAE5),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "+${payment.amount.toInt()} FCFA",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF047857),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun AddPaymentDialog(
    students: List<Student>,
    onDismiss: () -> Unit,
    onSave: (Payment) -> Unit
) {
    var selectedStudent by remember { mutableStateOf(students.firstOrNull()) }
    var amountText by remember { mutableStateOf("100000") }
    var paymentMethod by remember { mutableStateOf("Mobile Money") }
    var note by remember { mutableStateOf("Frais de scolarité") }

    val methods = listOf("Espèces", "Mobile Money", "Chèque", "Virement")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Enregistrer un paiement") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Sélectionner l'élève :", fontWeight = FontWeight.Bold)
                students.forEach { st ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        RadioButton(selected = selectedStudent?.id == st.id, onClick = { selectedStudent = st })
                        Text("${st.firstName} ${st.lastName} (${st.className})")
                    }
                }

                OutlinedTextField(value = amountText, onValueChange = { amountText = it }, label = { Text("Montant (FCFA)") })

                Text("Mode de règlement :", fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    methods.forEach { method ->
                        FilterChip(
                            selected = paymentMethod == method,
                            onClick = { paymentMethod = method },
                            label = { Text(method, fontSize = 11.sp) }
                        )
                    }
                }

                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Motif / Note sur le reçu") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val st = selectedStudent
                    val amount = amountText.toDoubleOrNull() ?: 0.0
                    if (st != null && amount > 0) {
                        onSave(
                            Payment(
                                studentId = st.id,
                                studentName = "${st.firstName} ${st.lastName}",
                                className = st.className,
                                amount = amount,
                                date = "2026-07-27",
                                paymentMethod = paymentMethod,
                                receiptNumber = "REC-2026-${(100..999).random()}",
                                note = note
                            )
                        )
                    }
                }
            ) {
                Text("Valider & Générer Reçu")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}

@Composable
fun ReceiptDialog(
    payment: Payment,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Receipt, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("REÇU DE PAIEMENT ÉLECTRONIQUE")
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Text("REÇU Nº : ${payment.receiptNumber}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("Date : ${payment.date}", fontSize = 12.sp, color = Color.Gray)
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                Text("Élève : ${payment.studentName}", fontWeight = FontWeight.Bold, color = Color.Black)
                Text("Classe : ${payment.className}", fontSize = 12.sp, color = Color.Black)
                Text("Mode de Paiement : ${payment.paymentMethod}", fontSize = 12.sp, color = Color.Black)
                Text("Motif : ${payment.note}", fontSize = 12.sp, color = Color.Black)
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = Color(0xFFECFDF5),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "MONTANT VERSÉ : ${payment.amount.toInt()} FCFA",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF047857),
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text("Paiement certifié par le Caissier Général / EduGestion", fontSize = 10.sp, color = Color.Gray)
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Partager Reçu")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Fermer") }
        }
    )
}
