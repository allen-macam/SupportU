package com.example.supportu

sealed class SearchAction {
    object StudyGuide : SearchAction()
    object ResponsibleAi : SearchAction()
    object StudyGroups : SearchAction()
    data class FindTutor(val description: String) : SearchAction()
    data class Resource(val resource: CampusResource) : SearchAction()
}

data class SearchHit(
    val kind: String,
    val title: String,
    val subtitle: String,
    val action: SearchAction
)

private class Searchable(
    val hit: SearchHit,
    val keywords: String
)

private fun features(query: String): List<Searchable> = listOf(
    Searchable(
        SearchHit("Feature", "Find a Tutor", "Get matched with a tutor for your class", SearchAction.FindTutor(query)),
        "tutor tutoring tutors help matched session session request math"
    ),
    Searchable(
        SearchHit("Feature", "Study Guide", "AI-made study guides for your courses", SearchAction.StudyGuide),
        "study guide exam test quiz midterm final notes practice questions review plan ai"
    ),
    Searchable(
        SearchHit("Feature", "Responsible AI Use", "Use AI for coursework the right way", SearchAction.ResponsibleAi),
        "ai chatgpt gemini cheating plagiarism honesty integrity responsible policy"
    ),
    Searchable(
        SearchHit("Feature", "Study Groups", "Find classmates to study with", SearchAction.StudyGroups),
        "study group groups classmates partners friends"
    )
)


fun searchAcademic(rawQuery: String): List<SearchHit> {
    val query = rawQuery.trim()
    val words = query.lowercase().split(Regex("\\s+")).filter { it.length >= 2 }
    if (words.isEmpty()) return emptyList()

    fun matches(vararg text: String): Boolean {
        val haystack = text.joinToString(" ").lowercase()
        return words.all { it in haystack }
    }

    val hits = mutableListOf<SearchHit>()

    features(query).filter { matches(it.hit.title, it.keywords) }
        .forEach { hits += it.hit }

    CampusResources
        .filter { r -> matches(r.title, r.summary, r.details.joinToString(" ") { it.label + " " + it.value }) }
        .forEach { hits += SearchHit("CSUN resource", it.title, it.summary.take(70) + "…", SearchAction.Resource(it)) }

    SampleStudyGroups
        .filter { matches(it.title, it.course, it.subjectName, it.description, it.location) }
        .take(3)
        .forEach { hits += SearchHit("Study group", it.title, "${it.course} • ${it.schedule}", SearchAction.StudyGroups) }

    SampleTutors
        .filter { t -> matches(t.name, t.major, t.courses.joinToString(" "), t.topics.joinToString(" "), t.bio) }
        .take(3)
        .forEach { hits += SearchHit("Tutor", it.name, it.courses.take(3).joinToString(", "), SearchAction.FindTutor(query)) }

    return hits.take(8)
}