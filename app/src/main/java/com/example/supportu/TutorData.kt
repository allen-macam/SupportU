package com.example.supportu

data class Subject(
    val name: String,
    val prefixes: List<String>,
    val keywords: List<String>,
    val majorKeywords: List<String>
)

data class Tutor(
    val id: String,
    val name: String,
    val major: String,
    val year: String,
    val rating: Double,
    val sessions: Int,
    val courses: List<String>,
    val topics: List<String>,
    val availability: List<String>,
    val bio: String
)

data class TutorMatch(
    val tutor: Tutor,
    val percent: Int,
    val reasons: List<String>
)

data class StudyResource(
    val title: String,
    val description: String
)

data class RequestAnalysis(
    val course: String?,
    val subject: Subject?
)

data class TutorRequest(
    val tutorId: String,
    val createdAt: Long,
    val tutorName: String,
    val course: String,
    val need: String,
    val availability: String,
    val status: String
)

data class StudyGroup(
    val id: String,
    val course: String,
    val subjectName: String,
    val title: String,
    val schedule: String,
    val location: String,
    val members: Int,
    val capacity: Int,
    val description: String
)

val NeedOptions = listOf(
    "Homework help",
    "Exam prep",
    "Understanding concepts",
    "Project or paper feedback",
    "Catching up"
)

val TimeSlots = listOf("Mornings", "Afternoons", "Evenings", "Weekends")

val Subjects = listOf(
    Subject(
        name = "Computer Science",
        prefixes = listOf("COMP"),
        keywords = listOf(
            "programming", "coding", "java", "python", "c++", "algorithm",
            "data structure", "debug", "software", "loops"
        ),
        majorKeywords = listOf("computer", "software")
    ),
    Subject(
        name = "Math",
        prefixes = listOf("MATH"),
        keywords = listOf(
            "calculus", "calc 1", "calc 2", "derivative", "integral",
            "algebra", "trigonometry", "precalc", "math"
        ),
        majorKeywords = listOf("math")
    ),
    Subject(
        name = "Physics",
        prefixes = listOf("PHYS"),
        keywords = listOf("physics", "mechanics", "kinematics", "newton"),
        majorKeywords = listOf("physics")
    ),
    Subject(
        name = "Chemistry",
        prefixes = listOf("CHEM"),
        keywords = listOf("chemistry", "chem ", "stoichiometry", "organic", "molar", "titration"),
        majorKeywords = listOf("chem")
    ),
    Subject(
        name = "Biology",
        prefixes = listOf("BIOL"),
        keywords = listOf("biology", "genetics", "anatomy", "cell biology"),
        majorKeywords = listOf("bio")
    ),
    Subject(
        name = "English",
        prefixes = listOf("ENGL"),
        keywords = listOf("essay", "writing", "thesis statement", "grammar", "citation", "english", "literature"),
        majorKeywords = listOf("english", "writing", "literature", "journalism")
    ),
    Subject(
        name = "Psychology",
        prefixes = listOf("PSY"),
        keywords = listOf("psychology", "psych", "research methods", "cognitive"),
        majorKeywords = listOf("psych")
    ),
    Subject(
        name = "Economics",
        prefixes = listOf("ECON"),
        keywords = listOf("economics", "econ", "supply and demand"),
        majorKeywords = listOf("econ", "business", "finance")
    )
)

val SampleTutors = listOf(
    Tutor(
        id = "t1", name = "Maya Rivera", major = "Computer Science", year = "Senior",
        rating = 4.9, sessions = 126,
        courses = listOf("COMP 110", "COMP 182", "COMP 282"),
        topics = listOf("java", "python", "loops", "debug", "algorithm", "data structure", "recursion"),
        availability = listOf("Afternoons", "Evenings"),
        bio = "Walks through your own code line by line so you learn how to find bugs yourself."
    ),
    Tutor(
        id = "t2", name = "Daniel Kim", major = "Computer Science", year = "Junior",
        rating = 4.7, sessions = 74,
        courses = listOf("COMP 110", "COMP 182"),
        topics = listOf("python", "java", "loops", "debug", "coding"),
        availability = listOf("Mornings", "Weekends"),
        bio = "Patient with beginners and great at breaking big assignments into small steps."
    ),
    Tutor(
        id = "t3", name = "Priya Shah", major = "Mathematics", year = "Graduate",
        rating = 4.9, sessions = 158,
        courses = listOf("MATH 150A", "MATH 150B", "MATH 250"),
        topics = listOf("calculus", "derivative", "integral", "limit", "series"),
        availability = listOf("Evenings", "Weekends"),
        bio = "Explains calculus visually and gives practice problems that match your exams."
    ),
    Tutor(
        id = "t4", name = "Marcus Taylor", major = "Mathematics", year = "Senior",
        rating = 4.6, sessions = 91,
        courses = listOf("MATH 150A", "MATH 150B"),
        topics = listOf("calculus", "algebra", "precalc", "derivative", "trigonometry"),
        availability = listOf("Mornings", "Afternoons"),
        bio = "Strong on fundamentals, so a shaky algebra foundation gets fixed along the way."
    ),
    Tutor(
        id = "t5", name = "Elena Vargas", major = "Biology", year = "Senior",
        rating = 4.8, sessions = 102,
        courses = listOf("BIOL 106", "CHEM 101"),
        topics = listOf("biology", "genetics", "cell", "anatomy", "lab"),
        availability = listOf("Afternoons", "Weekends"),
        bio = "Uses diagrams and flashcards to make memorization-heavy courses manageable."
    ),
    Tutor(
        id = "t6", name = "Jordan Lee", major = "Chemistry", year = "Junior",
        rating = 4.5, sessions = 58,
        courses = listOf("CHEM 101", "CHEM 102"),
        topics = listOf("chemistry", "stoichiometry", "molar", "titration", "equations"),
        availability = listOf("Evenings"),
        bio = "Focuses on problem-solving steps so you can handle any exam question."
    ),
    Tutor(
        id = "t7", name = "Sofia Martinez", major = "English", year = "Senior",
        rating = 4.9, sessions = 187,
        courses = listOf("ENGL 155"),
        topics = listOf("essay", "writing", "thesis", "grammar", "citation", "revision"),
        availability = listOf("Mornings", "Afternoons", "Evenings"),
        bio = "Helps you strengthen your own voice and structure instead of rewriting for you."
    ),
    Tutor(
        id = "t8", name = "Aiden Park", major = "Psychology", year = "Junior",
        rating = 4.7, sessions = 66,
        courses = listOf("PSY 150"),
        topics = listOf("psychology", "research methods", "memory", "statistics", "study"),
        availability = listOf("Afternoons", "Weekends"),
        bio = "Turns dense chapters into clear summaries and practice quizzes."
    ),
    Tutor(
        id = "t9", name = "Hannah Cole", major = "Physics", year = "Senior",
        rating = 4.8, sessions = 119,
        courses = listOf("PHYS 220A", "PHYS 220B", "MATH 150A"),
        topics = listOf("physics", "mechanics", "kinematics", "force", "energy", "calculus"),
        availability = listOf("Evenings", "Weekends"),
        bio = "Starts every problem with a diagram, then shows how the math follows from it."
    ),
    Tutor(
        id = "t10", name = "Omar Hassan", major = "Economics", year = "Junior",
        rating = 4.6, sessions = 63,
        courses = listOf("ECON 160", "ECON 161"),
        topics = listOf("economics", "supply", "demand", "graphs", "elasticity"),
        availability = listOf("Mornings", "Afternoons"),
        bio = "Connects graphs and models to real examples so the concepts stick."
    )
)

val SampleStudyGroups = listOf(
    StudyGroup(
        id = "g1", course = "COMP 110", subjectName = "Computer Science",
        title = "Loop Busters", schedule = "Tue & Thu, 5:00 PM", location = "University Library",
        members = 5, capacity = 8,
        description = "Weekly practice on loops, arrays, and debugging."
    ),
    StudyGroup(
        id = "g2", course = "COMP 182", subjectName = "Computer Science",
        title = "Data Structures Lab", schedule = "Mon & Wed, 6:00 PM", location = "Online",
        members = 4, capacity = 8,
        description = "Trace through linked lists, trees, and maps together."
    ),
    StudyGroup(
        id = "g3", course = "MATH 150A", subjectName = "Math",
        title = "Calc I Crew", schedule = "Mon & Wed, 4:00 PM", location = "Online",
        members = 6, capacity = 10,
        description = "Work through problem sets together before quizzes."
    ),
    StudyGroup(
        id = "g4", course = "MATH 150B", subjectName = "Math",
        title = "Integral Squad", schedule = "Sat, 12:00 PM", location = "University Library",
        members = 3, capacity = 8,
        description = "Integration techniques and series practice."
    ),
    StudyGroup(
        id = "g5", course = "BIOL 106", subjectName = "Biology",
        title = "Cell Biology Cram", schedule = "Sun, 2:00 PM", location = "Online",
        members = 4, capacity = 6,
        description = "Quiz each other with flashcards and diagrams."
    ),
    StudyGroup(
        id = "g6", course = "CHEM 101", subjectName = "Chemistry",
        title = "Chem Lab Prep", schedule = "Wed, 6:00 PM", location = "University Library",
        members = 7, capacity = 8,
        description = "Prep for labs and review stoichiometry problems."
    ),
    StudyGroup(
        id = "g7", course = "ENGL 155", subjectName = "English",
        title = "Essay Workshop", schedule = "Fri, 11:00 AM", location = "Online",
        members = 3, capacity = 6,
        description = "Swap drafts and give each other peer feedback."
    ),
    StudyGroup(
        id = "g8", course = "PSY 150", subjectName = "Psychology",
        title = "Psych Study Hall", schedule = "Thu, 3:00 PM", location = "University Library",
        members = 5, capacity = 10,
        description = "Chapter summaries and practice quizzes."
    ),
    StudyGroup(
        id = "g9", course = "PHYS 220A", subjectName = "Physics",
        title = "Mechanics Problem Lab", schedule = "Sat, 1:00 PM", location = "University Library",
        members = 8, capacity = 8,
        description = "Free-body diagrams and kinematics, one problem at a time."
    )
)

// ---------------------------------------------------------------------------
// Matching logic
// ---------------------------------------------------------------------------

private val courseRegex = Regex("""\b([A-Za-z]{2,4})\s?-?(\d{2,3}[A-Za-z]?)\b""")

private const val MAX_SCORE = 110

private fun hasPrefix(course: String, subject: Subject): Boolean =
    subject.prefixes.any { course.startsWith("$it ") }

/** Pulls a course code and/or a subject out of what the student wrote. */
fun analyzeRequest(text: String): RequestAnalysis {
    val lower = text.lowercase()

    val course = courseRegex.findAll(text)
        .map { "${it.groupValues[1].uppercase()} ${it.groupValues[2].uppercase()}" }
        .firstOrNull { code -> Subjects.any { hasPrefix(code, it) } }

    val subject = course?.let { c -> Subjects.firstOrNull { hasPrefix(c, it) } }
        ?: Subjects.firstOrNull { s -> s.keywords.any { lower.contains(it) } }

    return RequestAnalysis(course, subject)
}

/** Courses that at least one sample tutor covers for the given subject. */
fun coursesFor(subject: Subject?): List<String> {
    if (subject == null) return emptyList()

    return SampleTutors
        .flatMap { it.courses }
        .filter { hasPrefix(it, subject) }
        .distinct()
        .sorted()
}

fun subjectForMajor(major: String): Subject? {
    val lower = major.lowercase()
    if (lower.isBlank()) return null

    return Subjects.firstOrNull { s -> s.majorKeywords.any { lower.contains(it) } }
}

/** Ranks tutors and returns the top 3 with plain-language reasons. */
fun matchTutors(
    subject: Subject?,
    course: String?,
    description: String,
    slots: Set<String>,
    major: String
): List<TutorMatch> {
    val lower = description.lowercase()

    data class Scored(val match: TutorMatch, val relevant: Boolean, val score: Int)

    val scored = SampleTutors.map { tutor ->
        var score = 0
        val reasons = mutableListOf<String>()

        val exactCourse = course != null && course in tutor.courses
        val coversSubject = subject != null && tutor.courses.any { hasPrefix(it, subject) }

        if (exactCourse) {
            score += 50
            reasons += "Has tutored $course"
        } else if (coversSubject) {
            score += 30
            reasons += "Covers ${subject!!.name} courses"
        }

        val topicHits = tutor.topics.count { lower.contains(it) }
        if (topicHits > 0) {
            score += minOf(topicHits, 3) * 5
            reasons += "Strong in the topics you mentioned"
        }

        val overlap = tutor.availability.filter { it in slots }
        if (overlap.isNotEmpty()) {
            score += overlap.size * 8
            reasons += "Free ${overlap.joinToString(", ").lowercase()}"
        }

        if (major.isNotBlank() && tutor.major.equals(major.trim(), ignoreCase = true)) {
            score += 3
            reasons += "Same major as you"
        }

        score += (tutor.rating * 2).toInt()
        reasons += "${tutor.rating} ★ from ${tutor.sessions} sessions"

        val percent = (score * 100 / MAX_SCORE).coerceIn(35, 99)

        Scored(
            match = TutorMatch(tutor, percent, reasons),
            relevant = exactCourse || coversSubject,
            score = score
        )
    }

    val relevant = scored.filter { it.relevant }
    val pool = relevant.ifEmpty { scored }

    return pool
        .sortedByDescending { it.score }
        .take(3)
        .map { item ->
            if (relevant.isEmpty()) {
                item.match.copy(
                    reasons = listOf("Closest option, no tutor for this subject yet") + item.match.reasons
                )
            } else {
                item.match
            }
        }
}

private fun aiTip(subject: Subject?): String = when (subject?.name) {
    "Computer Science" ->
        "Ask AI to explain an error or a concept, then write the fix yourself. Never submit code you can't explain."
    "Math" ->
        "Work the problem first, then ask AI to check your steps or give a hint instead of the full answer."
    "English" ->
        "Use AI to brainstorm or critique your structure, but draft in your own words and cite AI help if your instructor requires it."
    else ->
        "Use AI to explain ideas and quiz you, not to do the assignment. Check your syllabus, since AI rules differ by class."
}

/** A short list of study suggestions based on the subject and what the student needs most. */
fun resourcesFor(subject: Subject?, need: String): List<StudyResource> {
    val resources = mutableListOf<StudyResource>()

    resources += when (need) {
        "Homework help" -> StudyResource(
            "Drop-in tutoring and office hours",
            "Bring the problems you're stuck on and work through them with someone."
        )
        "Exam prep" -> StudyResource(
            "Practice exams and study guides",
            "Do timed practice questions, then review the ones you missed."
        )
        "Understanding concepts" -> StudyResource(
            "Concept walkthroughs",
            "Re-learn the idea step by step before going back to the homework."
        )
        "Project or paper feedback" -> StudyResource(
            "Draft review session",
            "Get feedback on structure and clarity before you submit."
        )
        else -> StudyResource(
            "Catch-up plan",
            "List the topics you've missed and cover one per study session."
        )
    }

    resources += when (subject?.name) {
        "Computer Science" -> StudyResource(
            "Debugging checklist",
            "Read the error, find the line, and test with tiny inputs before asking for help."
        )
        "Math" -> StudyResource(
            "Practice problem sets",
            "Do a few problems per topic every day instead of cramming before the exam."
        )
        "Physics" -> StudyResource(
            "Diagram-first problem solving",
            "Draw the situation and label what you know before touching any equations."
        )
        "Chemistry" -> StudyResource(
            "Unit and equation drills",
            "Practice balancing equations and converting units until it's automatic."
        )
        "Biology" -> StudyResource(
            "Flashcards and diagrams",
            "Quiz yourself on terms and redraw processes from memory."
        )
        "English" -> StudyResource(
            "Writing center sessions",
            "Get feedback on your thesis and structure from a trained reader."
        )
        "Psychology" -> StudyResource(
            "Chapter summaries",
            "Summarize each section in your own words, then quiz yourself."
        )
        "Economics" -> StudyResource(
            "Graph practice",
            "Redraw supply and demand shifts until you can explain each one."
        )
        else -> StudyResource(
            "Library study spaces",
            "Book a quiet room or find a spot to study with others."
        )
    }

    resources += StudyResource("Using AI responsibly", aiTip(subject))

    return resources
}