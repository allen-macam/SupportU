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

private val AiBackground = Color(0xFF0F0D13)
private val AiCard = Color(0xFF292430)
private val AiPurple = Color(0xFFB784ED)
private val AiSelected = Color(0xFF70538E)
private val AiMuted = Color(0xFFBEB8C8)
private val AiRed = Color(0xFFE57373)
private val AiGreen = Color(0xFF81E6B4)
private val AiYellow = Color(0xFFFFD27F)

private val verdictLine = Regex("""VERDICT:\s*(GREEN|YELLOW|RED)""", RegexOption.IGNORE_CASE)

private data class PlanCheck(val verdict: String?, val body: String)

private fun parsePlanCheck(text: String): PlanCheck {
    val lines = text.lines()
    val match = verdictLine.find(lines.firstOrNull().orEmpty())

    return if (match != null) {
        PlanCheck(
            verdict = match.groupValues[1].uppercase(),
            body = lines.drop(1).joinToString("\n").trim()
        )
    } else {
        PlanCheck(verdict = null, body = text)
    }
}

@Composable
fun ResponsibleAiScreen(
    onBack: () -> Unit = {},
    onNavigate: (Int) -> Unit = {}
) {
    val scope = rememberCoroutineScope()

    var tab by remember { mutableIntStateOf(0) }
    var major by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }

    // Tab 1: personal guide
    var course by remember { mutableStateOf("") }
    var guide by remember { mutableStateOf<String?>(null) }
    var guideLoading by remember { mutableStateOf(false) }
    var guideError by remember { mutableStateOf<String?>(null) }

    // Tab 2: plan check
    var plan by remember { mutableStateOf("") }
    var planResult by remember { mutableStateOf<PlanCheck?>(null) }
    var planLoading by remember { mutableStateOf(false) }
    var planError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        loadProfile { loadedMajor, loadedYear ->
            major = loadedMajor
            year = loadedYear
        }
    }

    BackHandler(onBack = onBack)

    Scaffold(
        containerColor = AiBackground,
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                Spacer(Modifier.width(4.dp))

                Text(
                    "Responsible AI Use",
                    color = Color.White,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                "Use AI to learn faster without crossing the line. Your instructor's rules " +
                        "always come first, so check your syllabus.",
                color = AiMuted,
                fontSize = 14.sp
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AiChip("My AI guide", tab == 0) { tab = 0 }
                AiChip("Check my plan", tab == 1) { tab = 1 }
            }

            if (tab == 0) {
                // ---------- Personal guide ----------
                val tailoredFor = listOf(year, major).filter { it.isNotBlank() }

                Text(
                    if (tailoredFor.isEmpty()) {
                        "Add your major and year in Profile to get a guide tailored to you."
                    } else {
                        "Tailored for: " + tailoredFor.joinToString(" • ")
                    },
                    color = AiMuted,
                    fontSize = 13.sp
                )

                AiField(
                    value = course,
                    onValueChange = { course = it },
                    placeholder = "Course (optional, e.g. COMP 110)"
                )

                if (guideLoading) {
                    AiLoadingRow("Writing your guide…")
                }

                guideError?.let { AiErrorCard(it) }

                Button(
                    onClick = {
                        guideLoading = true
                        guideError = null

                        scope.launch {
                            GeminiService.aiUseGuide(major, year, course)
                                .onSuccess { guide = it }
                                .onFailure { guideError = GeminiService.friendlyError(it) }

                            guideLoading = false
                        }
                    },
                    enabled = !guideLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AiSelected,
                        contentColor = Color.White,
                        disabledContainerColor = AiCard,
                        disabledContentColor = AiMuted
                    )
                ) {
                    Text(
                        if (guide == null) "Create my guide" else "Create a new version",
                        fontWeight = FontWeight.Bold
                    )
                }

                guide?.let { text ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = AiCard),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        MarkdownText(
                            text = text,
                            modifier = Modifier.padding(18.dp)
                        )
                    }

                    Text(
                        "AI-generated advice, not official policy. Your syllabus and CSUN's " +
                                "academic honesty rules decide what's allowed.",
                        color = AiMuted,
                        fontSize = 12.sp
                    )
                }
            } else {
                // ---------- Plan check ----------
                Text(
                    "Describe how you plan to use AI on an assignment and we'll tell you " +
                            "if it supports your learning or risks crossing a line.",
                    color = AiMuted,
                    fontSize = 13.sp
                )

                AiField(
                    value = plan,
                    onValueChange = { plan = it },
                    placeholder = "e.g. I want AI to explain the steps I got wrong on my calculus homework",
                    minHeight = 120.dp
                )

                if (planLoading) {
                    AiLoadingRow("Checking your plan…")
                }

                planError?.let { AiErrorCard(it) }

                Button(
                    onClick = {
                        planLoading = true
                        planError = null

                        scope.launch {
                            GeminiService.checkAiPlan(plan, major, year)
                                .onSuccess { planResult = parsePlanCheck(it) }
                                .onFailure { planError = GeminiService.friendlyError(it) }

                            planLoading = false
                        }
                    },
                    enabled = plan.trim().length >= 10 && !planLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AiSelected,
                        contentColor = Color.White,
                        disabledContainerColor = AiCard,
                        disabledContentColor = AiMuted
                    )
                ) {
                    Text("Check my plan", fontWeight = FontWeight.Bold)
                }

                planResult?.let { result ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = AiCard),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            result.verdict?.let { VerdictBadge(it) }

                            MarkdownText(text = result.body)
                        }
                    }

                    Text(
                        "AI-generated opinion, not an official ruling. When in doubt, ask your instructor.",
                        color = AiMuted,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun VerdictBadge(verdict: String) {
    val color = when (verdict) {
        "GREEN" -> AiGreen
        "YELLOW" -> AiYellow
        else -> AiRed
    }
    val label = when (verdict) {
        "GREEN" -> "Looks good"
        "YELLOW" -> "Be careful"
        else -> "Not okay"
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.2f))
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(label, color = color, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun AiField(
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
            focusedContainerColor = AiCard,
            unfocusedContainerColor = AiCard,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = AiPurple
        )
    )
}

@Composable
private fun AiChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) AiSelected else AiCard)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        Text(
            label,
            color = if (selected) Color.White else AiMuted,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
private fun AiLoadingRow(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        CircularProgressIndicator(
            color = AiPurple,
            strokeWidth = 2.dp,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(12.dp))
        Text(text, color = AiMuted, fontSize = 13.sp)
    }
}

@Composable
private fun AiErrorCard(message: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = AiCard),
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
                tint = AiRed,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(message, color = Color.White, fontSize = 13.sp, lineHeight = 18.sp)
        }
    }
}