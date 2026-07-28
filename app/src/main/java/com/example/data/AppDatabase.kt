package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        Student::class,
        Teacher::class,
        SchoolClass::class,
        Grade::class,
        Attendance::class,
        Payment::class,
        Announcement::class,
        SchoolEvent::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun eduDao(): EduDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "edugestion_db"
                )
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Populate sample data on first launch
                        INSTANCE?.let { database ->
                            CoroutineScope(Dispatchers.IO).launch {
                                populateInitialData(database.eduDao())
                            }
                        }
                    }
                })
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }

        private suspend fun populateInitialData(dao: EduDao) {
            // Sample Students
            val s1 = dao.insertStudent(Student(firstName = "Kouassi", lastName = "Jean-Marc", className = "3ème A", gender = "M", birthDate = "14/05/2010", parentContact = "Mme Kouassi", parentPhone = "+225 07 08 12 34 56", address = "Abidjan, Cocody", totalFees = 350000.0, paidFees = 350000.0))
            val s2 = dao.insertStudent(Student(firstName = "Diallo", lastName = "Aïcha", className = "3ème A", gender = "F", birthDate = "22/09/2010", parentContact = "M. Diallo", parentPhone = "+225 05 44 88 99 00", address = "Abidjan, Marcory", totalFees = 350000.0, paidFees = 250000.0))
            val s3 = dao.insertStudent(Student(firstName = "Traoré", lastName = "Sékou", className = "Terminale S", gender = "M", birthDate = "03/01/2007", parentContact = "M. Traoré", parentPhone = "+225 01 02 03 04 05", address = "Abidjan, Yopougon", totalFees = 420000.0, paidFees = 420000.0))
            val s4 = dao.insertStudent(Student(firstName = "Bamba", lastName = "Fatou", className = "Terminale S", gender = "F", birthDate = "18/11/2007", parentContact = "Mme Bamba", parentPhone = "+225 07 99 11 22 33", address = "Abidjan, Riviera", totalFees = 420000.0, paidFees = 200000.0))
            val s5 = dao.insertStudent(Student(firstName = "Koné", lastName = "Ibrahim", className = "6ème B", gender = "M", birthDate = "05/03/2013", parentContact = "M. Koné", parentPhone = "+225 08 77 66 55 44", address = "Abidjan, Treichville", totalFees = 300000.0, paidFees = 150000.0))

            // Sample Teachers
            dao.insertTeacher(Teacher(firstName = "Koffi", lastName = "Emmanuel", subjects = "Mathématiques", phone = "+225 07 45 12 89", email = "koffi.maths@edugestion.com", monthlySalary = 320000.0))
            dao.insertTeacher(Teacher(firstName = "Touré", lastName = "Mariam", subjects = "Français, Histoire-Géo", phone = "+225 05 66 77 88", email = "toure.francais@edugestion.com", monthlySalary = 300000.0))
            dao.insertTeacher(Teacher(firstName = "Diabaté", lastName = "Ousmane", subjects = "Physique-Chimie, SVT", phone = "+225 01 22 33 44", email = "diabate.sciences@edugestion.com", monthlySalary = 340000.0))
            dao.insertTeacher(Teacher(firstName = "N'Guessan", lastName = "Prisca", subjects = "Anglais", phone = "+225 07 11 22 33", email = "nguessan.anglais@edugestion.com", monthlySalary = 290000.0))

            // Sample Classes
            dao.insertClass(SchoolClass(name = "6ème B", level = "Collège", mainTeacher = "M. Koffi Emmanuel", roomNumber = "Salle 101", maxCapacity = 40))
            dao.insertClass(SchoolClass(name = "3ème A", level = "Collège", mainTeacher = "Mme Touré Mariam", roomNumber = "Salle 204", maxCapacity = 35))
            dao.insertClass(SchoolClass(name = "Terminale S", level = "Lycée", mainTeacher = "M. Diabaté Ousmane", roomNumber = "Labo Physique", maxCapacity = 30))

            // Sample Grades
            dao.insertGrade(Grade(studentId = s1, studentName = "Kouassi Jean-Marc", className = "3ème A", subject = "Mathématiques", term = "1er Trimestre", score = 17.5, coefficient = 4, teacherComment = "Excellent niveau, raisonnement très rigoureux."))
            dao.insertGrade(Grade(studentId = s1, studentName = "Kouassi Jean-Marc", className = "3ème A", subject = "Français", term = "1er Trimestre", score = 15.0, coefficient = 3, teacherComment = "Très bon travail écrit et oral."))
            dao.insertGrade(Grade(studentId = s2, studentName = "Diallo Aïcha", className = "3ème A", subject = "Mathématiques", term = "1er Trimestre", score = 14.0, coefficient = 4, teacherComment = "Bonne compréhension générale."))
            dao.insertGrade(Grade(studentId = s3, studentName = "Traoré Sékou", className = "Terminale S", subject = "Physique-Chimie", term = "1er Trimestre", score = 18.0, coefficient = 5, teacherComment = "Remarquable en travaux pratiques!"))

            // Sample Attendance
            dao.insertAttendance(Attendance(studentId = s1, studentName = "Kouassi Jean-Marc", className = "3ème A", date = "2026-07-27", status = "Présent", reason = ""))
            dao.insertAttendance(Attendance(studentId = s2, studentName = "Diallo Aïcha", className = "3ème A", date = "2026-07-27", status = "Retard", reason = "Bouchons de transport"))
            dao.insertAttendance(Attendance(studentId = s5, studentName = "Koné Ibrahim", className = "6ème B", date = "2026-07-26", status = "Absent", reason = "Motif médical avec certificat"))

            // Sample Payments
            dao.insertPayment(Payment(studentId = s1, studentName = "Kouassi Jean-Marc", className = "3ème A", amount = 200000.0, date = "2026-09-05", paymentMethod = "Espèces", receiptNumber = "REC-2026-001", note = "Acompte 1er trimestre"))
            dao.insertPayment(Payment(studentId = s1, studentName = "Kouassi Jean-Marc", className = "3ème A", amount = 150000.0, date = "2026-12-10", paymentMethod = "Mobile Money", receiptNumber = "REC-2026-089", note = "Solde annuel complet"))
            dao.insertPayment(Payment(studentId = s2, studentName = "Diallo Aïcha", className = "3ème A", amount = 250000.0, date = "2026-09-10", paymentMethod = "Chèque", receiptNumber = "REC-2026-014", note = "Inscriptions et 1ère tranche"))

            // Sample Announcements
            dao.insertAnnouncement(Announcement(title = "Réunion Parents-Enseignants", content = "La réunion générale de rentrée aura lieu ce samedi à 09h00 dans le grand amphithéâtre.", date = "27 Juillet 2026", author = "Direction Générale", isImportant = true))
            dao.insertAnnouncement(Announcement(title = "Conseil de Classe du 1er Trimestre", content = "Les enseignants sont priés d'avoir saisi l'ensemble des notes d'ici vendredi 18h.", date = "25 Juillet 2026", author = "Service Pédagogique", isImportant = false))

            // Sample Events
            dao.insertEvent(SchoolEvent(title = "Examens Blancs du BEPC", time = "08:00 - 16:00", location = "Bâtiment B - Salles 201 à 205", description = "Épreuves de Mathématiques et de Français pour toutes les classes de 3ème.", date = "Aujourd'hui"))
            dao.insertEvent(SchoolEvent(title = "Tournoi Sportif Inter-Classes", time = "14:30 - 17:30", location = "Terrain de sport principal", description = "Matchs de Basketball et Football masculin / féminin.", date = "Demain"))
        }
    }
}
