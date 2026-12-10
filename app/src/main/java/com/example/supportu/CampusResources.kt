package com.example.supportu

/** One row of detail text in a campus resource popup, e.g. "Location" -> "University Library, 3rd floor". */
data class ResourceDetail(val label: String, val value: String)

data class CampusResource(
    val title: String,
    val summary: String,
    val details: List<ResourceDetail>,
    val linkLabel: String,
    val linkUrl: String
)

// Source: csun.edu pages for each service, checked Dec 2026.
// Hours and locations change, so every popup links to the official page.
val CampusResources = listOf(
    CampusResource(
        title = "Tutoring",
        summary = "The Learning Resource Center (LRC) offers one-on-one and group tutoring " +
                "and supplemental instruction classes to help you do better in your courses.",
        details = listOf(
            ResourceDetail("Location", "University Library, 3rd Floor, East Wing"),
            ResourceDetail("Office hours", "Mon–Fri, 8:00 AM – 5:00 PM"),
            ResourceDetail("SMART Lab", "Mon–Thu, 10:00 AM – 4:00 PM (in person and online)"),
            ResourceDetail("Writing Center", "Mon–Thu 10 AM – 4 PM, Fri 10 AM – 3 PM; online Sun–Fri"),
            ResourceDetail("Phone", "(818) 677-2033"),
            ResourceDetail("Email", "lrc@csun.edu"),
            ResourceDetail("Booking", "Appointments aren't made by email. Use the CSUN student scheduling system or the LRC website."),
            ResourceDetail("Also", "Some departments run their own tutoring, such as the Mathematics Tutoring Center.")
        ),
        linkLabel = "Open LRC website",
        linkUrl = "https://www.csun.edu/learning-resource-center"
    ),
    CampusResource(
        title = "Library",
        summary = "The University Library is in the center of campus, with study spaces, " +
                "research help, and technology you can borrow.",
        details = listOf(
            ResourceDetail("Study spaces", "Learning Commons for group study, Quiet Study Lounge (4th floor, east wing), and study rooms you can reserve online on floors 2–4."),
            ResourceDetail("Research help", "Librarians at the Reference Desk, plus live chat, email, and text. Subject specialists take appointments."),
            ResourceDetail("Borrowing", "Books, course reserves, and tech (laptops, accessories) from Guest Services and Library Technology Services."),
            ResourceDetail("Computers", "Windows and Apple desktops, printing, and free scanners."),
            ResourceDetail("Creative Maker Studio", "Multimedia design and free 3D printing."),
            ResourceDetail("Hours", "Change each semester. Check the library website.")
        ),
        linkLabel = "Open library website",
        linkUrl = "https://library.csun.edu"
    ),
    CampusResource(
        title = "Advising",
        summary = "Academic advisors help you pick classes, plan your degree, and stay on track " +
                "to graduate. Where you go depends on your major.",
        details = listOf(
            ResourceDetail("Find your advisor", "CSUN University Advising lists the advisement office for your college and major."),
            ResourceDetail("Matador Advising Hub", "Advises Exploratory (undecided) students and new international F-1 undergraduates. Extended University Commons, Room 150."),
            ResourceDetail("Hub hours", "Mon–Thu 8:30 AM – 5:00 PM, Fri 8:30 AM – 4:00 PM"),
            ResourceDetail("Hub phone", "(818) 677-2900")
        ),
        linkLabel = "Find my advisement office",
        linkUrl = "https://www.csun.edu/university-advising"
    ),
    CampusResource(
        title = "Workshops",
        summary = "The LRC runs workshops on writing and study skills. " +
                "Sign up through the CSUN student scheduling system.",
        details = listOf(
            ResourceDetail("Writing", "Pre-writing & Outlining, Writing Powerful Paragraphs, Revising with Confidence, Proofread Like a Professional, APA/MLA/Chicago Style."),
            ResourceDetail("Research papers", "Working with Sources, Annotated Bibliography, Literature Review, Writing the Abstract."),
            ResourceDetail("Career writing", "Personal Statements, Scholarship Essays, Cover Letters, Resumes."),
            ResourceDetail("Skills", "Group Work That Works, Presentations That Succeed."),
            ResourceDetail("Sign up", "Registration opens 2 weeks ahead and closes 1 hour before the start. Arriving 10+ minutes late may mean you aren't admitted."),
            ResourceDetail("Format", "Some are online (Zoom link in your booking), others in person.")
        ),
        linkLabel = "See LRC workshops",
        linkUrl = "https://www.csun.edu/undergraduate-studies/learning-resource-center/lrc-workshops-and-special-events"
    )
)