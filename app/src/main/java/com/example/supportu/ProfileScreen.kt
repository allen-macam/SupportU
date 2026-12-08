package com.example.supportu

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val ProfileBackground = Color(0xFF0F0D13)
private val ProfileCard = Color(0xFF292430)
private val ProfilePurple = Color(0xFFB784ED)
private val ProfileSelected = Color(0xFF70538E)
private val ProfileMuted = Color(0xFFBEB8C8)
private val ProfileRed = Color(0xFFE57373)

private val YearOptions = listOf(
    "Freshman", "Sophomore", "Junior", "Senior", "Graduate"
)

@Composable
fun ProfileScreen(
    username: String,
    email: String,
    major: String,
    year: String,
    onSave: (major: String, year: String) -> Unit,
    onLogout: () -> Unit,
    onBack: () -> Unit = {}
) {
    // remember(major/year) resets the fields when the saved values change
    var majorInput by remember(major) { mutableStateOf(major) }
    var yearInput by remember(year) { mutableStateOf(year) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val hasChanges = majorInput.trim() != major || yearInput != year

    BackHandler(onBack = onBack)

    Scaffold(containerColor = ProfileBackground) { padding ->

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

                    Text(
                        "Profile",
                        color = Color.White,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Avatar + name
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                            .background(ProfilePurple.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            username.firstOrNull()?.uppercase() ?: "S",
                            color = ProfilePurple,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        username,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    if (major.isNotBlank() || year.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            listOf(year, major)
                                .filter { it.isNotBlank() }
                                .joinToString(" • "),
                            color = ProfileMuted,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // Account info (read-only)
            item {
                Column {
                    Text(
                        "Account",
                        color = Color.White,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(12.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = ProfileCard),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            ProfileInfoRow(Icons.Default.Person, "Username", username)
                            ProfileInfoRow(
                                Icons.Default.Email,
                                "Email",
                                email.ifBlank { "Not available" }
                            )
                        }
                    }
                }
            }

            // About you (editable)
            item {
                Column {
                    Text(
                        "About You",
                        color = Color.White,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Helps us match you with the right tutors and resources.",
                        color = ProfileMuted,
                        fontSize = 13.sp
                    )

                    Spacer(Modifier.height(14.dp))

                    TextField(
                        value = majorInput,
                        onValueChange = { majorInput = it },
                        placeholder = {
                            Text("Major (e.g. Computer Science)", fontSize = 13.sp)
                        },
                        leadingIcon = {
                            Icon(Icons.Default.School, null)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(25.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = ProfileCard,
                            unfocusedContainerColor = ProfileCard,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )

                    Spacer(Modifier.height(14.dp))

                    Text(
                        "Year",
                        color = ProfileMuted,
                        fontSize = 13.sp
                    )

                    Spacer(Modifier.height(8.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(YearOptions) { option ->
                            val selected = option == yearInput

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (selected) ProfileSelected else ProfileCard
                                    )
                                    .clickable { yearInput = option }
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    option,
                                    color = if (selected) Color.White else ProfileMuted,
                                    fontSize = 13.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    Button(
                        onClick = { onSave(majorInput.trim(), yearInput) },
                        enabled = hasChanges,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(25.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ProfileSelected,
                            contentColor = Color.White,
                            disabledContainerColor = ProfileCard,
                            disabledContentColor = ProfileMuted
                        )
                    ) {
                        Text("Save Changes", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Log out
            item {
                OutlinedButton(
                    onClick = { showLogoutDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(25.dp),
                    border = BorderStroke(1.dp, ProfileRed),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = ProfileRed
                    )
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Log Out", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = ProfileCard,
            titleContentColor = Color.White,
            textContentColor = ProfileMuted,
            title = { Text("Log out?") },
            text = { Text("You'll need to sign in again to use SupportU.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
                ) {
                    Text("Log Out", color = ProfileRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel", color = ProfilePurple)
                }
            }
        )
    }
}

@Composable
private fun ProfileInfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            icon,
            contentDescription = null,
            tint = ProfilePurple,
            modifier = Modifier.size(26.dp)
        )

        Spacer(Modifier.width(16.dp))

        Column {
            Text(
                label,
                color = ProfileMuted,
                fontSize = 12.sp
            )
            Text(
                value,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }
}