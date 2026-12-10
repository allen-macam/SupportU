@file:OptIn(ExperimentalLayoutApi::class)

package com.example.supportu

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private val GuideBackground = Color(0xFF0F0D13)
private val GuideCard = Color(0xFF292430)
private val GuidePurple = Color(0xFFB784ED)
private val GuideSelected = Color(0xFF70538E)
private val GuideMuted = Color(0xFFBEB8C8)
private val GuideRed = Color(0xFFE57373)

private val GuideTimes = listOf("30 minutes", "1–2 hours", "A few days", "A week or more")

@Composable
fun StudyGuideScreen(
    onBack: () -> Unit = {},
    onNavigate: (Int) -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var course by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("") }
    var goal by remember { mutableStateOf<String?>(null) }
    var time by remember { mutableStateOf<String?>(null) }
    var major by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var guide by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    // Used to tailor the guide to the student's field and level
    LaunchedEffect(Unit) {
        loadProfile { loadedMajor, loadedYear ->
            major = loadedMajor
            year = loadedYear
        }
    }

    val canGenerate = course.isNotBlank() &&
            topic.isNotBlank() &&
            goal != null &&
            time != null &&
            !loading

    fun generate(extraRequest: String = "") {
        if (loading) return

        loading = true
        error = null

        scope.launch {
            val result = GeminiService.studyGuide(
                course = course,
                topic = topic,
                goal = goal ?: "",
                time = time ?: "",
                major = major,
                year = year,
                extraRequest = extraRequest
            )

            result
                .onSuccess { guide = it }
                .onFailure { error = GeminiService.friendlyError(it) }

            loading = false
        }
    }

    // Back from a finished guide returns to the form instead of leaving the screen
    val goBack: () -> Unit = {
        if (guide != null) guide = null else onBack()
    }

    BackHandler(onBack = goBack)

    LaunchedEffect(guide) { scrollState.scrollTo(0) }

    Scaffold(
        containerColor = GuideBackground,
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
            verticalArrangement = Arrangement.spacedBy(18.dp)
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

                Text(
                    "Study Guide",
                    color = Color.White,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (guide == null) {
                Text(
                    "Tell us what you're studying and we'll build a guide with key ideas, " +
                            "practice questions, and a study plan.",
                    color = GuideMuted,
                    fontSize = 14.sp
                )

                GuideField(
                    value = course,
                    onValueChange = { course = it },
                    placeholder = "Course (e.g. MATH 150A, Calculus I)"
                )

                GuideField(
                    value = topic,
                    onValueChange = { topic = it },
                    placeholder = "Topic or what the exam covers (e.g. the chain rule)",
                    minHeight = 90.dp
                )

                GuideQuestion("What's your goal?") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        NeedOptions.forEach { option ->
                            GuideChip(option, goal == option) { goal = option }
                        }
                    }
                }

                GuideQuestion("How much time do you have?") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GuideTimes.forEach { option ->
                            GuideChip(option, time == option) { time = option }
                        }
                    }
                }

                if (major.isNotBlank() || year.isNotBlank()) {
                    Text(
                        "Tailored for: " +
                                listOf(year, major).filter { it.isNotBlank() }.joinToString(" • "),
                        color = GuideMuted,
                        fontSize = 12.sp
                    )
                }

                if (loading) {
                    LoadingRow("Building your study guide…")
                }

                error?.let { ErrorCard(it) }

                Button(
                    onClick = { generate() },
                    enabled = canGenerate,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GuideSelected,
                        contentColor = Color.White,
                        disabledContainerColor = GuideCard,
                        disabledContentColor = GuideMuted
                    )
                ) {
                    Text("Generate study guide", fontWeight = FontWeight.Bold)
                }
            } else {
                Text(
                    "${course.trim()} • ${topic.trim()}",
                    color = GuideMuted,
                    fontSize = 13.sp
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = GuideCard),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    MarkdownText(
                        text = guide.orEmpty(),
                        modifier = Modifier.padding(18.dp)
                    )
                }

                Text(
                    "AI-generated. Double-check facts and formulas against your textbook and class notes.",
                    color = GuideMuted,
                    fontSize = 12.sp
                )

                if (loading) {
                    LoadingRow("Updating your guide…")
                }

                error?.let { ErrorCard(it) }

                OutlinedButton(
                    onClick = { generate("Explain everything more simply, with everyday examples.") },
                    enabled = !loading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Text("Explain it more simply", color = GuidePurple, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { generate("Add 5 more practice questions that are harder than before.") },
                    enabled = !loading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Text("Add harder practice questions", color = GuidePurple, fontWeight = FontWeight.Bold)
                }

                TextButton(
                    onClick = {
                        guide = null
                        error = null
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Start a new guide", color = GuideMuted)
                }
            }
        }
    }
}

@Composable
private fun GuideField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    minHeight: androidx.compose.ui.unit.Dp = 56.dp
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, fontSize = 13.sp) },
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = minHeight),
        shape = RoundedCornerShape(20.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = GuideCard,
            unfocusedContainerColor = GuideCard,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = GuidePurple
        )
    )
}

@Composable
private fun GuideQuestion(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = GuideCard),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                title,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            content()
        }
    }
}

@Composable
private fun GuideChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) GuideSelected else GuideBackground)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(
            label,
            color = if (selected) Color.White else GuideMuted,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun LoadingRow(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        CircularProgressIndicator(
            color = GuidePurple,
            strokeWidth = 2.dp,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(12.dp))
        Text(text, color = GuideMuted, fontSize = 13.sp)
    }
}

@Composable
private fun ErrorCard(message: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = GuideCard),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                Icons.Default.ErrorOutline,
                contentDescription = null,
                tint = GuideRed,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(message, color = Color.White, fontSize = 13.sp, lineHeight = 18.sp)
        }
    }
}