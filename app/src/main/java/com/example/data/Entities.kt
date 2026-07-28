package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class Student(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val firstName: String,
    val lastName: String,
    val className: String,
    val gender: String, // "M" or "F"
    val birthDate: String,
    val parentContact: String,
    val parentPhone: String,
    val address: String,
    val totalFees: Double = 350000.0,
    val paidFees: Double = 200000.0,
    val status: String = "Actif" // "Actif", "Suspendu", "Inscrit"
)

@Entity(tableName = "teachers")
data class Teacher(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val firstName: String,
    val lastName: String,
    val subjects: String, // e.g. "Mathématiques, Physique"
    val phone: String,
    val email: String,
    val monthlySalary: Double = 250000.0,
    val status: String = "Titulaire"
)

@Entity(tableName = "classes")
data class SchoolClass(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String, // e.g. "6ème A", "3ème B", "Terminale S"
    val level: String, // "Collège", "Lycée", "Primaire"
    val mainTeacher: String,
    val roomNumber: String,
    val maxCapacity: Int = 40
)

@Entity(tableName = "grades")
data class Grade(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val studentName: String,
    val className: String,
    val subject: String,
    val term: String, // "1er Trimestre", "2ème Trimestre", "3ème Trimestre"
    val score: Double, // out of 20
    val maxScore: Double = 20.0,
    val coefficient: Int = 2,
    val teacherComment: String = "Bon travail"
)

@Entity(tableName = "attendance")
data class Attendance(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val studentName: String,
    val className: String,
    val date: String, // YYYY-MM-DD
    val status: String, // "Présent", "Absent", "Retard"
    val reason: String = ""
)

@Entity(tableName = "payments")
data class Payment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val studentName: String,
    val className: String,
    val amount: Double,
    val date: String,
    val paymentMethod: String, // "Espèces", "Chèque", "Mobile Money", "Virement"
    val receiptNumber: String,
    val note: String = "Frais de scolarité"
)

@Entity(tableName = "announcements")
data class Announcement(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val date: String,
    val author: String,
    val isImportant: Boolean = false
)

@Entity(tableName = "school_events")
data class SchoolEvent(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val time: String,
    val location: String,
    val description: String,
    val date: String
)
