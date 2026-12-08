@file:OptIn(ExperimentalLayoutApi::class)

package com.example.supportu

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

private val GroupBackground = Color(0xFF0F0D13)
private val GroupCard = Color(0xFF292430)
private val GroupPurple = Color(0xFFB784ED)
private val GroupSelected = Color(0xFF70538E)
private val GroupMuted = Color(0xFFBEB8C8)
private val GroupGreen = Color(0xFF81E6B4)

@Composable
fun StudyGroupsScreen(
    onBack: () -> Unit = {},
    onNavigate: (Int) -> Unit = {}
) {
    val context = LocalContext.current

    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All") }
    var joined by remember { mutableStateOf(setOf<String>()) }
    var major by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }

    BackHandler(onBack = onBack)

    // Load the student's major and the groups they've already joined
    LaunchedEffect(Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid

        if (uid == null) {
            loading = false
        } else {
            FirebaseFirestore.getInstance()
                .collection("students")
                .document(uid)
                .get()
                .addOnSuccessListener { doc ->
                    major = doc.getString("major") ?: ""
                    joined = (doc.get("joinedGroups") as? List<*>)
                        ?.filterIsInstance<String>()
                        ?.toSet()
                        ?: emptySet()
                    loading = false
                }
                .addOnFailureListener {
                    loading = false
                }
        }
    }

    fun toggleGroup(group: StudyGroup) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val wasJoined = group.id in joined

        // Update the screen right away, undo if saving fails
        joined = if (wasJoined) joined - group.id else joined + group.id

        val change = if (wasJoined) {
            FieldValue.arrayRemove(group.id)
        } else {
            FieldValue.arrayUnion(group.id)
        }

        FirebaseFirestore.getInstance()
            .collection("students")
            .document(uid)
            .update("joinedGroups", change)
            .addOnFailureListener { exception ->
                joined = if (wasJoined) joined + group.id else joined - group.id

                Toast.makeText(
                    context,
                    "Unable to update group: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    val mySubject = subjectForMajor(major)
    val filters = listOfNotNull("All", "Joined", if (mySubject != null) "My major" else null)

    val groups = SampleStudyGroups.filter { group ->
        val matchesQuery = query.isBlank() ||
                group.title.contains(query, ignoreCase = true) ||
                group.course.contains(query, ignoreCase = true) ||
                group.subjectName.contains(query, ignoreCase = true)

        val matchesFilter = when (filter) {
            "Joined" -> group.id in joined
            "My major" -> mySubject != null && group.subjectName == mySubject.name
            else -> true
        }

        matchesQuery && matchesFilter
    }

    Scaffold(
        containerColor = GroupBackground,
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
                    "Study Groups",
                    color = Color.White,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                "Join a group for your class and study together.",
                color = GroupMuted,
                fontSize = 14.sp
            )

            TextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text("Search by class or group name", fontSize = 13.sp)
                },
                leadingIcon = {
                    Icon(Icons.Default.Search, null)
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(25.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = GroupCard,
                    unfocusedContainerColor = GroupCard,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = GroupPurple
                )
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { option ->
                    val selected = filter == option

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) GroupSelected else GroupCard)
                            .clickable { filter = option }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text(
                            if (option == "Joined") "Joined (${joined.size})" else option,
                            color = if (selected) Color.White else GroupMuted,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            if (loading) {
                Text("Loading your groups…", color = GroupMuted, fontSize = 13.sp)
            }

            groups.forEach { group ->
                GroupCardItem(
                    group = group,
                    isJoined = group.id in joined,
                    onToggle = { toggleGroup(group) }
                )
            }

            if (groups.isEmpty() && !loading) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = GroupCard),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Groups,
                            contentDescription = null,
                            tint = GroupPurple,
                            modifier = Modifier.size(36.dp)
                        )

                        Spacer(Modifier.width(16.dp))

                        Column {
                            Text(
                                if (filter == "Joined") "No groups joined yet" else "No groups found",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (filter == "Joined") "Join a group to see it here."
                                else "Try a different class or clear your search.",
                                color = GroupMuted,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupCardItem(
    group: StudyGroup,
    isJoined: Boolean,
    onToggle: () -> Unit
) {
    // Sample member counts don't include the student, so add them when joined
    val memberCount = group.members + if (isJoined) 1 else 0
    val isFull = !isJoined && group.members >= group.capacity

    Card(
        colors = CardDefaults.cardColors(containerColor = GroupCard),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        group.title,
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "${group.course} • ${group.subjectName}",
                        color = GroupMuted,
                        fontSize = 12.sp
                    )
                }

                if (isJoined) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(GroupSelected)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("Joined", color = Color.White, fontSize = 11.sp)
                    }
                }
            }

            Text(
                group.description,
                color = Color.White,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                GroupInfoRow(Icons.Default.Schedule, group.schedule)
                GroupInfoRow(Icons.Default.Place, group.location)
                GroupInfoRow(
                    Icons.Default.Groups,
                    "$memberCount / ${group.capacity} members"
                )
            }

            if (isJoined) {
                OutlinedButton(
                    onClick = onToggle,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Text("Leave group", color = GroupPurple, fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = onToggle,
                    enabled = !isFull,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GroupSelected,
                        contentColor = Color.White,
                        disabledContainerColor = GroupBackground,
                        disabledContentColor = GroupMuted
                    )
                ) {
                    Text(
                        if (isFull) "Group full" else "Join group",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun GroupInfoRow(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            icon,
            contentDescription = null,
            tint = GroupGreen,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(text, color = GroupMuted, fontSize = 13.sp)
    }
}