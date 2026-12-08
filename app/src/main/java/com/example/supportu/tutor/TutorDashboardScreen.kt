
package com.example.supportu.tutor

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val TutorBackground = Color(0xFF0F0D13)
private val TutorCard = Color(0xFF292430)
private val TutorPurple = Color(0xFFB784ED)
private val TutorMuted = Color(0xFFBEB8C8)

private data class DemoStudentRequest(
    val id: Int,
    val studentName: String,
    val course: String,
    val description: String,
    val format: String
)

@Composable
fun TutorDashboardScreen(
    tutorName: String = "John Doe",
    onProfileClick: () -> Unit = {},
    onRequestsClick: () -> Unit = {},
    onAvailabilityClick: () -> Unit = {},
    onResourceClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {}
) {
    var requests by remember {
        mutableStateOf(
            listOf(
                DemoStudentRequest(
                    1,
                    "Emily Johnson",
                    "COMP 110",
                    "I'm having trouble understanding loops and arrays.",
                    "Online"
                ),
                DemoStudentRequest(
                    2,
                    "Michael Chen",
                    "COMP 282",
                    "I need help preparing for my upcoming exam.",
                    "In-person"
                ),
                DemoStudentRequest(
                    3,
                    "Sophia Williams",
                    "ACCT 220",
                    "I need help understanding accounting concepts.",
                    "Online"
                )
            )
        )
    }

    var acceptedRequests by remember {
        mutableStateOf(emptyList<DemoStudentRequest>())
    }

    Scaffold(
        containerColor = TutorBackground,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "SupportU",
                        color = Color.White,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Tutor Dashboard",
                        color = TutorMuted,
                        fontSize = 13.sp
                    )
                }

                IconButton(onClick = onLogoutClick) {
                    Icon(
                        Icons.Default.Logout,
                        contentDescription = "Log out",
                        tint = Color.White
                    )
                }
            }
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                horizontal = 20.dp,
                vertical = 12.dp
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            item {
                Column {
                    Text(
                        "Welcome back, $tutorName!",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(
                        "Here's what's happening with your tutoring activity.",
                        color = TutorMuted,
                        fontSize = 13.sp
                    )
                }
            }

            // Dashboard statistics
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardStatCard(
                        title = "Pending",
                        value = requests.size.toString(),
                        icon = Icons.Default.Schedule,
                        modifier = Modifier.weight(1f)
                    )

                    DashboardStatCard(
                        title = "Upcoming",
                        value = acceptedRequests.size.toString(),
                        icon = Icons.Default.Event,
                        modifier = Modifier.weight(1f)
                    )

                    DashboardStatCard(
                        title = "Courses",
                        value = "3",
                        icon = Icons.Default.School,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Quick actions
            item {
                Column {
                    Text(
                        "Quick Actions",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(12.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickActionCard(
                            title = "My Profile",
                            icon = Icons.Default.Person,
                            modifier = Modifier.weight(1f),
                            onClick = onProfileClick
                        )

                        QuickActionCard(
                            title = "Availability",
                            icon = Icons.Default.CalendarMonth,
                            modifier = Modifier.weight(1f),
                            onClick = onAvailabilityClick
                        )

                        QuickActionCard(
                            title = "Requests",
                            icon = Icons.Default.Mail,
                            modifier = Modifier.weight(1f),
                            onClick = onRequestsClick
                        )
                    }
                }
            }

            // Incoming requests
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Incoming Requests",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )

                    TextButton(onClick = onRequestsClick) {
                        Text(
                            "View All",
                            color = TutorPurple
                        )
                    }
                }
            }

            if (requests.isEmpty()) {
                item {
                    EmptyDashboardCard(
                        message = "You're all caught up! No pending requests."
                    )
                }
            } else {
                items(
                    items = requests,
                    key = { it.id }
                ) { request ->

                    StudentRequestCard(
                        request = request,
                        onAccept = {
                            acceptedRequests =
                                acceptedRequests + request

                            requests = requests.filter {
                                it.id != request.id
                            }
                        },
                        onDecline = {
                            requests = requests.filter {
                                it.id != request.id
                            }
                        }
                    )
                }
            }

            // Upcoming sessions
            item {
                Text(
                    "Upcoming Sessions",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (acceptedRequests.isEmpty()) {
                item {
                    EmptyDashboardCard(
                        message = "Accepted tutoring requests will appear here."
                    )
                }
            } else {
                items(acceptedRequests) { session ->
                    AcceptedSessionCard(session)
                }
            }

            // Courses
            item {
                Column {
                    Text(
                        "My Courses",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(12.dp))

                    CourseCard("COMP 110", "Introduction to Programming")
                    CourseCard("COMP 282", "Advanced Data Structures")
                    CourseCard("ACCT 220", "Introduction to Financial Accounting")
                }
            }

            // CSUN resources
            item {
                Column {
                    Text(
                        "CSUN Resources",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(12.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = TutorCard
                        ),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.School,
                                    contentDescription = null,
                                    tint = TutorPurple,
                                    modifier = Modifier.size(30.dp)
                                )

                                Spacer(Modifier.width(12.dp))

                                Column {
                                    Text(
                                        "Learning Resource Center",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )

                                    Text(
                                        "California State University, Northridge",
                                        color = TutorMuted,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            Spacer(Modifier.height(12.dp))

                            Text(
                                "Academic support, tutoring, workshops, " +
                                        "and additional learning resources.",
                                color = TutorMuted,
                                fontSize = 13.sp
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                "University Library, 3rd Floor, East Wing",
                                color = Color.White,
                                fontSize = 12.sp
                            )

                            Text(
                                "18111 Nordhoff Street, Northridge, CA",
                                color = TutorMuted,
                                fontSize = 11.sp
                            )

                            Spacer(Modifier.height(12.dp))

                            OutlinedButton(
                                onClick = onResourceClick,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = TutorPurple
                                )
                            ) {
                                Text("Explore CSUN Resources")
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    "Demo dashboard • Sample tutor information",
                    color = TutorMuted,
                    fontSize = 11.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                    ,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun DashboardStatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(110.dp),
        colors = CardDefaults.cardColors(
            containerColor = TutorCard
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = TutorPurple,
                modifier = Modifier.size(22.dp)
            )

            Text(
                value,
                color = Color.White,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                title,
                color = TutorMuted,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(105.dp),
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = TutorCard
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = TutorPurple,
                modifier = Modifier.size(25.dp)
            )

            Spacer(Modifier.height(8.dp))

            Text(
                title,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun StudentRequestCard(
    request: DemoStudentRequest,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = TutorCard
        ),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(42.dp),
                    shape = CircleShape,
                    color = TutorPurple.copy(alpha = 0.2f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            request.studentName.take(1),
                            color = TutorPurple,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        request.studentName,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )

                    Text(
                        request.course,
                        color = TutorPurple,
                        fontSize = 12.sp
                    )
                }

                Surface(
                    color = Color(0xFFFFCC80).copy(alpha = 0.15f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        "Pending",
                        color = Color(0xFFFFCC80),
                        fontSize = 10.sp,
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 6.dp
                        )
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                request.description,
                color = TutorMuted,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (request.format == "Online") {
                        Icons.Default.Videocam
                    } else {
                        Icons.Default.LocationOn
                    },
                    contentDescription = null,
                    tint = TutorPurple,
                    modifier = Modifier.size(17.dp)
                )

                Spacer(Modifier.width(6.dp))

                Text(
                    request.format,
                    color = TutorMuted,
                    fontSize = 12.sp
                )
            }

            Spacer(Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onAccept,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TutorPurple
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("Accept")
                }

                OutlinedButton(
                    onClick = onDecline,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFFFF8A80)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("Decline")
                }
            }
        }
    }
}

@Composable
private fun AcceptedSessionCard(
    session: DemoStudentRequest
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = TutorCard
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.EventAvailable,
                contentDescription = null,
                tint = Color(0xFF81E6B4),
                modifier = Modifier.size(28.dp)
            )

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    session.studentName,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    session.course,
                    color = TutorMuted,
                    fontSize = 12.sp
                )
            }

            Text(
                "Accepted",
                color = Color(0xFF81E6B4),
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun CourseCard(
    courseCode: String,
    courseName: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 9.dp),
        colors = CardDefaults.cardColors(
            containerColor = TutorCard
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier.padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.MenuBook,
                contentDescription = null,
                tint = TutorPurple,
                modifier = Modifier.size(24.dp)
            )

            Spacer(Modifier.width(12.dp))

            Column {
                Text(
                    courseCode,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )

                Text(
                    courseName,
                    color = TutorMuted,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun EmptyDashboardCard(
    message: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = TutorCard
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Info,
                contentDescription = null,
                tint = TutorPurple
            )

            Spacer(Modifier.width(10.dp))

            Text(
                message,
                color = TutorMuted,
                fontSize = 13.sp
            )
        }
    }
}
