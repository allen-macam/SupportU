
package com.example.supportu

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import com.example.supportu.tutor.TutorDashboardScreen
import com.example.supportu.tutor.TutorLoginScreen
import com.example.supportu.tutor.TutorRegistrationScreen
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

// Temporary demo account. This is kept in app memory only.
private data class DemoTutorAccount(
    val fullName: String,
    val email: String,
    val major: String,
    val academicYear: String,
    val biography: String,
    val courses: String,
    val tutoringFormat: String,
    val availability: String,
    val password: String
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val auth = FirebaseAuth.getInstance()
        val db = FirebaseFirestore.getInstance()

        setContent {
            var showRegister by remember { mutableStateOf(false) }
            var showTutorLogin by remember { mutableStateOf(false) }
            var showTutorRegister by remember { mutableStateOf(false) }

            var isRegistering by remember { mutableStateOf(false) }
            var isLoggedIn by remember {
                mutableStateOf(auth.currentUser != null)
            }

            // Temporary tutor demo account
            var demoTutorAccount by remember {
                mutableStateOf<DemoTutorAccount?>(null)
            }

            var isTutorLoggedIn by remember {
                mutableStateOf(false)
            }

            var studentUsername by remember {
                mutableStateOf("Student")
            }

            var showAcademic by remember { mutableStateOf(false) }
            var showFinancial by remember { mutableStateOf(false) }
            var showCareer by remember { mutableStateOf(false) }
            var showCommunity by remember { mutableStateOf(false) }
            var showProfile by remember { mutableStateOf(false) }

            var studentEmail by remember { mutableStateOf("") }
            var studentMajor by remember { mutableStateOf("") }
            var studentYear by remember { mutableStateOf("") }

            // Tabs: 0 Academic, 1 Career, 2 Home, 3 Financial, 4 Community
            fun goToTab(tab: Int) {
                showAcademic = tab == 0
                showCareer = tab == 1
                showFinancial = tab == 3
                showCommunity = tab == 4
            }

            fun logOut() {
                auth.signOut()
                isLoggedIn = false
                studentUsername = "Student"
                studentEmail = ""
                studentMajor = ""
                studentYear = ""
                showRegister = false
                showTutorLogin = false
                showTutorRegister = false
                showAcademic = false
                showFinancial = false
                showCareer = false
                showCommunity = false
                showProfile = false
            }

            LaunchedEffect(isLoggedIn) {
                val user = auth.currentUser

                if (isLoggedIn && user != null) {
                    studentEmail = user.email ?: ""

                    db.collection("students")
                        .document(user.uid)
                        .get()
                        .addOnSuccessListener { document ->
                            studentUsername =
                                document.getString("username")
                                    ?.takeIf { it.isNotBlank() }
                                    ?: "Student"

                            studentMajor =
                                document.getString("major") ?: ""

                            studentYear =
                                document.getString("year") ?: ""
                        }
                }
            }

            MaterialTheme {
                when {

                    // --------------------------------
                    // TUTOR DASHBOARD
                    // --------------------------------
                    isTutorLoggedIn -> {
                        TutorDashboardScreen(
                            tutorName = demoTutorAccount?.fullName ?: "Tutor",

                            onProfileClick = {
                                Toast.makeText(
                                    this@MainActivity,
                                    "Tutor profile editing will be added later.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },

                            onRequestsClick = {
                                Toast.makeText(
                                    this@MainActivity,
                                    "You're viewing the sample tutoring requests.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },

                            onAvailabilityClick = {
                                Toast.makeText(
                                    this@MainActivity,
                                    "Availability editing will be added later.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },

                            onResourceClick = {
                                Toast.makeText(
                                    this@MainActivity,
                                    "CSUN resources will be connected here.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },

                            onLogoutClick = {
                                isTutorLoggedIn = false
                                showTutorLogin = true
                            }
                        )
                    }

                    // --------------------------------
                    // STUDENT APP
                    // --------------------------------
                    isLoggedIn -> {
                        when {
                            showProfile -> ProfileScreen(
                                username = studentUsername,
                                email = studentEmail,
                                major = studentMajor,
                                year = studentYear,

                                onSave = { major, year ->
                                    val uid = auth.currentUser?.uid

                                    if (uid != null) {
                                        db.collection("students")
                                            .document(uid)
                                            .update(
                                                mapOf(
                                                    "major" to major,
                                                    "year" to year
                                                )
                                            )
                                            .addOnSuccessListener {
                                                studentMajor = major
                                                studentYear = year

                                                Toast.makeText(
                                                    this@MainActivity,
                                                    "Profile saved!",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                            .addOnFailureListener { exception ->
                                                Toast.makeText(
                                                    this@MainActivity,
                                                    "Unable to save: ${exception.message}",
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            }
                                    }
                                },

                                onLogout = { logOut() },
                                onBack = { showProfile = false }
                            )

                            showAcademic -> AcademicScreen(
                                onBack = { showAcademic = false },
                                onNavigate = { goToTab(it) }
                            )

                            showFinancial -> FinancialScreen(
                                onBack = { showFinancial = false },
                                onNavigate = { goToTab(it) }
                            )

                            showCareer -> CareerScreen(
                                onBack = { showCareer = false },
                                onNavigate = { goToTab(it) }
                            )

                            showCommunity -> CommunityScreen(
                                onBack = { showCommunity = false },
                                onNavigate = { goToTab(it) }
                            )

                            else -> HomeScreen(
                                username = studentUsername,
                                onAcademicClick = {
                                    showAcademic = true
                                },
                                onFinancialClick = {
                                    showFinancial = true
                                },
                                onCareerClick = {
                                    showCareer = true
                                },
                                onCommunityClick = {
                                    showCommunity = true
                                },
                                onProfileClick = {
                                    showProfile = true
                                }
                            )
                        }
                    }

                    // --------------------------------
                    // TUTOR REGISTRATION
                    // --------------------------------
                    showTutorRegister -> {
                        TutorRegistrationScreen(

                            onBackClick = {
                                showTutorRegister = false
                                showTutorLogin = true
                            },

                            onRegisterClick = {
                                    fullName,
                                    email,
                                    major,
                                    academicYear,
                                    biography,
                                    courses,
                                    tutoringFormat,
                                    availability,
                                    password ->

                                // Save the demo account in memory
                                demoTutorAccount = DemoTutorAccount(
                                    fullName = fullName,
                                    email = email,
                                    major = major,
                                    academicYear = academicYear,
                                    biography = biography,
                                    courses = courses,
                                    tutoringFormat = tutoringFormat,
                                    availability = availability,
                                    password = password
                                )

                                showTutorRegister = false
                                showTutorLogin = true

                                Toast.makeText(
                                    this@MainActivity,
                                    "Demo tutor account created! You can now sign in.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        )
                    }

                    // --------------------------------
                    // TUTOR LOGIN
                    // --------------------------------
                    showTutorLogin -> {
                        TutorLoginScreen(

                            onLoginClick = { email, password ->
                                val account = demoTutorAccount

                                if (
                                    account != null &&
                                    email.trim().equals(
                                        account.email,
                                        ignoreCase = true
                                    ) &&
                                    password == account.password
                                ) {
                                    isTutorLoggedIn = true
                                    showTutorLogin = false

                                    Toast.makeText(
                                        this@MainActivity,
                                        "Welcome, ${account.fullName}!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else {
                                    Toast.makeText(
                                        this@MainActivity,
                                        "Demo account not found or password is incorrect. Please register first.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            },

                            onRegisterClick = {
                                showTutorLogin = false
                                showTutorRegister = true
                            },

                            onBackClick = {
                                showTutorLogin = false
                            }
                        )
                    }

                    // --------------------------------
                    // STUDENT REGISTRATION
                    // --------------------------------
                    showRegister -> {
                        RegisterScreen(
                            onBackClick = {
                                if (!isRegistering) {
                                    showRegister = false
                                }
                            },

                            onNextClick = { email, username, password ->

                                if (!isRegistering) {
                                    isRegistering = true

                                    auth.createUserWithEmailAndPassword(
                                        email.trim(),
                                        password
                                    ).addOnSuccessListener { result ->

                                        val user = result.user

                                        if (user != null) {
                                            val student = hashMapOf(
                                                "email" to email.trim(),
                                                "username" to username.trim(),
                                                "firstName" to "",
                                                "lastName" to "",
                                                "major" to "",
                                                "year" to ""
                                            )

                                            db.collection("students")
                                                .document(user.uid)
                                                .set(student)
                                                .addOnSuccessListener {
                                                    isRegistering = false

                                                    Toast.makeText(
                                                        this@MainActivity,
                                                        "Account created successfully!",
                                                        Toast.LENGTH_LONG
                                                    ).show()

                                                    auth.signOut()
                                                    showRegister = false
                                                }
                                                .addOnFailureListener { exception ->
                                                    isRegistering = false

                                                    Toast.makeText(
                                                        this@MainActivity,
                                                        "Profile save failed: ${exception.message}",
                                                        Toast.LENGTH_LONG
                                                    ).show()
                                                }
                                        } else {
                                            isRegistering = false

                                            Toast.makeText(
                                                this@MainActivity,
                                                "Unable to retrieve new account.",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    }.addOnFailureListener { exception ->
                                        isRegistering = false

                                        Toast.makeText(
                                            this@MainActivity,
                                            "Registration failed: ${exception.message}",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            }
                        )
                    }

                    // --------------------------------
                    // STUDENT LOGIN
                    // --------------------------------
                    else -> {
                        LoginScreen(
                            onRegisterClick = {
                                showRegister = true
                            },

                            onTutorLoginClick = {
                                showTutorLogin = true
                            },

                            onLoginClick = { email, password ->

                                auth.signInWithEmailAndPassword(
                                    email.trim(),
                                    password
                                ).addOnSuccessListener { result ->

                                    val user = result.user

                                    if (user != null) {
                                        db.collection("students")
                                            .document(user.uid)
                                            .get()
                                            .addOnSuccessListener { document ->
                                                studentUsername =
                                                    document.getString("username")
                                                        ?.takeIf { it.isNotBlank() }
                                                        ?: "Student"

                                                isLoggedIn = true
                                            }
                                            .addOnFailureListener { exception ->
                                                Toast.makeText(
                                                    this@MainActivity,
                                                    "Unable to load profile: ${exception.message}",
                                                    Toast.LENGTH_LONG
                                                ).show()

                                                studentUsername = "Student"
                                                isLoggedIn = true
                                            }
                                    }
                                }.addOnFailureListener {
                                    Toast.makeText(
                                        this@MainActivity,
                                        "Unable to sign in. Check your credentials.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
