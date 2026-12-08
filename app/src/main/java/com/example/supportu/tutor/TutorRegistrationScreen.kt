
package com.example.supportu.tutor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TutorRegistrationScreen(
    onRegisterClick: (
        String, String, String, String, String,
        String, String, String, String
    ) -> Unit = { _, _, _, _, _, _, _, _, _ -> },
    onBackClick: () -> Unit = {}
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var major by remember { mutableStateOf("") }
    var academicYear by remember { mutableStateOf("") }
    var biography by remember { mutableStateOf("") }
    var courses by remember { mutableStateOf("") }
    var tutoringFormat by remember { mutableStateOf("") }
    var availability by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    val backgroundColor = Color(0xFF0F0D13)
    val fieldColor = Color(0xFF36343B)
    val accentColor = Color(0xFFD0C3DF)
    val mutedColor = Color(0xFFBEB8C8)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 30.dp)
    ) {
        Text(
            text = "Create Tutor Account",
            color = Color.White,
            fontSize = 27.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Tell students a little about yourself and what you can help them learn.",
            color = mutedColor,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        @Composable
        fun RegistrationField(
            label: String,
            value: String,
            onValueChange: (String) -> Unit,
            singleLine: Boolean = true,
            keyboardType: KeyboardType = KeyboardType.Text,
            isPassword: Boolean = false
        ) {
            Text(
                text = label,
                color = Color.White,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            TextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = singleLine,
                minLines = if (singleLine) 1 else 3,
                placeholder = {
                    Text(label, color = mutedColor)
                },
                visualTransformation = if (isPassword) {
                    PasswordVisualTransformation()
                } else {
                    androidx.compose.ui.text.input.VisualTransformation.None
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = keyboardType
                ),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = fieldColor,
                    unfocusedContainerColor = fieldColor,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedIndicatorColor = accentColor,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedPlaceholderColor = mutedColor,
                    unfocusedPlaceholderColor = mutedColor
                ),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        RegistrationField(
            label = "Full Name",
            value = fullName,
            onValueChange = { fullName = it }
        )

        RegistrationField(
            label = "University Email",
            value = email,
            onValueChange = { email = it },
            keyboardType = KeyboardType.Email
        )

        RegistrationField(
            label = "Major",
            value = major,
            onValueChange = { major = it }
        )

        RegistrationField(
            label = "Academic Year",
            value = academicYear,
            onValueChange = { academicYear = it }
        )

        RegistrationField(
            label = "Biography",
            value = biography,
            onValueChange = { biography = it },
            singleLine = false
        )

        RegistrationField(
            label = "Courses You Can Tutor",
            value = courses,
            onValueChange = { courses = it },
            singleLine = false
        )

        RegistrationField(
            label = "Tutoring Format (In-person, Online, or Both)",
            value = tutoringFormat,
            onValueChange = { tutoringFormat = it }
        )

        RegistrationField(
            label = "Availability",
            value = availability,
            onValueChange = { availability = it },
            singleLine = false
        )

        RegistrationField(
            label = "Password",
            value = password,
            onValueChange = { password = it },
            keyboardType = KeyboardType.Password,
            isPassword = true
        )

        RegistrationField(
            label = "Confirm Password",
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            keyboardType = KeyboardType.Password,
            isPassword = true
        )

        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = Color(0xFFFFB4AB),
                fontSize = 13.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        Button(
            onClick = {
                errorMessage = when {
                    fullName.isBlank() ||
                            email.isBlank() ||
                            major.isBlank() ||
                            academicYear.isBlank() ||
                            biography.isBlank() ||
                            courses.isBlank() ||
                            tutoringFormat.isBlank() ||
                            availability.isBlank() ||
                            password.isBlank() ||
                            confirmPassword.isBlank() ->
                        "Please complete all fields."

                    !android.util.Patterns.EMAIL_ADDRESS
                        .matcher(email.trim()).matches() ->
                        "Please enter a valid email address."

                    password.length < 6 ->
                        "Password must be at least 6 characters."

                    password != confirmPassword ->
                        "Passwords do not match."

                    else -> ""
                }

                if (errorMessage.isEmpty()) {
                    onRegisterClick(
                        fullName.trim(),
                        email.trim(),
                        major.trim(),
                        academicYear.trim(),
                        biography.trim(),
                        courses.trim(),
                        tutoringFormat.trim(),
                        availability.trim(),
                        password
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = accentColor,
                contentColor = Color.Black
            ),
            shape = RoundedCornerShape(30.dp)
        ) {
            Text("Create Account", fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(
            onClick = onBackClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "Back to Tutor Login",
                color = mutedColor
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

