package com.example.supportu

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val ResourcesBackground = Color(0xFF0F0D13)
private val ResourcesCard = Color(0xFF292430)
private val ResourcesPurple = Color(0xFFB784ED)
private val ResourcesMuted = Color(0xFFBEB8C8)

private data class AcademicStudyResource(
    val name: String,
    val description: String,
    val category: String,
    val url: String
)

private val AcademicStudyResources = listOf(
    AcademicStudyResource(
        "CSUN University Library",
        "Academic research, databases and textbooks",
        "General",
        "https://library.csun.edu/"
    ),
    AcademicStudyResource(
        "freeCodeCamp",
        "Free programming courses and coding exercises",
        "Computer Science",
        "https://www.freecodecamp.org/"
    ),
    AcademicStudyResource(
        "W3Schools",
        "Programming and web development tutorials",
        "Computer Science",
        "https://www.w3schools.com/"
    ),
    AcademicStudyResource(
        "Khan Academy",
        "Mathematics lessons and practice exercises",
        "Mathematics",
        "https://www.khanacademy.org/"
    ),
    AcademicStudyResource(
        "Desmos",
        "Interactive graphing calculator",
        "Mathematics",
        "https://www.desmos.com/calculator"
    ),
    AcademicStudyResource(
        "Purdue OWL",
        "Academic writing, grammar and citation guides",
        "Writing",
        "https://owl.purdue.edu/"
    ),
    AcademicStudyResource(
        "OpenStax",
        "Free science textbooks and learning materials",
        "Science",
        "https://openstax.org/"
    ),
    AcademicStudyResource(
        "MIT OpenCourseWare",
        "Free university-level course materials",
        "Science",
        "https://ocw.mit.edu/"
    ),
    AcademicStudyResource(
        "OpenStax Business",
        "Free business and economics textbooks",
        "Business",
        "https://openstax.org/subjects/business"
    ),
    AcademicStudyResource(
        "Duolingo",
        "Language learning and vocabulary practice",
        "Languages",
        "https://www.duolingo.com/"
    ),
    AcademicStudyResource(
        "Jisho",
        "Japanese dictionary and vocabulary reference",
        "Languages",
        "https://jisho.org/"
    )
)

@Composable
fun StudyResourcesScreen(
    onBack: () -> Unit = {},
    onNavigate: (Int) -> Unit = {}
) {
    val context = LocalContext.current

    var search by remember { mutableStateOf("") }
    var selectedCategory by remember {
        mutableStateOf("All")
    }

    val categories = listOf(
        "All",
        "General",
        "Computer Science",
        "Mathematics",
        "Writing",
        "Science",
        "Business",
        "Languages"
    )

    val filteredResources = AcademicStudyResources.filter { resource ->
        val matchesCategory =
            selectedCategory == "All" ||
                    resource.category == selectedCategory

        val matchesSearch =
            resource.name.contains(search, ignoreCase = true) ||
                    resource.description.contains(search, ignoreCase = true) ||
                    resource.category.contains(search, ignoreCase = true)

        matchesCategory && matchesSearch
    }

    BackHandler(onBack = onBack)

    Scaffold(
        containerColor = ResourcesBackground,
        bottomBar = {
            AcademicBottomBar(onNavigate = onNavigate)
        }
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }

                    Icon(
                        Icons.Default.School,
                        contentDescription = null,
                        tint = ResourcesPurple,
                        modifier = Modifier.size(36.dp)
                    )

                    Spacer(Modifier.width(12.dp))

                    Column {
                        Text(
                            "SupportU",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            "CSUN Student Hub",
                            color = ResourcesMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            item {
                Column {
                    Text(
                        "Study Resources",
                        color = Color.White,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        "Find learning materials and tools to succeed in your courses.",
                        color = ResourcesMuted,
                        fontSize = 14.sp
                    )
                }
            }

            item {
                TextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            "Search study resources...",
                            color = ResourcesMuted
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = null,
                            tint = ResourcesPurple
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(30.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = ResourcesCard,
                        unfocusedContainerColor = ResourcesCard,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = ResourcesPurple
                    )
                )
            }

            item {
                Text(
                    "Browse by subject",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = {
                                selectedCategory = category
                            },
                            label = {
                                Text(category)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = ResourcesCard,
                                selectedContainerColor = ResourcesPurple,
                                labelColor = ResourcesMuted,
                                selectedLabelColor = ResourcesBackground
                            ),
                            border = null
                        )
                    }
                }
            }

            item {
                Text(
                    if (selectedCategory == "All") {
                        "Available Resources"
                    } else {
                        "$selectedCategory Resources"
                    },
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                Text(
                    "${filteredResources.size} resources found",
                    color = ResourcesMuted,
                    fontSize = 12.sp
                )
            }

            if (filteredResources.isEmpty()) {
                item {
                    Text(
                        "No matching resources found.",
                        color = ResourcesMuted,
                        fontSize = 14.sp
                    )
                }
            }

            items(filteredResources) { resource ->
                AcademicStudyResourceCard(
                    resource = resource,
                    onClick = {
                        try {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse(resource.url)
                            )
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(
                                context,
                                "Unable to open resource",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun AcademicStudyResourceCard(
    resource: AcademicStudyResource,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = ResourcesCard
        )
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        ResourcesPurple.copy(alpha = 0.15f),
                        RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.MenuBook,
                    contentDescription = null,
                    tint = ResourcesPurple
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    resource.name,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    resource.description,
                    color = ResourcesMuted,
                    fontSize = 12.sp
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    resource.category,
                    color = ResourcesPurple,
                    fontSize = 11.sp
                )
            }

            Icon(
                Icons.Default.OpenInNew,
                contentDescription = "Open resource",
                tint = ResourcesPurple,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
