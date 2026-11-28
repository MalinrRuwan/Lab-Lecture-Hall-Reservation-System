package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.myapplication.data.AppDatabase
import com.example.myapplication.data.User
import com.example.myapplication.ui.DashboardScreen
import com.example.myapplication.ui.LoginScreen
import com.example.myapplication.ui.RegisterScreen
import com.example.myapplication.ui.ReservationDetailScreen
import com.example.myapplication.ui.ScheduleFormScreen
import com.example.myapplication.ui.WelcomeScreen
import com.example.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val db = AppDatabase(this)
        setContent {
            MyApplicationTheme {
                AppNavigation(db)
            }
        }
    }
}

/** Simple screen state; keeps navigation without an extra dependency. */
private sealed interface Screen {
    data object Welcome : Screen
    data object Login : Screen
    data object Register : Screen
    data object Dashboard : Screen
    data class Detail(val reservationId: Long) : Screen
    data class Form(val reservationId: Long?) : Screen
}

@Composable
private fun AppNavigation(db: AppDatabase) {
    var screen by remember { mutableStateOf<Screen>(Screen.Welcome) }
    var signedInUser by remember { mutableStateOf<User?>(null) }
    val canManage = signedInUser?.role == "Lecturer"

    when (val current = screen) {
        Screen.Welcome -> WelcomeScreen(
            onLogin = { screen = Screen.Login },
            onRegister = { screen = Screen.Register }
        )

        Screen.Login -> LoginScreen(
            db = db,
            onSignIn = { id ->
                signedInUser = db.getUser(id)
                screen = Screen.Dashboard
            },
            onRegister = { screen = Screen.Register },
            onBack = { screen = Screen.Welcome }
        )

        Screen.Register -> RegisterScreen(
            db = db,
            onDone = { screen = Screen.Login },
            onBack = { screen = Screen.Login }
        )

        Screen.Dashboard -> DashboardScreen(
            db = db,
            user = signedInUser,
            onOpenDetail = { id -> screen = Screen.Detail(id) },
            onAddSchedule = { if (canManage) screen = Screen.Form(null) },
            onLogout = {
                signedInUser = null
                screen = Screen.Welcome
            }
        )

        is Screen.Detail -> ReservationDetailScreen(
            db = db,
            reservationId = current.reservationId,
            canManage = canManage,
            onBack = { screen = Screen.Dashboard },
            onEdit = { if (canManage) screen = Screen.Form(current.reservationId) },
            onDeleted = { screen = Screen.Dashboard }
        )

        is Screen.Form -> ScheduleFormScreen(
            db = db,
            reservationId = current.reservationId,
            onDone = { screen = Screen.Dashboard }
        )
    }
}
