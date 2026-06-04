package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.rememberAsyncImagePainter
import com.example.data.*
import com.example.ui.IqraViewModel
import com.example.ui.IqraViewModelFactory
import com.example.ui.theme.*
import java.util.Locale

class MainActivity : ComponentActivity() {

    private val viewModel: IqraViewModel by viewModels {
        IqraViewModelFactory(application)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                // Outer controller to handle edge-to-edge drawing under status and navigation bars
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        IqraBottomNavigation(viewModel = viewModel)
                    },
                    containerColor = MaterialTheme.colorScheme.background
                ) { innerPadding ->
                    IqraMainContent(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun IqraHeader(
    role: UserRole,
    onNotificationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(IqraGreen)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Institutional Brand Title & Subtitle (High Density, compact styling)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_iqra_logo_1780585518550),
                    contentDescription = "IQRA Education System Logo",
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
                Column {
                    Text(
                        text = "IQRA Education System",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.25).sp
                    )
                    Text(
                        text = "ERP PORTAL • ${role.name.uppercase(Locale.US)}",
                        color = Color(0xFFD1FAE5), // emerald-100 equivalent
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.sp
                    )
                }
            }

            // Quick Badged Action Buttons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconButton(
                    onClick = onNotificationClick,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        // Alert Badge indicators
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .align(Alignment.TopEnd)
                                .background(Color(0xFFEF4444), CircleShape)
                                .border(1.5.dp, Color.White, CircleShape)
                        )
                    }
                }

                // Avatar Photo with dynamic high-density border
                Image(
                    painter = rememberAsyncImagePainter(
                        model = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=100&q=80"
                    ),
                    contentDescription = "User Profile Avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .border(BorderStroke(2.dp, Color.White.copy(alpha = 0.3f)), CircleShape)
                )
            }
        }
    }
}

@Composable
fun IqraBottomNavigation(
    viewModel: IqraViewModel,
    modifier: Modifier = Modifier
) {
    val currentRole by viewModel.currentRole.collectAsStateWithLifecycle()

    NavigationBar(
        modifier = modifier
            .navigationBarsPadding()
            .drawBehind {
                // Top border line - slate-100 equivalent (#F1F5F9)
                drawLine(
                    color = Color(0xFFF1F5F9),
                    start = androidx.compose.ui.geometry.Offset(0f, 0f),
                    end = androidx.compose.ui.geometry.Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx()
                )
            },
        containerColor = Color.White,
        tonalElevation = 0.dp
    ) {
        NavigationBarItem(
            selected = currentRole == UserRole.Admin,
            onClick = { viewModel.selectRole(UserRole.Admin) },
            icon = { Icon(Icons.Default.Home, contentDescription = "Home", modifier = Modifier.size(20.dp)) },
            label = { Text("Home", fontWeight = FontWeight.Bold, fontSize = 10.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = IqraGreen,
                selectedTextColor = IqraGreen,
                unselectedIconColor = Color(0xFF64748B),
                unselectedTextColor = Color(0xFF64748B),
                indicatorColor = EmeraldLight
            ),
            modifier = Modifier.testTag("nav_admin_btn")
        )
        NavigationBarItem(
            selected = currentRole == UserRole.Teacher,
            onClick = { viewModel.selectRole(UserRole.Teacher) },
            icon = { Icon(Icons.Default.School, contentDescription = "Teacher", modifier = Modifier.size(20.dp)) },
            label = { Text("Teachers", fontWeight = FontWeight.Bold, fontSize = 10.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = IqraGreen,
                selectedTextColor = IqraGreen,
                unselectedIconColor = Color(0xFF64748B),
                unselectedTextColor = Color(0xFF64748B),
                indicatorColor = EmeraldLight
            ),
            modifier = Modifier.testTag("nav_teacher_btn")
        )
        NavigationBarItem(
            selected = currentRole == UserRole.Accountant,
            onClick = { viewModel.selectRole(UserRole.Accountant) },
            icon = { Icon(Icons.Default.Receipt, contentDescription = "Finance", modifier = Modifier.size(20.dp)) },
            label = { Text("Finance", fontWeight = FontWeight.Bold, fontSize = 10.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = IqraGreen,
                selectedTextColor = IqraGreen,
                unselectedIconColor = Color(0xFF64748B),
                unselectedTextColor = Color(0xFF64748B),
                indicatorColor = EmeraldLight
            ),
            modifier = Modifier.testTag("nav_finance_btn")
        )
        NavigationBarItem(
            selected = currentRole == UserRole.Parent,
            onClick = { viewModel.selectRole(UserRole.Parent) },
            icon = { Icon(Icons.Default.People, contentDescription = "Parent", modifier = Modifier.size(20.dp)) },
            label = { Text("Profile", fontWeight = FontWeight.Bold, fontSize = 10.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = IqraGreen,
                selectedTextColor = IqraGreen,
                unselectedIconColor = Color(0xFF64748B),
                unselectedTextColor = Color(0xFF64748B),
                indicatorColor = EmeraldLight
            ),
            modifier = Modifier.testTag("nav_parent_btn")
        )
    }
}

@Composable
fun IqraMainContent(
    viewModel: IqraViewModel,
    modifier: Modifier = Modifier
) {
    val currentRole by viewModel.currentRole.collectAsStateWithLifecycle()
    val activeScreen by viewModel.activeScreen.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Listeners for successful DB updates and UI notifications
    LaunchedEffect(Unit) {
        viewModel.admissionSuccess.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.feeCollectionSuccess.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }

    var showNotificationsDialog by remember { mutableStateOf(false) }

    if (showNotificationsDialog) {
        AlertDialog(
            onDismissRequest = { showNotificationsDialog = false },
            title = { Text("ERP System Notifications", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Info, contentDescription = "Info", tint = IqraGreen)
                        Text("Class Daily Registries generated for Thursday.", fontSize = 14.sp)
                    }
                    Divider()
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Info, contentDescription = "Info", tint = RoseDark)
                        Text("Fee alerts dispatched to 2 recent defaulters.", fontSize = 14.sp)
                    }
                    Divider()
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Check, contentDescription = "Done", tint = IqraGreen)
                        Text("Database local backups complete.", fontSize = 14.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotificationsDialog = false }) {
                    Text("Close", color = IqraGreen, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        IqraHeader(
            role = currentRole,
            onNotificationClick = { showNotificationsDialog = true }
        )

        AnimatedContent(
            targetState = currentRole,
            transitionSpec = {
                fadeIn(animationSpec = spring()) togetherWith fadeOut(animationSpec = spring())
            },
            label = "RoleViews"
        ) { role ->
            when (role) {
                UserRole.Admin -> AdminDashboard(viewModel = viewModel)
                UserRole.Teacher -> TeacherHub(viewModel = viewModel)
                UserRole.Accountant -> FinanceManager(viewModel = viewModel)
                UserRole.Parent -> ParentPortal(viewModel = viewModel)
                else -> AdminDashboard(viewModel = viewModel)
            }
        }
    }
}

// ==========================================
// 1. ADMIN DASHBOARD SCREEN
// ==========================================
@Composable
fun AdminDashboard(
    viewModel: IqraViewModel,
    modifier: Modifier = Modifier
) {
    val activeScreen by viewModel.activeScreen.collectAsStateWithLifecycle()

    AnimatedContent(
        targetState = activeScreen,
        transitionSpec = {
            slideInHorizontally { width -> width / 3 } + fadeIn() togetherWith
                    slideOutHorizontally { width -> -width / 3 } + fadeOut()
        },
        label = "AdminScreens"
    ) { screen ->
        when (screen) {
            "dashboard" -> AdminMainPane(viewModel = viewModel)
            "admission" -> StudentAdmissionForm(
                onBack = { viewModel.selectScreen("dashboard") },
                onSubmit = { name, father, cls, sec, phone, gender, bForm, dob ->
                    viewModel.submitAdmission(name, father, cls, sec, phone, gender, bForm, dob)
                }
            )
            "attendance" -> MarkAttendanceScreen(
                viewModel = viewModel,
                onBack = { viewModel.selectScreen("dashboard") }
            )
            else -> AdminMainPane(viewModel = viewModel)
        }
    }
}

@Composable
fun AdminMainPane(
    viewModel: IqraViewModel,
    modifier: Modifier = Modifier
) {
    val totalStudents by viewModel.totalStudentsCount.collectAsStateWithLifecycle()
    val activeTeachers by viewModel.activeTeachersCount.collectAsStateWithLifecycle()
    val collectedPercentage by viewModel.collectedPercentage.collectAsStateWithLifecycle()
    val attendanceToday by viewModel.attendanceTodayPercentage.collectAsStateWithLifecycle()
    val challanList by viewModel.challans.collectAsStateWithLifecycle()

    // Calculate unpaid defaulters dynamically from the DB challans
    val defaulters = remember(challanList) {
        challanList.filter { it.status == FeeStatus.Unpaid && (it.monthYear == "2026-05" || it.monthYear == "2026-06") }
            .distinctBy { it.studentId }
            .take(5)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CrispSlateIce)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Core Statistics Cards (Grid Stacked layout for mobile viewports - High Density)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    StatCard(
                        title = "Students",
                        value = String.format(Locale.US, "%,d", totalStudents),
                        subtitle = "Active Growth",
                        icon = Icons.Default.People,
                        color = EmeraldLight,
                        tint = IqraGreen,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Teachers",
                        value = activeTeachers.toString(),
                        subtitle = "Faculty Staff",
                        icon = Icons.Default.School,
                        color = SkyLight,
                        tint = IqraBlue,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    StatCard(
                        title = "Revenue",
                        value = collectedPercentage,
                        subtitle = "May Invoices",
                        icon = Icons.Default.AccountBalanceWallet,
                        color = Color(0xFFFEF3C7), // Amber 50
                        tint = Color(0xFFD97706),   // Amber 600
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Attendance",
                        value = attendanceToday,
                        subtitle = "Class Average",
                        icon = Icons.Default.DateRange,
                        color = RoseLight,
                        tint = RoseDark,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Quick Admin Action Buttons - Administrative Functions
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "ADMINISTRATIVE FUNCTIONS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF94A3B8), // slate-400 equivalent
                        letterSpacing = 1.5.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.SpaceAround,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        QuickActionItem(
                            title = "Admission",
                            icon = Icons.Default.PersonAdd,
                            color = EmeraldLight,
                            tint = IqraGreen,
                            onClick = { viewModel.selectScreen("admission") },
                            modifier = Modifier.testTag("action_admission")
                        )
                        QuickActionItem(
                            title = "Attendance",
                            icon = Icons.Default.DateRange,
                            color = SkyLight,
                            tint = IqraBlue,
                            onClick = { viewModel.selectScreen("attendance") },
                            modifier = Modifier.testTag("action_attendance")
                        )
                        QuickActionItem(
                            title = "Challan Setup",
                            icon = Icons.Default.Receipt,
                            color = Color(0xFFFEF3C7),
                            tint = Color(0xFFD97706),
                            onClick = { viewModel.selectRole(UserRole.Accountant) },
                            modifier = Modifier.testTag("action_challan")
                        )
                    }
                }
            }
        }

        // Recent Defaulters Header
        item {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "RECENT FEE DEFAULTERS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF94A3B8), // slate-400
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "VIEW LEDGER",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0284C7), // sky-600
                    modifier = Modifier.clickable { viewModel.selectRole(UserRole.Accountant) }
                )
            }
        }

        if (defaulters.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFF1F5F9))
                ) {
                    Box(
                        modifier = Modifier.padding(24.dp).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No pending challans. All fees collected!",
                            color = Color.Gray,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        } else {
            items(defaulters) { invoice ->
                DefaulterCard(invoice = invoice, onCollect = {
                    viewModel.collectFee(invoice.id, invoice.studentName, invoice.totalAmount)
                })
            }
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
        modifier = modifier
            .testTag("stat_${title.lowercase()}")
            .clickable { /* tap feedback micro-transitions */ }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(color, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon, 
                    contentDescription = title, 
                    tint = tint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(verticalArrangement = Arrangement.Center) {
                Text(
                    text = title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF64748B) // slate-500 equivalent
                )
                Text(
                    text = value,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A), // slate-900 equivalent
                    letterSpacing = (-0.15).sp
                )
                if (subtitle.isNotEmpty()) {
                    Text(
                        text = subtitle,
                        fontSize = 9.sp,
                        color = Color(0xFF94A3B8) // slate-400 equivalent
                    )
                }
            }
        }
    }
}

@Composable
fun QuickActionItem(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(color, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon, 
                contentDescription = title, 
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF334155) // slate-700 equivalent
        )
    }
}

@Composable
fun DefaulterCard(
    invoice: FeeChallanWithDetails,
    onCollect: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .drawBehind {
                    // Rose left border accent - 4dp in width
                    drawRect(
                        color = Color(0xFFEF4444),
                        size = this.size.copy(width = 4.dp.toPx())
                    )
                }
                .padding(start = 14.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = invoice.studentName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B), // slate-800 equivalent
                        letterSpacing = (-0.15).sp
                    )
                    Text(
                        text = "${invoice.className} (${invoice.section}) • Roll #${invoice.grNo.replace("GR-", "")}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF94A3B8) // slate-400 equivalent
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFFFF1F2), RoundedCornerShape(8.dp)) // rose-50 equivalent
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Rs. ${String.format(Locale.US, "%,.0f", invoice.totalAmount)}",
                                color = Color(0xFFE11D48), // rose-600 equivalent
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "${invoice.monthYear} Invoice",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF94A3B8), // slate-400 equivalent
                            modifier = Modifier.padding(top = 1.dp)
                        )
                    }

                    Button(
                        onClick = onCollect,
                        colors = ButtonDefaults.buttonColors(containerColor = IqraGreen),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier.height(30.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Pay", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ==========================================
// 2. NEW ADMISSION ONLINE FORM SCREEN
// ==========================================
@Composable
fun StudentAdmissionForm(
    onBack: () -> Unit,
    onSubmit: (fullName: String, fatherName: String, className: String, section: String, phone: String, gender: String, bForm: String, dob: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var fullName by remember { mutableStateOf("") }
    var fatherName by remember { mutableStateOf("") }
    var className by remember { mutableStateOf("Class 9") }
    var section by remember { mutableStateOf("A") }
    var phoneNumber by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Male") }
    var bForm by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }

    val classesOptions = listOf("Play Group", "Nursery", "Class 7", "Class 9", "Matric")
    val sectionsOptions = listOf("A", "B")

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = IqraGreen)
                    }
                    Text(
                        text = "New Admission Form",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = IqraGreen
                    )
                }
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                }
            }
            Divider()
        }

        item {
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("Student Full Name") },
                placeholder = { Text("e.g. Asif Khan") },
                modifier = Modifier.fillMaxWidth().testTag("input_student_name"),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = IqraGreen,
                    focusedLabelColor = IqraGreen
                )
            )
        }

        item {
            OutlinedTextField(
                value = fatherName,
                onValueChange = { fatherName = it },
                label = { Text("Father's Full Name") },
                placeholder = { Text("e.g. Amir Khan") },
                modifier = Modifier.fillMaxWidth().testTag("input_father_name"),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = IqraGreen,
                    focusedLabelColor = IqraGreen
                )
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Class", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    // Simple select representation using visual rows
                    Row(
                        modifier = Modifier
                            .horizontalScroll(rememberScrollState())
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        classesOptions.forEach { cls ->
                            FilterChip(
                                selected = className == cls,
                                onClick = { className = cls },
                                label = { Text(cls, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldLight,
                                    selectedLabelColor = IqraGreen
                                )
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Section", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                        sectionsOptions.forEach { sec ->
                            FilterChip(
                                selected = section == sec,
                                onClick = { section = sec },
                                label = { Text("Sec $sec") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldLight,
                                    selectedLabelColor = IqraGreen
                                )
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text("Gender", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                        listOf("Male", "Female").forEach { g ->
                            FilterChip(
                                selected = gender == g,
                                onClick = { gender = g },
                                label = { Text(g) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldLight,
                                    selectedLabelColor = IqraGreen
                                )
                            )
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { phoneNumber = it },
                label = { Text("Parent Mobile Number") },
                placeholder = { Text("03xx-xxxxxxx") },
                modifier = Modifier.fillMaxWidth().testTag("input_phone"),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = IqraGreen,
                    focusedLabelColor = IqraGreen
                )
            )
        }

        item {
            OutlinedTextField(
                value = bForm,
                onValueChange = { bForm = it },
                label = { Text("CNIC / B-Form Number (Optional)") },
                placeholder = { Text("17301-xxxxxxx-x") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = IqraGreen,
                    focusedLabelColor = IqraGreen
                )
            )
        }

        item {
            OutlinedTextField(
                value = dob,
                onValueChange = { dob = it },
                label = { Text("Date of Birth") },
                placeholder = { Text("YYYY-MM-DD") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = IqraGreen,
                    focusedLabelColor = IqraGreen
                )
            )
        }

        item {
            Button(
                onClick = {
                    if (fullName.isNotBlank() && fatherName.isNotBlank() && phoneNumber.isNotBlank()) {
                        onSubmit(fullName, fatherName, className, section, phoneNumber, gender, bForm, dob)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = IqraGreen),
                enabled = fullName.isNotBlank() && fatherName.isNotBlank() && phoneNumber.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_admission"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Submit Student Admission Data", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

// ==========================================
// 3. DAILY ATTENDANCE MARKING SCREEN
// ==========================================
@Composable
fun MarkAttendanceScreen(
    viewModel: IqraViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val classesInSchool by viewModel.classes.collectAsStateWithLifecycle()
    val selectedClassId by viewModel.selectedClassId.collectAsStateWithLifecycle()
    val studentsToMark by viewModel.attendanceStudents.collectAsStateWithLifecycle()
    val markingMap by viewModel.attendanceMarkingMap.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = IqraGreen)
                    }
                    Text(
                        text = "Mark Daily Attendance",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = IqraGreen
                    )
                }
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Gray)
                }
            }
            Divider()
        }

        // Horizontal filter class selector
        item {
            Text("Select Class Ledger", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = selectedClassId == null,
                    onClick = { viewModel.selectClassId(null) },
                    label = { Text("Class 9-A") }
                )
                classesInSchool.forEach { cls ->
                    FilterChip(
                        selected = selectedClassId == cls.id,
                        onClick = { viewModel.selectClassId(cls.id) },
                        label = { Text("${cls.className} (${cls.section})") }
                    )
                }
            }
        }

        item {
            Text(
                text = "Class Registry List:",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = DeepDarkSlate
            )
        }

        items(studentsToMark) { student ->
            val status = markingMap[student.id] ?: AttendanceStatus.Present

            Card(
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFEDF2F7)),
                colors = CardDefaults.cardColors(containerColor = CrispSlateIce),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = student.fullName,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepDarkSlate
                        )
                        Text(
                            text = "GR Registry No: ${student.grNo}",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        // Present (P)
                        Button(
                            onClick = { viewModel.markStudentAttendance(student.id, AttendanceStatus.Present) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (status == AttendanceStatus.Present) IqraGreen else Color(0xFFE2E8F0)
                            ),
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.size(34.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                "P",
                                color = if (status == AttendanceStatus.Present) Color.White else DeepDarkSlate,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Absent (A)
                        Button(
                            onClick = { viewModel.markStudentAttendance(student.id, AttendanceStatus.Absent) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (status == AttendanceStatus.Absent) Color(0xFFEF4444) else Color(0xFFE2E8F0)
                            ),
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.size(34.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                "A",
                                color = if (status == AttendanceStatus.Absent) Color.White else DeepDarkSlate,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Leave (L)
                        Button(
                            onClick = { viewModel.markStudentAttendance(student.id, AttendanceStatus.Leave) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (status == AttendanceStatus.Leave) Color(0xFFF59E0B) else Color(0xFFE2E8F0)
                            ),
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.size(34.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                "L",
                                color = if (status == AttendanceStatus.Leave) Color.White else DeepDarkSlate,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = { viewModel.submitDailyAttendance() },
                colors = ButtonDefaults.buttonColors(containerColor = IqraGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save Attendance Ledger & Dispatch Alerts", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ==========================================
// 4. TEACHER HUB VIEW
// ==========================================
@Composable
fun TeacherHub(
    viewModel: IqraViewModel,
    modifier: Modifier = Modifier
) {
    val smsLogs by viewModel.smsLogs.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CrispSlateIce)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Teacher Profile banner
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = IqraGreen),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .background(Color.White.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.School, contentDescription = "Teacher", tint = Color.White)
                        }
                        Column {
                            Text(
                                text = "Welcome back, Teacher Studio",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Designation: Senior Science In-Charge",
                                color = Color(0xFFA7F3D0),
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // Quick classroom marking shortcut
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        viewModel.selectClassId(null)
                        viewModel.selectScreen("attendance")
                        // Switch active screen inside admin container or simulate here
                        viewModel.selectRole(UserRole.Admin)
                    }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(EmeraldLight, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.DateRange, contentDescription = "Date", tint = IqraGreen)
                        }
                        Column {
                            Text(
                                text = "Daily Registry Entry",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepDarkSlate
                            )
                            Text(
                                text = "Mark Class 9-A attendance for today",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }
                    Icon(Icons.Default.ArrowForward, contentDescription = "Open", tint = Color.LightGray)
                }
            }
        }

        // Alert pipeline monitor (Active Simulation Webhook Log)
        item {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "TELECOM INTEGRATION ALERTS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.Gray,
                    letterSpacing = 1.sp
                )
                Box(
                    modifier = Modifier
                        .background(EmeraldLight, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "WEBHOOK ONLINE",
                        color = IqraGreen,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        if (smsLogs.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Alert",
                            tint = Color.LightGray,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No alerts sent today.",
                            color = Color.Gray,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Absent student markings trigger WhatsApp notifications automatically.",
                            color = Color.Gray,
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(smsLogs) { log ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFEDF2F7)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Recipient: ${log.recipient}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = IqraBlue
                            )
                            Text(
                                text = log.timestamp,
                                fontSize = 10.sp,
                                color = Color.Gray
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = log.message,
                            fontSize = 12.sp,
                            color = DeepDarkSlate,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// 5. FINANCE MANAGER SCREEN (ACCOUNTANT)
// ==========================================
@Composable
fun FinanceManager(
    viewModel: IqraViewModel,
    modifier: Modifier = Modifier
) {
    val billList by viewModel.challans.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val collectedPercentage by viewModel.collectedPercentage.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CrispSlateIce)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Finance Header Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)), // amber-50
                border = BorderStroke(1.dp, Color(0xFFFCD34D)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Accountant Console",
                            color = Color(0xFF92400E), // Amber 800
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Collected Fee Efficiency: $collectedPercentage",
                            color = Color(0xFFB45309), // Amber 700
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = "Wallet",
                            tint = Color(0xFFD97706)
                        )
                    }
                }
            }
        }

        // Ledger Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.Gray) },
                placeholder = { Text("Search Students, GR#, or Month (e.g. 2026-05)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("finance_search"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = IqraGreen,
                    focusedLabelColor = IqraGreen
                )
            )
        }

        item {
            Text(
                text = "FEE INVOICES LEDGER",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Gray,
                letterSpacing = 1.sp
            )
        }

        items(billList) { invoice ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFF1F5F9)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Text(
                                text = invoice.studentName,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E293B), // slate-800 equivalent
                                letterSpacing = (-0.15).sp
                            )
                            Text(
                                text = "${invoice.className} (${invoice.section}) • GR No: ${invoice.grNo}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF94A3B8) // slate-400 equivalent
                            )
                            Text(
                                text = "Emergency Contact: ${invoice.emergencyContact}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF94A3B8), // slate-400 equivalent
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Rs. ${String.format(Locale.US, "%,.0f", invoice.totalAmount)}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A) // slate-900 equivalent
                            )
                            Text(
                                text = "Invoice: ${invoice.monthYear}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF94A3B8) // slate-400 equivalent
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(
                                        color = if (invoice.status == FeeStatus.Paid) IqraGreen else Color(0xFFEF4444), // rose-500 equivalent
                                        shape = CircleShape
                                    )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = invoice.status.name.uppercase(Locale.US),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (invoice.status == FeeStatus.Paid) IqraGreen else Color(0xFFEF4444) // rose-500 equivalent
                            )
                        }

                        if (invoice.status == FeeStatus.Unpaid) {
                            Button(
                                onClick = {
                                    viewModel.collectFee(invoice.id, invoice.studentName, invoice.totalAmount)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = IqraGreen),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                                modifier = Modifier.height(30.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Collect Payment", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Text(
                                text = "Paid on: ${invoice.paidDate ?: "N/A"}",
                                fontSize = 11.sp,
                                color = Color(0xFF64748B), // slate-500 equivalent
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 6. PARENT PORTAL CONSOLE SCREEN
// ==========================================
@Composable
fun ParentPortal(
    viewModel: IqraViewModel,
    modifier: Modifier = Modifier
) {
    val studentList by viewModel.students.collectAsStateWithLifecycle()
    var selectedStudentId by remember { mutableStateOf<Int?>(null) }

    val details: StudentWithDetails? by viewModel.getStudentDetails(selectedStudentId ?: 1).collectAsStateWithLifecycle(initialValue = null)
    val attendanceLogs: List<StudentAttendanceEntity> by viewModel.getAttendanceForStudent(selectedStudentId ?: 1).collectAsStateWithLifecycle(initialValue = emptyList())
    val parentChallans: List<FeeChallanWithDetails> by viewModel.getChallansForStudent(selectedStudentId ?: 1).collectAsStateWithLifecycle(initialValue = emptyList())

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CrispSlateIce)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Dropdown Student selector representation
        item {
            Text(
                text = "Select Child Profile",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Gray,
                letterSpacing = 1.sp
            )
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                studentList.forEach { student ->
                    FilterChip(
                        selected = selectedStudentId == student.id,
                        onClick = { selectedStudentId = student.id },
                        label = { Text(student.fullName) }
                    )
                }
            }
        }

        // Profile summary card
        item {
            details?.let { std ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = rememberAsyncImagePainter(model = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?auto=format&fit=crop&w=150&q=80"),
                                contentDescription = std.fullName,
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, IqraGreen, CircleShape)
                            )
                            Column {
                                Text(
                                    text = std.fullName,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DeepDarkSlate
                                )
                                Text(
                                    text = "${std.className} (${std.section}) • GR No: ${std.grNo}",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Divider()
                        Spacer(modifier = Modifier.height(10.dp))

                        // Additional information
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Home, contentDescription = "Address", tint = Color.Gray, modifier = Modifier.size(16.dp))
                            Text(text = std.address, fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }

        // Tab views for Parent: Billing list & Attendance logs
        item {
            Text(
                text = "ATTENDANCE CALENDAR STATS",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Gray,
                letterSpacing = 1.sp
            )
        }

        if (attendanceLogs.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Box(modifier = Modifier.padding(20.dp), contentAlignment = Alignment.Center) {
                        Text("No attendance logs recorded for selected student.", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
        } else {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    attendanceLogs.forEach { log ->
                        Card(
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Color(0xFFEDF2F7)),
                            colors = CardDefaults.cardColors(
                                containerColor = when (log.status) {
                                    AttendanceStatus.Present -> EmeraldLight
                                    AttendanceStatus.Absent -> RoseLight
                                    AttendanceStatus.Leave -> Color(0xFFFEF3C7)
                                    else -> CrispSlateIce
                                }
                            ),
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = log.date.replace("2026-", ""),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DeepDarkSlate
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = log.status.name.uppercase(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = when (log.status) {
                                        AttendanceStatus.Present -> IqraGreen
                                        AttendanceStatus.Absent -> RoseDark
                                        AttendanceStatus.Leave -> Color(0xFFD97706)
                                        else -> Color.Gray
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "BILLING ASSIGNMENT CHALLANS",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Gray,
                letterSpacing = 1.sp
            )
        }

        if (parentChallans.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Box(modifier = Modifier.padding(20.dp), contentAlignment = Alignment.Center) {
                        Text("No bill invoice records exist.", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
        } else {
            items(parentChallans) { challan ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFEDF2F7)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Monthly tuition fee (${challan.monthYear})",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = DeepDarkSlate
                            )
                            Text(
                                text = "Due on: ${challan.dueDate}",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Rs. ${String.format(Locale.US, "%,.0f", challan.totalAmount)}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = DeepDarkSlate
                            )
                            Box(
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .background(
                                        color = if (challan.status == FeeStatus.Paid) EmeraldLight else RoseLight,
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = challan.status.name,
                                    color = if (challan.status == FeeStatus.Paid) IqraGreen else RoseDark,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
