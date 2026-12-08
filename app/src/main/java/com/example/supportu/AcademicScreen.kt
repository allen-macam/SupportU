package com.example.supportu

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.DocumentSnapshot
import androidx.compose.runtime.DisposableEffect
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext

private val AcademicBackground = Color(0xFF0F0D13)
private val AcademicCard = Color(0xFF292430)
private val AcademicPurple = Color(0xFFB784ED)
private val AcademicMuted = Color(0xFFBEB8C8)

@Composable
fun AcademicScreen(
    onBack: () -> Unit = {},
    onNavigate: (Int) -> Unit = {}
) {
    var request by remember { mutableStateOf("") }

    val db = FirebaseFirestore.getInstance()
    val studentId = FirebaseAuth.getInstance().currentUser?.uid

    var tutoringRequests by remember {
        mutableStateOf<List<DocumentSnapshot>>(emptyList())
    }

    var isLoadingRequests by remember {
        mutableStateOf(true)
    }

    var requestsError by remember {
        mutableStateOf<String?>(null)
    }

    DisposableEffect(studentId) {
        val listener = studentId?.let { uid ->
            db.collection("tutoringRequests")
                .whereEqualTo("studentId", uid)
                .addSnapshotListener { snapshot, error ->
                    isLoadingRequests = false

                    if (error != null) {
                        requestsError = error.message
                    } else {
                        requestsError = null
                        tutoringRequests = snapshot?.documents
                            ?.sortedByDescending {
                                it.getTimestamp("createdAt")?.seconds ?: 0L
                            } ?: emptyList()
                    }
                }
        }

        if (studentId == null) {
            isLoadingRequests = false
            requestsError = "Please log in first"
        }

        onDispose {
            listener?.remove()
        }
    }

    var showFindTutor by remember { mutableStateOf(false) }
    var showStudyGroups by remember { mutableStateOf(false) }
    var showStudyResources by remember { mutableStateOf(false) }
    var tutorDescription by remember { mutableStateOf("") }

    if (showFindTutor) {
        FindTutorScreen(
            initialDescription = tutorDescription,
            onBack = { showFindTutor = false },
            onNavigate = onNavigate
        )
        return
    }

    if (showStudyGroups) {
        StudyGroupsScreen(
            onBack = { showStudyGroups = false },
            onNavigate = onNavigate
        )
        return
    }

    if (showStudyResources) {
        StudyResourcesScreen(
            onBack = { showStudyResources = false },
            onNavigate = onNavigate
        )
        return
    }

    // Phone back button / gesture returns to the home screen
    BackHandler(onBack = onBack)

    Scaffold(
        containerColor = AcademicBackground,
        bottomBar = {
            AcademicBottomBar(
                onNavigate = onNavigate
            )
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                horizontal = 20.dp,
                vertical = 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }

                    Spacer(Modifier.width(4.dp))

                    Icon(
                        Icons.Default.School,
                        contentDescription = null,
                        tint = AcademicPurple,
                        modifier = Modifier.size(38.dp)
                    )

                    Spacer(Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "SupportU",
                            color = Color.White,
                            fontSize = 27.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "CSUN Student Hub",
                            color = AcademicMuted,
                            fontSize = 12.sp
                        )
                    }

                    IconButton(onClick = {}) {
                        Icon(
                            Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = Color.White
                        )
                    }
                }
            }

            // Title
            item {
                Column {
                    Text(
                        "Academic Support",
                        color = Color.White,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Tell us what you're struggling with and we'll find the right help.",
                        color = AcademicMuted,
                        fontSize = 14.sp
                    )
                }
            }

            // Request box (future tutor-matching entry point)
            item {
                TextField(
                    value = request,
                    onValueChange = { request = it },
                    placeholder = {
                        Text(
                            "Describe what you need help with",
                            fontSize = 13.sp
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, null)
                    },
                    trailingIcon = {
                        IconButton(
                            enabled = request.isNotBlank(),
                            onClick = {
                                tutorDescription = request.trim()
                                showFindTutor = true
                            }
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Find a Tutor",
                                tint = AcademicPurple
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(25.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = AcademicCard,
                        unfocusedContainerColor = AcademicCard,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )
            }

            // Main academic tiles
            item {
                Column {
                    Text(
                        "Get Help",
                        color = Color.White,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Tutoring and study tools in one place.",
                        color = AcademicMuted,
                        fontSize = 13.sp
                    )

                    Spacer(Modifier.height(14.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(Modifier.weight(1f)) {
                            AcademicTile(
                                "Find a Tutor",
                                "Get matched with a tutor for your class",
                                Icons.Default.PersonSearch,
                                AcademicPurple,
                                onClick = {
                                    tutorDescription = ""
                                    showFindTutor = true
                                }
                            )
                        }
                        Box(Modifier.weight(1f)) {
                            AcademicTile(
                                "Study Resources",
                                "Guides and materials for your courses",
                                Icons.Default.MenuBook,
                                Color(0xFF9CA9FF),
                                onClick = {
                                    showStudyResources = true
                                }
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(Modifier.weight(1f)) {
                            AcademicTile(
                                "Responsible AI Use",
                                "Use AI for coursework the right way",
                                Icons.Default.AutoAwesome,
                                Color(0xFFE48CE5)
                            )
                        }
                        Box(Modifier.weight(1f)) {
                            AcademicTile(
                                "Study Groups",
                                "Find classmates to study with",
                                Icons.Default.Groups,
                                Color(0xFF81E6B4),
                                onClick = {
                                    showStudyGroups = true
                                }
                            )
                        }
                    }
                }
            }

            // Campus resources row
            item {
                Column {
                    Text(
                        "CSUN Resources",
                        color = Color.White,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(14.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item { AcademicResourceCard("Tutoring", Icons.Default.Groups) }
                        item { AcademicResourceCard("Library", Icons.Default.MenuBook) }
                        item { AcademicResourceCard("Advising", Icons.Default.AccountBalance) }
                        item { AcademicResourceCard("Workshops", Icons.Default.Event) }
                    }
                }
            }


            // My Tutoring Sessions
            item {
                Column {
                    Text(
                        "My Tutoring Sessions",
                        color = Color.White,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(12.dp))

                    when {
                        isLoadingRequests -> {
                            CircularProgressIndicator(
                                color = AcademicPurple,
                                modifier = Modifier
                                    .size(28.dp)
                                    .align(Alignment.CenterHorizontally)
                            )
                        }

                        requestsError != null -> {
                            Text(
                                text = requestsError ?: "",
                                color = Color(0xFFFF8A80),
                                fontSize = 13.sp
                            )
                        }

                        tutoringRequests.isEmpty() -> {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = AcademicCard
                                ),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp)
                                ) {
                                    Text(
                                        "No sessions yet",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text(
                                        "Find a tutor to request a session.",
                                        color = AcademicMuted,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        else -> {
                            tutoringRequests.forEach { document ->
                                androidx.compose.runtime.key(document.id) {
                                    TutoringRequestCard(document)
                                    Spacer(Modifier.height(12.dp))
                                }
                            }
                        }
                    }
                }
            }

        }
    }
}

@Composable
private fun AcademicTile(
    title: String,
    description: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(155.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = AcademicCard
        ),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(30.dp)
            )
            Text(
                title,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                description,
                color = AcademicMuted,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
private fun AcademicResourceCard(
    title: String,
    icon: ImageVector
) {
    Card(
        modifier = Modifier
            .width(100.dp)
            .height(100.dp)
            .clickable { },
        colors = CardDefaults.cardColors(
            containerColor = AcademicCard
        ),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = AcademicPurple,
                modifier = Modifier.size(27.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                title,
                color = Color.White,
                fontSize = 11.sp,
                lineHeight = 13.sp
            )
        }
    }
}

@Composable
fun AcademicBottomBar(onNavigate: (Int) -> Unit) {
    val icons = listOf(
        Icons.Default.School,
        Icons.Default.Work,
        Icons.Default.Home,
        Icons.Default.AccountBalanceWallet,
        Icons.Default.Groups
    )
    val labels = listOf(
        "Academic", "Career", "Home", "Financial", "Community"
    )

    NavigationBar(
        containerColor = AcademicCard,
        tonalElevation = 0.dp
    ) {
        icons.forEachIndexed { index, icon ->
            NavigationBarItem(
                selected = index == 0, // Academic tab is active on this screen
                onClick = {
                    onNavigate(index)
                },
                icon = {
                    Icon(icon, contentDescription = labels[index])
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.White,
                    indicatorColor = Color(0xFF70538E),
                    unselectedIconColor = AcademicMuted
                )
            )
        }
    }
}


@Composable
private fun TutoringRequestCard(
    document: DocumentSnapshot
) {
    val context = LocalContext.current

    var showCancelDialog by remember(document.id) {
        mutableStateOf(false)
    }

    var isCancelling by remember(document.id) {
        mutableStateOf(false)
    }

    val tutorName = document.getString("tutorName")
        ?: "Unassigned Tutor"

    val course = document.getString("course")
        ?: "General tutoring"

    val description = document.getString("description") ?: ""
    val need = document.getString("need") ?: ""
    val availability = document.getString("availability") ?: ""
    val status = document.getString("status") ?: "pending"

    if (showCancelDialog && status == "pending") {
        AlertDialog(
            onDismissRequest = {
                showCancelDialog = false
            },
            containerColor = AcademicCard,
            title = {
                Text(
                    "Cancel tutoring request?",
                    color = Color.White
                )
            },
            text = {
                Text(
                    "Are you sure you want to cancel this request?",
                    color = AcademicMuted
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCancelDialog = false
                        isCancelling = true

                        document.reference
                            .update("status", "cancelled")
                            .addOnSuccessListener {
                                isCancelling = false

                                Toast.makeText(
                                    context,
                                    "Request cancelled",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            .addOnFailureListener { error ->
                                isCancelling = false

                                Toast.makeText(
                                    context,
                                    error.message ?: "Cancellation failed",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                    }
                ) {
                    Text(
                        "Yes, Cancel",
                        color = Color(0xFFFF8A80)
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showCancelDialog = false
                    }
                ) {
                    Text(
                        "Keep Request",
                        color = AcademicPurple
                    )
                }
            }
        )
    }


    val date = document.getTimestamp("createdAt")
        ?.toDate()?.let {
            java.text.SimpleDateFormat(
                "MMM d, yyyy",
                java.util.Locale.getDefault()
            ).format(it)
        } ?: ""

    val statusColor = when (status.lowercase()) {
        "pending" -> Color(0xFFFFCC80)
        "accepted" -> Color(0xFF81E6B4)
        "completed" -> Color(0xFF9CA9FF)
        "cancelled" -> Color(0xFFFF8A80)
        else -> AcademicMuted
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = AcademicCard
        ),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = RoundedCornerShape(50),
                    color = AcademicPurple.copy(alpha = 0.2f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tutorName.take(1).uppercase(),
                            color = AcademicPurple,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        tutorName,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        course,
                        color = AcademicMuted,
                        fontSize = 12.sp
                    )
                }

                Surface(
                    color = statusColor.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        status.replaceFirstChar {
                            it.uppercase()
                        },
                        color = statusColor,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 7.dp
                        )
                    )
                }
            }

            HorizontalDivider(
                color = AcademicMuted.copy(alpha = 0.2f)
            )

            if (need.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.MenuBook,
                        contentDescription = null,
                        tint = AcademicPurple,
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        need,
                        color = Color.White,
                        fontSize = 13.sp
                    )
                }
            }

            if (availability.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Schedule,
                        contentDescription = null,
                        tint = AcademicPurple,
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        availability,
                        color = AcademicMuted,
                        fontSize = 13.sp
                    )
                }
            }

            if (description.isNotBlank()) {
                Text(
                    description,
                    color = Color.White,
                    fontSize = 13.sp
                )
            }

            if (date.isNotBlank()) {
                Text(
                    "Requested $date",
                    color = AcademicMuted,
                    fontSize = 11.sp
                )
            }

            HorizontalDivider(
                color = AcademicMuted.copy(alpha = 0.2f)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Schedule,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(18.dp)
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    text = when (status.lowercase()) {
                        "pending" -> "Waiting for tutor acceptance"
                        "accepted" -> "Your tutor has accepted"
                        "completed" -> "Session completed"
                        "cancelled" -> "Request cancelled"
                        else -> "Status unavailable"
                    },
                    color = AcademicMuted,
                    fontSize = 12.sp
                )
            }


            if (status == "pending") {
                OutlinedButton(
                    onClick = {
                        showCancelDialog = true
                    },
                    enabled = !isCancelling,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        Color(0xFFFF8A80)
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFFFF8A80)
                    )
                ) {
                    Text(
                        if (isCancelling) {
                            "Cancelling..."
                        } else {
                            "Cancel Request"
                        }
                    )
                }
            }

        }
    }
}

