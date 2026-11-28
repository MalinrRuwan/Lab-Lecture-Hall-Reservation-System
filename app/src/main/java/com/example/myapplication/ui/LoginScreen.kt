package com.example.myapplication.ui

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.data.AppDatabase
import com.example.myapplication.data.Validation
import com.example.myapplication.ui.theme.FieldOutline
import com.example.myapplication.ui.theme.Teal

@Composable
fun LoginScreen(
    db: AppDatabase,
    onSignIn: (String) -> Unit,
    onRegister: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE) }
    var userId by remember { mutableStateOf(prefs.getString("saved_user", "") ?: "") }
    var password by remember { mutableStateOf("") }
    var rememberMe by remember { mutableStateOf(prefs.getBoolean("remember", false)) }
    var error by remember { mutableStateOf<String?>(null) }
    var showForgot by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(64.dp))
        Text("LOGIN", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        Spacer(Modifier.height(40.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(0.dp),
            border = BorderStroke(1.dp, FieldOutline)
        ) {
            Column(Modifier.padding(16.dp)) {
                LabeledTextField("User ID", userId, { userId = it; error = null })
                Spacer(Modifier.height(16.dp))
                LabeledTextField(
                    "Password",
                    password,
                    { password = it; error = null },
                    isPassword = true
                )
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = {
                        val problem = Validation.userIdError(userId) ?: Validation.passwordError(password)
                        when {
                            problem != null -> error = problem
                            !db.isValidLogin(userId.trim(), password) -> error = "Invalid User ID or Password"
                            else -> {
                                prefs.edit()
                                    .putBoolean("remember", rememberMe)
                                    .putString("saved_user", if (rememberMe) userId.trim() else "")
                                    .apply()
                                onSignIn(userId.trim())
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Teal)
                ) { Text("Sign In", color = Color.White) }
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Forgot password?",
                        textDecoration = TextDecoration.Underline,
                        fontSize = 13.sp,
                        color = Color.Black,
                        modifier = Modifier.clickable { showForgot = true }
                    )
                    Spacer(Modifier.weight(1f))
                    Checkbox(
                        checked = rememberMe,
                        onCheckedChange = { rememberMe = it },
                        colors = CheckboxDefaults.colors(checkedColor = Teal)
                    )
                    Spacer(Modifier.width(2.dp))
                    Text("Remember Me", fontSize = 13.sp, color = Color.Black)
                }
            }
        }
        if (error != null) {
            Spacer(Modifier.height(12.dp))
            Text(error!!, color = Color(0xFFD32F2F), fontSize = 13.sp)
        }
        Spacer(Modifier.height(16.dp))
        TextButton(onClick = onRegister) { Text("New here? Register", color = Teal) }
        TextButton(onClick = onBack) { Text("Back", color = Color.Gray) }
    }

    if (showForgot) {
        AlertDialog(
            onDismissRequest = { showForgot = false },
            title = { Text("Forgot Password") },
            text = {
                Text(
                    "Demo accounts: STU001 / 1234 (Student) or LEC001 / 1234 (Lecturer). " +
                        "Contact the admin to reset a password."
                )
            },
            confirmButton = { TextButton(onClick = { showForgot = false }) { Text("OK") } }
        )
    }
}
