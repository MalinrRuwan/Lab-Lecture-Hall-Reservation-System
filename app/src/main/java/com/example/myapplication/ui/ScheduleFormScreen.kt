package com.example.myapplication.ui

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.R
import com.example.myapplication.data.AppDatabase
import com.example.myapplication.data.Reservation
import com.example.myapplication.data.Validation
import com.example.myapplication.ui.theme.FieldOutline
import com.example.myapplication.ui.theme.Teal

/** Lecturer-only form: [reservationId] null = create, otherwise edit. */
@Composable
fun ScheduleFormScreen(db: AppDatabase, reservationId: Long?, onDone: () -> Unit) {
    val existing = remember(reservationId) { reservationId?.let { db.reservation(it) } }
    var course by remember { mutableStateOf(existing?.course ?: "") }
    var month by remember { mutableStateOf(existing?.month ?: "JUNE") }
    var day by remember { mutableStateOf(existing?.day?.toString() ?: "10") }
    var year by remember { mutableStateOf(existing?.year?.toString() ?: "2024") }
    var startTime by remember { mutableStateOf(existing?.startTime ?: "8:00 AM") }
    var endTime by remember { mutableStateOf(existing?.endTime ?: "10:00 AM") }
    var hall by remember { mutableStateOf(existing?.hall ?: "SF 01") }
    var yearOfStudy by remember { mutableStateOf(existing?.yearOfStudy ?: "1st Year") }
    var status by remember { mutableStateOf(existing?.status ?: "Confirmed") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onDone) {
                Icon(painterResource(R.drawable.ic_back), "Back", tint = Color.Black)
            }
            Text(
                if (existing == null) "New Schedule" else "Edit Schedule",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(0.dp),
                border = BorderStroke(1.dp, FieldOutline)
            ) {
                Column(Modifier.padding(16.dp)) {
                    LabeledTextField("Course", course, { course = it; error = null })
                    Spacer(Modifier.height(12.dp))
                    LabeledTextField("Month (e.g. JUNE)", month, { month = it; error = null })
                    Spacer(Modifier.height(12.dp))
                    LabeledTextField("Day", day, { day = it; error = null }, isNumber = true)
                    Spacer(Modifier.height(12.dp))
                    LabeledTextField("Year", year, { year = it; error = null }, isNumber = true)
                    Spacer(Modifier.height(12.dp))
                    LabeledTextField("Start time", startTime, { startTime = it; error = null })
                    Spacer(Modifier.height(12.dp))
                    LabeledTextField("End time", endTime, { endTime = it; error = null })
                    Spacer(Modifier.height(12.dp))
                    LabeledTextField("Hall / Lab", hall, { hall = it; error = null })
                    Spacer(Modifier.height(12.dp))
                    LabeledTextField("Year of study", yearOfStudy, { yearOfStudy = it; error = null })
                    Spacer(Modifier.height(12.dp))
                    LabeledTextField("Status", status, { status = it; error = null })
                }
            }
            if (error != null) {
                Spacer(Modifier.height(10.dp))
                Text(error!!, color = Color(0xFFD32F2F), fontSize = 13.sp)
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    val dayValue = day.toIntOrNull()
                    val yearValue = year.toIntOrNull()
                    if (dayValue == null || yearValue == null) {
                        error = "Day and year must be numbers"
                    } else {
                        val entry = Reservation(
                            id = existing?.id ?: 0L,
                            course = course.trim(),
                            month = month.trim().uppercase(),
                            day = dayValue,
                            year = yearValue,
                            startTime = startTime.trim(),
                            endTime = endTime.trim(),
                            hall = hall.trim(),
                            yearOfStudy = yearOfStudy.trim(),
                            status = status.trim()
                        )
                        val problem = Validation.scheduleError(entry)
                        if (problem != null) {
                            error = problem
                        } else {
                            if (existing == null) db.addReservation(entry) else db.updateReservation(entry)
                            onDone()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Teal)
            ) {
                Text(
                    if (existing == null) "Add Schedule" else "Save Changes",
                    color = Color.White
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
