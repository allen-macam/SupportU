package com.example.supportu

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

private val AcademicBackground = Color(0xFF0F0D13)
private val AcademicCard = Color(0xFF292430)
private val AcademicPurple = Color(0xFFB784ED)
private val AcademicMuted = Color(0xFFBEB8C8)

private enum class AcademicPage { Main, FindTutor, StudyGroups, StudyGuide, ResponsibleAi }

@Composable
fun AcademicScreen(
    onBack: () -> Unit = {},
    onNavigate: (Int) -> Unit = {}
) {
    var page by rememberSaveable { mutableStateOf(AcademicPage.Main) }
    var pendingDescription by rememberSaveable { mutableStateOf("") }
    var requests by remember { mutableStateOf(listOf<TutorRequest>()) }

    // Refresh "My Tutoring Sessions" each time we land on the main page
    LaunchedEffect(page) {
        if (page == AcademicPage.Main) {
            val uid = FirebaseAuth.getInstance().currentUser?.uid

            if (uid != null) {
                FirebaseFirestore.getInstance()
                    .collection("students")
                    .document(uid)
                    .get()
                    .addOnSuccessListener { doc ->
                        requests = parseRequests(doc.get("tutorRequests"))
                    }
            }
        }
    }

    val context = LocalContext.current

    // Removes one saved tutor request from the student's Firestore document
    fun cancelRequest(session: TutorRequest) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val ref = FirebaseFirestore.getInstance().collection("students").document(uid)

        ref.get()
            .addOnSuccessListener { doc ->
                val saved = doc.get("tutorRequests") as? List<*>
                    ?: return@addOnSuccessListener
                val remaining = saved.filterNot { matchesRequest(it, session) }

                ref.update("tutorRequests", remaining)
                    .addOnSuccessListener {
                        requests = requests.filterNot { it == session }
                    }
                    .addOnFailureListener { exception ->
                        Toast.makeText(
                            context,
                            "Unable to cancel request: ${exception.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
            }
            .addOnFailureListener { exception ->
                Toast.makeText(
                    context,
                    "Unable to cancel request: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    when (page) {
        AcademicPage.Main -> AcademicHome(
            requests = requests,
            onCancelRequest = { cancelRequest(it) },
            onBack = onBack,
            onNavigate = onNavigate,
            onFindTutor = { text ->
                pendingDescription = text
                page = AcademicPage.FindTutor
            },
            onStudyGroups = { page = AcademicPage.StudyGroups },
            onStudyGuide = { page = AcademicPage.StudyGuide },
            onResponsibleAi = { page = AcademicPage.ResponsibleAi }
        )

        AcademicPage.FindTutor -> FindTutorScreen(
            initialDescription = pendingDescription,
            onBack = { page = AcademicPage.Main },
            onNavigate = onNavigate
        )

        AcademicPage.StudyGroups -> StudyGroupsScreen(
            onBack = { page = AcademicPage.Main },
            onNavigate = onNavigate
        )

        AcademicPage.StudyGuide -> StudyGuideScreen(
            onBack = { page = AcademicPage.Main },
            onNavigate = onNavigate
        )

        AcademicPage.ResponsibleAi -> ResponsibleAiScreen(
            onBack = { page = AcademicPage.Main },
            onNavigate = onNavigate
        )
    }
}

@Suppress("UNCHECKED_CAST")
private fun parseRequests(raw: Any?): List<TutorRequest> {
    val items = raw as? List<*> ?: return emptyList()

    return items.mapNotNull { item ->
        val map = item as? Map<String, Any?> ?: return@mapNotNull null

        TutorRequest(
            tutorId = map["tutorId"] as? String ?: "",
            createdAt = (map["createdAt"] as? Number)?.toLong() ?: 0L,
            tutorName = map["tutorName"] as? String ?: "Tutor",
            course = map["course"] as? String ?: "",
            need = map["need"] as? String ?: "",
            availability = map["availability"] as? String ?: "",
            status = map["status"] as? String ?: "Requested"
        )
    }.reversed() // newest first
}

@Suppress("UNCHECKED_CAST")
private fun matchesRequest(item: Any?, session: TutorRequest): Boolean {
    val map = item as? Map<String, Any?> ?: return false

    return (map["createdAt"] as? Number)?.toLong() == session.createdAt &&
            map["tutorId"] == session.tutorId
}

@Composable
private fun AcademicHome(
    requests: List<TutorRequest>,
    onCancelRequest: (TutorRequest) -> Unit,
    onBack: () -> Unit,
    onNavigate: (Int) -> Unit,
    onFindTutor: (String) -> Unit,
    onStudyGroups: () -> Unit,
    onStudyGuide: () -> Unit,
    onResponsibleAi: () -> Unit
) {
    var request by remember { mutableStateOf("") }
    var toCancel by remember { mutableStateOf<TutorRequest?>(null) }
    var openResource by remember { mutableStateOf<CampusResource?>(null) }
    val uriHandler = LocalUriHandler.current
    val hits = remember(request) { searchAcademic(request) }

    // Phone back button / gesture returns to the home screen
    BackHandler(onBack = onBack)

    fun submitRequest() {
        if (request.isNotBlank()) {
            onFindTutor(request.trim())
        }
    }

    Scaffold(
        containerColor = AcademicBackground,
        bottomBar = { AcademicBottomBar(onNavigate = onNavigate) }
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

            // Request box: starts the Find a Tutor flow with what the student typed
            item {
                TextField(
                    value = request,
                    onValueChange = { request = it },
                    placeholder = {
                        Text(
                            "Search what you need help with",
                            fontSize = 13.sp
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, null)
                    },
                    trailingIcon = {
                        IconButton(onClick = { submitRequest() }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Submit"
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { submitRequest() }),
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

            // Live results for whatever is typed in the search box
            if (request.isNotBlank()) {
                item {
                    SearchResults(
                        query = request.trim(),
                        hits = hits,
                        onHit = { action ->
                            when (action) {
                                is SearchAction.StudyGuide -> onStudyGuide()
                                is SearchAction.ResponsibleAi -> onResponsibleAi()
                                is SearchAction.StudyGroups -> onStudyGroups()
                                is SearchAction.FindTutor -> onFindTutor(action.description)
                                is SearchAction.Resource -> openResource = action.resource
                            }
                        },
                        onAskForTutor = { submitRequest() }
                    )
                }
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
                                onClick = { onFindTutor("") }
                            )
                        }
                        Box(Modifier.weight(1f)) {
                            AcademicTile(
                                "Study Guide",
                                "AI-made study guides for your courses",
                                Icons.AutoMirrored.Filled.MenuBook,
                                Color(0xFF9CA9FF),
                                onClick = onStudyGuide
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
                                Color(0xFFE48CE5),
                                onClick = onResponsibleAi
                            )
                        }
                        Box(Modifier.weight(1f)) {
                            AcademicTile(
                                "Study Groups",
                                "Find classmates to study with",
                                Icons.Default.Groups,
                                Color(0xFF81E6B4),
                                onClick = onStudyGroups
                            )
                        }
                    }
                }
            }

            // Campus resources row
            item {
                Column {
                    openResource?.let { resource ->
                        AlertDialog(
                            onDismissRequest = { openResource = null },
                            containerColor = AcademicCard,
                            titleContentColor = Color.White,
                            textContentColor = AcademicMuted,
                            title = { Text(resource.title) },
                            text = {
                                Column(
                                    modifier = Modifier.verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(resource.summary, color = Color.White, fontSize = 14.sp)

                                    resource.details.forEach { detail ->
                                        Column {
                                            Text(
                                                detail.label,
                                                color = AcademicPurple,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(detail.value, color = AcademicMuted, fontSize = 13.sp)
                                        }
                                    }

                                    Text(
                                        "Hours and details can change. Check the official page before you go.",
                                        color = AcademicMuted,
                                        fontSize = 11.sp
                                    )
                                }
                            },
                            confirmButton = {
                                TextButton(onClick = { uriHandler.openUri(resource.linkUrl) }) {
                                    Text(resource.linkLabel, color = AcademicPurple)
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { openResource = null }) {
                                    Text("Close", color = AcademicMuted)
                                }
                            }
                        )
                    }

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
                        CampusResources.forEach { resource ->
                            item {
                                AcademicResourceCard(
                                    resource.title,
                                    resourceIcon(resource.title),
                                    onClick = { openResource = resource }
                                )
                            }
                        }
                    }
                }
            }

            // Tutoring sessions the student has requested
            item {
                Column {
                    // Confirmation before a request is removed
                    toCancel?.let { session ->
                        AlertDialog(
                            onDismissRequest = { toCancel = null },
                            containerColor = AcademicCard,
                            titleContentColor = Color.White,
                            textContentColor = AcademicMuted,
                            title = { Text("Cancel this request?") },
                            text = {
                                Text("Your session request with ${session.tutorName} will be removed.")
                            },
                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        onCancelRequest(session)
                                        toCancel = null
                                    }
                                ) {
                                    Text("Cancel request", color = Color(0xFFE57373))
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { toCancel = null }) {
                                    Text("Keep it", color = AcademicPurple)
                                }
                            }
                        )
                    }

                    Text(
                        "My Tutoring Sessions",
                        color = Color.White,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(12.dp))

                    if (requests.isEmpty()) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = AcademicCard
                            ),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Event,
                                    contentDescription = null,
                                    tint = AcademicPurple,
                                    modifier = Modifier.size(36.dp)
                                )

                                Spacer(Modifier.width(16.dp))

                                Column {
                                    Text(
                                        "No sessions yet",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "Describe what you need help with to get matched with a tutor.",
                                        color = AcademicMuted,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            requests.take(5).forEach { session ->
                                Column {
                                    SessionCard(session)

                                    if (session.status == "Requested") {
                                        TextButton(
                                            onClick = { toCancel = session },
                                            modifier = Modifier.align(Alignment.End)
                                        ) {
                                            Text(
                                                "Cancel request",
                                                color = Color(0xFFE57373),
                                                fontSize = 13.sp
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
    }
}

@Composable
private fun SessionCard(session: TutorRequest) {
    Card(
        colors = CardDefaults.cardColors(containerColor = AcademicCard),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Event,
                contentDescription = null,
                tint = AcademicPurple,
                modifier = Modifier.size(32.dp)
            )

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Session with ${session.tutorName}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    listOf(session.course, session.need)
                        .filter { it.isNotBlank() }
                        .joinToString(" • "),
                    color = AcademicMuted,
                    fontSize = 12.sp
                )
                if (session.availability.isNotBlank()) {
                    Text(
                        "Free: ${session.availability}",
                        color = AcademicMuted,
                        fontSize = 11.sp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF70538E))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(session.status, color = Color.White, fontSize = 11.sp)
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
private fun SearchResults(
    query: String,
    hits: List<SearchHit>,
    onHit: (SearchAction) -> Unit,
    onAskForTutor: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = AcademicCard),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            hits.forEach { hit ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onHit(hit.action) }
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text(hit.kind, color = AcademicPurple, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(hit.title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text(hit.subtitle, color = AcademicMuted, fontSize = 12.sp, maxLines = 2)
                }
            }

            if (hits.isEmpty()) {
                Text(
                    "Nothing matched \"$query\".",
                    color = AcademicMuted,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                )
            }

            // Always offer the tutor flow, which is what this box did before
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onAskForTutor() }
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.PersonSearch, null, tint = AcademicPurple, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(12.dp))
                Text(
                    "Find a tutor for \"$query\"",
                    color = AcademicPurple,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

private fun resourceIcon(title: String): ImageVector = when (title) {
    "Tutoring" -> Icons.Default.Groups
    "Library" -> Icons.AutoMirrored.Filled.MenuBook
    "Advising" -> Icons.Default.AccountBalance
    else -> Icons.Default.Event
}

@Composable
private fun AcademicResourceCard(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .width(100.dp)
            .height(100.dp)
            .clickable { onClick() },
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
internal fun AcademicBottomBar(onNavigate: (Int) -> Unit) {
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
                onClick = { onNavigate(index) },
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