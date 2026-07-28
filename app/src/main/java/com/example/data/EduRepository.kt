package com.example.data

import kotlinx.coroutines.flow.Flow

class EduRepository(private val dao: EduDao) {
    val allStudents: Flow<List<Student>> = dao.getAllStudents()
    val allTeachers: Flow<List<Teacher>> = dao.getAllTeachers()
    val allClasses: Flow<List<SchoolClass>> = dao.getAllClasses()
    val allGrades: Flow<List<Grade>> = dao.getAllGrades()
    val allAttendance: Flow<List<Attendance>> = dao.getAllAttendance()
    val allPayments: Flow<List<Payment>> = dao.getAllPayments()
    val allAnnouncements: Flow<List<Announcement>> = dao.getAllAnnouncements()
    val allEvents: Flow<List<SchoolEvent>> = dao.getAllEvents()

    suspend fun insertStudent(student: Student) = dao.insertStudent(student)
    suspend fun updateStudent(student: Student) = dao.updateStudent(student)
    suspend fun deleteStudent(student: Student) = dao.deleteStudent(student)

    suspend fun insertTeacher(teacher: Teacher) = dao.insertTeacher(teacher)
    suspend fun updateTeacher(teacher: Teacher) = dao.updateTeacher(teacher)
    suspend fun deleteTeacher(teacher: Teacher) = dao.deleteTeacher(teacher)

    suspend fun insertClass(schoolClass: SchoolClass) = dao.insertClass(schoolClass)

    suspend fun insertGrade(grade: Grade) = dao.insertGrade(grade)

    suspend fun insertAttendance(attendance: Attendance) = dao.insertAttendance(attendance)

    suspend fun insertPayment(payment: Payment) = dao.insertPayment(payment)

    suspend fun insertAnnouncement(announcement: Announcement) = dao.insertAnnouncement(announcement)

    suspend fun insertEvent(event: SchoolEvent) = dao.insertEvent(event)
}
