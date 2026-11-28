package com.example.myapplication.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.AppDatabase
import com.example.myapplication.data.Validation
import com.example.myapplication.ui.theme.FieldOutline
import com.example.myapplication.ui.theme.Teal

@Composable
fun RegisterScreen(db: AppDatabase, onDone: () -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    var userId by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("Student") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(48.dp))
        Text("REGISTER", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        Spacer(Modifier.height(24.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(0.dp),
            border = BorderStroke(1.dp, FieldOutline)
        ) {
            Column(Modifier.padding(16.dp)) {
                LabeledTextField("User ID", userId, { userId = it; error = null })
                Spacer(Modifier.height(14.dp))
                LabeledTextField("Full Name", fullName, { fullName = it; error = null })
                Spacer(Modifier.height(14.dp))
                LabeledTextField("Password", password, { password = it; error = null }, isPassword = true)
                Spacer(Modifier.height(14.dp))
                LabeledTextField("Confirm Password", confirm, { confirm = it; error = null }, isPassword = true)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = role == "Student",
                        onClick = { role = "Student" },
                        colors = RadioButtonDefaults.colors(selectedColor = Teal)
                    )
                    Text("Student", fontSize = 13.sp, color = Color.Black)
                    Spacer(Modifier.width(8.dp))
                    RadioButton(
                        selected = role == "Lecturer",
                        onClick = { role = "Lecturer" },
                        colors = RadioButtonDefaults.colors(selectedColor = Teal)
                    )
                    Text("Lecturer", fontSize = 13.sp, color = Color.Black)
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        val problem = Validation.userIdError(userId)
                            ?: Validation.nameError(fullName)
                            ?: Validation.passwordError(password)
                            ?: Validation.confirmError(password, confirm)
                        if (problem != null) {
                            error = problem
                        } else if (!db.registerUser(userId, password, fullName, role)) {
                            error = "User ID already exists"
                        } else {
                            Toast.makeText(context, "Registered. Please sign in.", Toast.LENGTH_SHORT).show()
                            onDone()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Teal)
                ) { Text("Register", color = Color.White) }
            }
        }
        if (error != null) {
            Spacer(Modifier.height(12.dp))
            Text(error!!, color = Color(0xFFD32F2F), fontSize = 13.sp)
        }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onBack) { Text("Back to Login", color = Teal) }
    }
}
