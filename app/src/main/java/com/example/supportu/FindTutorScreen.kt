@file:OptIn(ExperimentalLayoutApi::class)

package com.example.supportu

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

private val TutorBackground = Color(0xFF0F0D13)
private val TutorCard = Color(0xFF292430)
private val TutorPurple = Color(0xFFB784ED)
private val TutorSelected = Color(0xFF70538E)
private val TutorMuted = Color(0xFFBEB8C8)
private val TutorGreen = Color(0xFF81E6B4)

private enum class TutorStep { Describe, Questions, Results }

private val ExamplePrompts = listOf(
    "I'm struggling with derivatives in Math 150A and have an exam next week",
    "My Java loops keep breaking and I can't find the bug in COMP 110",
    "I need feedback on my ENGL 155 essay before Friday"
)

@Composable
fun FindTutorScreen(
    initialDescription: String = "",
    onBack: () -> Unit = {},
    onNavigate: (Int) -> Unit = {}
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var step by remember {
        mutableStateOf(
            if (initialDescription.trim().length >= 10) TutorStep.Questions
            else TutorStep.Describe
        )
    }
    var description by remember { mutableStateOf(initialDescription) }
    var pickedSubject by remember { mutableStateOf<String?>(null) }
    var pickedCourse by remember { mutableStateOf<String?>(null) }
    var need by remember { mutableStateOf<String?>(null) }
    var slots by remember { mutableStateOf(setOf<String>()) }
    var major by remember { mutableStateOf("") }
    var results by remember { mutableStateOf(listOf<TutorMatch>()) }
    var selectedIndex by remember { mutableIntStateOf(0) }
    var requested by remember { mutableStateOf(setOf<String>()) }
    var saving by remember { mutableStateOf(false) }

    // Load the student's major so it can be used for matching
    LaunchedEffect(Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid

        if (uid != null) {
            FirebaseFirestore.getInstance()
                .collection("students")
                .document(uid)
                .get()
                .addOnSuccessListener { doc ->
                    major = doc.getString("major") ?: ""
                }
        }
    }

    // What we could figure out from the description
    val analysis = remember(description) { analyzeRequest(description) }
    val subject = analysis.subject ?: Subjects.firstOrNull { it.name == pickedSubject }
    val course = analysis.course ?: pickedCourse?.takeIf { it != "Not sure" }
    val needsSubject = analysis.subject == null
    val needsCourse = analysis.course == null

    val canMatch = subject != null &&
            need != null &&
            slots.isNotEmpty() &&
            (!needsCourse || pickedCourse != null)

    val goBack: () -> Unit = {
        when (step) {
            TutorStep.Describe -> onBack()
            TutorStep.Questions -> step = TutorStep.Describe
            TutorStep.Results -> step = TutorStep.Questions
        }
    }

    BackHandler(onBack = goBack)

    // Jump back to the top whenever the step changes
    LaunchedEffect(step) { scrollState.scrollTo(0) }

    Scaffold(
        containerColor = TutorBackground,
        bottomBar = {
            AcademicBottomBar(
                onNavigate = { tab ->
                    if (tab == 0) onBack() else onNavigate(tab)
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = goBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                Spacer(Modifier.width(4.dp))

                Column {
                    Text(
                        "Find a Tutor",
                        color = Color.White,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Step ${step.ordinal + 1} of 3",
                        color = TutorMuted,
                        fontSize = 12.sp
                    )
                }
            }

            when (step) {

                // ---------- Step 1: describe ----------
                TutorStep.Describe -> {
                    Column {
                        Text(
                            "Tell us what's going on",
                            color = Color.White,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Describe your class and what you're struggling with in your own words. " +
                                    "We'll ask a few quick follow-up questions, then suggest a tutor.",
                            color = TutorMuted,
                            fontSize = 13.sp
                        )
                    }

                    TextField(
                        value = description,
                        onValueChange = { description = it },
                        placeholder = {
                            Text(
                                "e.g. I'm struggling with derivatives in Math 150A and have an exam next week",
                                fontSize = 13.sp
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 150.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = tutorFieldColors()
                    )

                    Column {
                        Text(
                            "Not sure what to write? Tap an example:",
                            color = TutorMuted,
                            fontSize = 13.sp
                        )

                        Spacer(Modifier.height(8.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ExamplePrompts.forEach { prompt ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(TutorCard)
                                        .clickable { description = prompt }
                                        .padding(14.dp)
                                ) {
                                    Text(prompt, color = Color.White, fontSize = 13.sp)
                                }
                            }
                        }
                    }

                    PrimaryButton(
                        text = "Continue",
                        enabled = description.trim().length >= 10
                    ) {
                        step = TutorStep.Questions
                    }
                }

                // ---------- Step 2: follow-up questions ----------
                TutorStep.Questions -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = TutorCard),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("What you told us", color = TutorMuted, fontSize = 12.sp)
                            Text(description.trim(), color = Color.White, fontSize = 14.sp)

                            TextButton(onClick = { step = TutorStep.Describe }) {
                                Text("Edit", color = TutorPurple)
                            }
                        }
                    }

                    if (analysis.subject != null || analysis.course != null) {
                        Text(
                            "We picked up: " +
                                    listOfNotNull(analysis.subject?.name, analysis.course)
                                        .joinToString(" • "),
                            color = TutorGreen,
                            fontSize = 13.sp
                        )
                    }

                    Text(
                        "A few quick questions to find the right tutor:",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    if (needsSubject) {
                        QuestionCard("Which subject is this for?") {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Subjects.forEach { s ->
                                    ChoiceChip(s.name, pickedSubject == s.name) {
                                        pickedSubject = s.name
                                        pickedCourse = null
                                    }
                                }
                            }
                        }
                    }

                    if (needsCourse && subject != null) {
                        QuestionCard("Which class is it?") {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                (coursesFor(subject) + "Not sure").forEach { c ->
                                    ChoiceChip(c, pickedCourse == c) {
                                        pickedCourse = c
                                    }
                                }
                            }
                        }
                    }

                    QuestionCard("What do you need most?") {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NeedOptions.forEach { option ->
                                ChoiceChip(option, need == option) { need = option }
                            }
                        }
                    }

                    QuestionCard(
                        title = "When are you usually free?",
                        hint = "Pick all that apply"
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TimeSlots.forEach { slot ->
                                ChoiceChip(slot, slot in slots) {
                                    slots = if (slot in slots) slots - slot else slots + slot
                                }
                            }
                        }
                    }

                    PrimaryButton(text = "Find my match", enabled = canMatch) {
                        results = matchTutors(subject, course, description, slots, major)
                        selectedIndex = 0
                        step = TutorStep.Results
                    }
                }

                // ---------- Step 3: results ----------
                TutorStep.Results -> {
                    val match = results.getOrNull(selectedIndex)

                    if (match == null) {
                        Text(
                            "We couldn't find a tutor right now. Try adjusting your answers.",
                            color = TutorMuted,
                            fontSize = 14.sp
                        )
                    } else {
                        Text(
                            if (selectedIndex == 0) "Your best match" else "Selected tutor",
                            color = Color.White,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold
                        )

                        TutorProfileCard(match)

                        Column {
                            Text("Availability", color = TutorMuted, fontSize = 12.sp)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                match.tutor.availability.joinToString("  •  "),
                                color = Color.White,
                                fontSize = 13.sp
                            )
                        }

                        if (match.tutor.id in requested) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = TutorCard),
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(18.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = TutorGreen,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Spacer(Modifier.width(14.dp))
                                    Column {
                                        Text(
                                            "Request saved",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            "You can see it under My Tutoring Sessions on the Academic screen.",
                                            color = TutorMuted,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        } else {
                            PrimaryButton(
                                text = if (saving) "Sending…"
                                else "Request a session with ${match.tutor.name.substringBefore(' ')}",
                                enabled = !saving
                            ) {
                                val uid = FirebaseAuth.getInstance().currentUser?.uid

                                if (uid == null) {
                                    Toast.makeText(
                                        context,
                                        "Please sign in again.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                } else {
                                    saving = true

                                    val request = hashMapOf<String, Any>(
                                        "tutorId" to match.tutor.id,
                                        "tutorName" to match.tutor.name,
                                        "course" to (course ?: subject?.name ?: "General"),
                                        "need" to (need ?: ""),
                                        "availability" to slots.joinToString(", "),
                                        "description" to description.trim(),
                                        "status" to "Requested",
                                        "createdAt" to System.currentTimeMillis()
                                    )

                                    FirebaseFirestore.getInstance()
                                        .collection("students")
                                        .document(uid)
                                        .update("tutorRequests", FieldValue.arrayUnion(request))
                                        .addOnSuccessListener {
                                            requested = requested + match.tutor.id
                                            saving = false
                                        }
                                        .addOnFailureListener { exception ->
                                            saving = false

                                            Toast.makeText(
                                                context,
                                                "Unable to send request: ${exception.message}",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                }
                            }
                        }

                        if (results.size > 1) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    "Other good options",
                                    color = Color.White,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                results.forEachIndexed { index, other ->
                                    if (index != selectedIndex) {
                                        TutorRow(other) { selectedIndex = index }
                                    }
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                "Study resources for you",
                                color = Color.White,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold
                            )

                            resourcesFor(subject, need ?: "").forEach { resource ->
                                ResourceRow(resource)
                            }
                        }

                        OutlinedButton(
                            onClick = { step = TutorStep.Questions },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(25.dp)
                        ) {
                            Text("Adjust my answers", color = TutorPurple, fontWeight = FontWeight.Bold)
                        }

                        TextButton(
                            onClick = {
                                description = ""
                                pickedSubject = null
                                pickedCourse = null
                                need = null
                                slots = emptySet()
                                results = emptyList()
                                selectedIndex = 0
                                step = TutorStep.Describe
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Start over", color = TutorMuted)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun tutorFieldColors() = TextFieldDefaults.colors(
    focusedContainerColor = TutorCard,
    unfocusedContainerColor = TutorCard,
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedIndicatorColor = Color.Transparent,
    unfocusedIndicatorColor = Color.Transparent,
    cursorColor = TutorPurple
)

@Composable
private fun PrimaryButton(
    text: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(25.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = TutorSelected,
            contentColor = Color.White,
            disabledContainerColor = TutorCard,
            disabledContentColor = TutorMuted
        )
    ) {
        Text(text, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) TutorSelected else TutorBackground)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(
            label,
            color = if (selected) Color.White else TutorMuted,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun QuestionCard(
    title: String,
    hint: String? = null,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = TutorCard),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text(
                    title,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                if (hint != null) {
                    Text(hint, color = TutorMuted, fontSize = 12.sp)
                }
            }

            content()
        }
    }
}

@Composable
private fun TutorProfileCard(match: TutorMatch) {
    val tutor = match.tutor

    Card(
        colors = CardDefaults.cardColors(containerColor = TutorCard),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(TutorPurple.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        tutor.name.first().toString(),
                        color = TutorPurple,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        tutor.name,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "${tutor.major} • ${tutor.year}",
                        color = TutorMuted,
                        fontSize = 12.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(TutorSelected)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        "${match.percent}% match",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                tutor.bio,
                color = Color.White,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Why this match", color = TutorMuted, fontSize = 12.sp)

                match.reasons.forEach { reason ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = TutorGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(reason, color = Color.White, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun TutorRow(
    match: TutorMatch,
    onClick: () -> Unit
) {
    val tutor = match.tutor

    Card(
        colors = CardDefaults.cardColors(containerColor = TutorCard),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(TutorPurple.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    tutor.name.first().toString(),
                    color = TutorPurple,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    tutor.name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    "${tutor.major} • ${tutor.rating} ★",
                    color = TutorMuted,
                    fontSize = 12.sp
                )
            }

            Text(
                "${match.percent}%",
                color = TutorPurple,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun ResourceRow(resource: StudyResource) {
    Card(
        colors = CardDefaults.cardColors(containerColor = TutorCard),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                Icons.Default.Lightbulb,
                contentDescription = null,
                tint = TutorPurple,
                modifier = Modifier.size(24.dp)
            )

            Spacer(Modifier.width(14.dp))

            Column {
                Text(
                    resource.title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    resource.description,
                    color = TutorMuted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }
        }
    }
}