package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.EduModule
import com.example.ui.EduViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: EduViewModel,
    onLogout: () -> Unit
) {
    val currentModule by viewModel.currentModule.collectAsState()
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()
    val userRole by viewModel.userRole.collectAsState()
    val username by viewModel.username.collectAsState()
    val schoolProfile by viewModel.schoolProfile.collectAsState()

    val students by viewModel.students.collectAsState()
    val teachers by viewModel.teachers.collectAsState()
    val classes by viewModel.classes.collectAsState()
    val grades by viewModel.grades.collectAsState()
    val attendance by viewModel.attendance.collectAsState()
    val payments by viewModel.payments.collectAsState()
    val announcements by viewModel.announcements.collectAsState()
    val events by viewModel.events.collectAsState()

    val studentQuery by viewModel.studentQuery.collectAsState()
    val selectedClassFilter by viewModel.selectedClassFilter.collectAsState()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    val classesNamesList = remember(classes) { classes.map { it.name }.distinct() }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(300.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(20.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(54.dp),
                        shape = CircleShape,
                        color = Color.White
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_app_icon_1785207061844),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize().padding(4.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = schoolProfile.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "$username ($userRole)",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFA7F3D0)
                    )
                }

                Divider()

                Spacer(modifier = Modifier.height(8.dp))

                EduModule.values().forEach { module ->
                    NavigationDrawerItem(
                        icon = {
                            val icon = when (module) {
                                EduModule.DASHBOARD -> Icons.Default.Dashboard
                                EduModule.STUDENTS -> Icons.Default.People
                                EduModule.TEACHERS -> Icons.Default.School
                                EduModule.CLASSES -> Icons.Default.Class
                                EduModule.GRADES -> Icons.Default.Grade
                                EduModule.ATTENDANCE -> Icons.Default.EventAvailable
                                EduModule.PAYMENTS -> Icons.Default.Payments
                                EduModule.TIMETABLE -> Icons.Default.Schedule
                                EduModule.REPORTS -> Icons.Default.Assessment
                                EduModule.ANNOUNCEMENTS -> Icons.Default.Campaign
                                EduModule.SETTINGS -> Icons.Default.Settings
                            }
                            Icon(icon, contentDescription = null)
                        },
                        label = { Text(module.title, fontWeight = FontWeight.SemiBold) },
                        selected = currentModule == module,
                        onClick = {
                            viewModel.navigateToModule(module)
                            coroutineScope.launch { drawerState.close() }
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Surface(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "EduGestion v1.0 • GARNIER",
                        modifier = Modifier.padding(12.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "EduGestion",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                text = currentModule.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = { coroutineScope.launch { drawerState.open() } },
                            modifier = Modifier.testTag("open_drawer_btn")
                        ) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu Principal")
                        }
                    },
                    actions = {
                        IconButton(onClick = { viewModel.toggleDarkTheme() }) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Thème"
                            )
                        }
                        IconButton(onClick = { viewModel.navigateToModule(EduModule.SETTINGS) }) {
                            Surface(
                                modifier = Modifier.size(32.dp),
                                shape = CircleShape
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_dev_garnier_1785207084722),
                                    contentDescription = "GARNIER",
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            bottomBar = {
                NavigationBar {
                    val bottomNavItems = listOf(
                        EduModule.DASHBOARD to Icons.Default.Dashboard,
                        EduModule.STUDENTS to Icons.Default.People,
                        EduModule.TEACHERS to Icons.Default.School,
                        EduModule.GRADES to Icons.Default.Grade,
                        EduModule.PAYMENTS to Icons.Default.Payments
                    )

                    bottomNavItems.forEach { (module, icon) ->
                        NavigationBarItem(
                            selected = currentModule == module,
                            onClick = { viewModel.navigateToModule(module) },
                            icon = { Icon(icon, contentDescription = module.title) },
                            label = { Text(module.title, fontSize = 10.sp) },
                            modifier = Modifier.testTag("nav_${module.name.lowercase()}")
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentModule) {
                    EduModule.DASHBOARD -> DashboardView(
                        totalStudents = students.size,
                        totalTeachers = teachers.size,
                        totalClasses = classes.size,
                        totalFeesCollected = payments.sumOf { it.amount },
                        announcements = announcements,
                        events = events,
                        onNavigate = { viewModel.navigateToModule(it) }
                    )
                    EduModule.STUDENTS -> StudentsView(
                        students = students,
                        classesList = classesNamesList,
                        searchQuery = studentQuery,
                        selectedClassFilter = selectedClassFilter,
                        onQueryChange = { viewModel.setStudentQuery(it) },
                        onClassFilterChange = { viewModel.setClassFilter(it) },
                        onAddStudent = { viewModel.addStudent(it) },
                        onUpdateStudent = { viewModel.updateStudent(it) },
                        onDeleteStudent = { viewModel.deleteStudent(it) }
                    )
                    EduModule.TEACHERS -> TeachersView(
                        teachers = teachers,
                        onAddTeacher = { viewModel.addTeacher(it) },
                        onDeleteTeacher = { viewModel.deleteTeacher(it) }
                    )
                    EduModule.CLASSES -> ClassesView(
                        classes = classes,
                        onAddClass = { viewModel.addClass(it) }
                    )
                    EduModule.GRADES -> GradesAndBulletinsView(
                        students = students,
                        grades = grades,
                        onAddGrade = { viewModel.addGrade(it) }
                    )
                    EduModule.ATTENDANCE -> AttendanceView(
                        students = students,
                        attendanceList = attendance,
                        onAddAttendance = { viewModel.addAttendance(it) }
                    )
                    EduModule.PAYMENTS -> PaymentsView(
                        students = students,
                        payments = payments,
                        onAddPayment = { viewModel.addPayment(it) }
                    )
                    EduModule.TIMETABLE -> TimetableAndExamsView(events = events)
                    EduModule.REPORTS -> GradesAndBulletinsView(
                        students = students,
                        grades = grades,
                        onAddGrade = { viewModel.addGrade(it) }
                    )
                    EduModule.ANNOUNCEMENTS -> AnnouncementsView(
                        announcements = announcements,
                        onAddAnnouncement = { viewModel.addAnnouncement(it) }
                    )
                    EduModule.SETTINGS -> SettingsView(
                        schoolProfile = schoolProfile,
                        isDarkTheme = isDarkTheme,
                        onToggleDarkTheme = { viewModel.toggleDarkTheme() },
                        onLogout = onLogout,
                        onUpdateProfile = { viewModel.updateSchoolProfile(it) }
                    )
                }
            }
        }
    }
}
