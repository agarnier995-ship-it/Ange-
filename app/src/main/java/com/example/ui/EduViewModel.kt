package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class EduModule(val title: String, val iconName: String) {
    DASHBOARD("Tableau de bord", "dashboard"),
    STUDENTS("Élèves", "people"),
    TEACHERS("Enseignants", "school"),
    CLASSES("Classes", "class"),
    GRADES("Notes & Moyennes", "grade"),
    ATTENDANCE("Présences", "event_available"),
    PAYMENTS("Paiements", "payments"),
    TIMETABLE("Emploi du temps", "schedule"),
    REPORTS("Bulletins & Rapports", "assessment"),
    ANNOUNCEMENTS("Annonces", "campaign"),
    SETTINGS("Paramètres", "settings")
}

data class SchoolProfile(
    val name: String = "Lycée Excellence EduGestion",
    val address: String = "Avenue de l'Éducation, Cocody, Abidjan",
    val phone: String = "+225 27 22 44 55 66",
    val email: String = "contact@lycee-edugestion.ci",
    val directorName: String = "Dr. GARNIER Augustin",
    val academicYear: String = "2025 - 2026"
)

class EduViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: EduRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = EduRepository(database.eduDao())
    }

    val students: StateFlow<List<Student>> = repository.allStudents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val teachers: StateFlow<List<Teacher>> = repository.allTeachers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val classes: StateFlow<List<SchoolClass>> = repository.allClasses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val grades: StateFlow<List<Grade>> = repository.allGrades
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val attendance: StateFlow<List<Attendance>> = repository.allAttendance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val payments: StateFlow<List<Payment>> = repository.allPayments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val announcements: StateFlow<List<Announcement>> = repository.allAnnouncements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val events: StateFlow<List<SchoolEvent>> = repository.allEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI state
    private val _currentModule = MutableStateFlow(EduModule.DASHBOARD)
    val currentModule: StateFlow<EduModule> = _currentModule.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _selectedLanguage = MutableStateFlow("Français")
    val selectedLanguage: StateFlow<String> = _selectedLanguage.asStateFlow()

    private val _userRole = MutableStateFlow("Directeur General")
    val userRole: StateFlow<String> = _userRole.asStateFlow()

    private val _username = MutableStateFlow("GARNIER")
    val username: StateFlow<String> = _username.asStateFlow()

    private val _schoolProfile = MutableStateFlow(SchoolProfile())
    val schoolProfile: StateFlow<SchoolProfile> = _schoolProfile.asStateFlow()

    private val _studentQuery = MutableStateFlow("")
    val studentQuery: StateFlow<String> = _studentQuery.asStateFlow()

    private val _selectedClassFilter = MutableStateFlow("Toutes")
    val selectedClassFilter: StateFlow<String> = _selectedClassFilter.asStateFlow()

    fun navigateToModule(module: EduModule) {
        _currentModule.value = module
    }

    fun toggleDarkTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    fun setLanguage(lang: String) {
        _selectedLanguage.value = lang
    }

    fun setStudentQuery(query: String) {
        _studentQuery.value = query
    }

    fun setClassFilter(className: String) {
        _selectedClassFilter.value = className
    }

    fun updateSchoolProfile(newProfile: SchoolProfile) {
        _schoolProfile.value = newProfile
    }

    // CRUD actions
    fun addStudent(student: Student) {
        viewModelScope.launch {
            repository.insertStudent(student)
        }
    }

    fun updateStudent(student: Student) {
        viewModelScope.launch {
            repository.updateStudent(student)
        }
    }

    fun deleteStudent(student: Student) {
        viewModelScope.launch {
            repository.deleteStudent(student)
        }
    }

    fun addTeacher(teacher: Teacher) {
        viewModelScope.launch {
            repository.insertTeacher(teacher)
        }
    }

    fun updateTeacher(teacher: Teacher) {
        viewModelScope.launch {
            repository.updateTeacher(teacher)
        }
    }

    fun deleteTeacher(teacher: Teacher) {
        viewModelScope.launch {
            repository.deleteTeacher(teacher)
        }
    }

    fun addClass(schoolClass: SchoolClass) {
        viewModelScope.launch {
            repository.insertClass(schoolClass)
        }
    }

    fun addGrade(grade: Grade) {
        viewModelScope.launch {
            repository.insertGrade(grade)
        }
    }

    fun addAttendance(att: Attendance) {
        viewModelScope.launch {
            repository.insertAttendance(att)
        }
    }

    fun addPayment(payment: Payment) {
        viewModelScope.launch {
            // Also update student's paid fees in Room
            repository.insertPayment(payment)
            val currentStudents = students.value
            val student = currentStudents.find { it.id == payment.studentId }
            if (student != null) {
                repository.updateStudent(student.copy(paidFees = student.paidFees + payment.amount))
            }
        }
    }

    fun addAnnouncement(announcement: Announcement) {
        viewModelScope.launch {
            repository.insertAnnouncement(announcement)
        }
    }
}
