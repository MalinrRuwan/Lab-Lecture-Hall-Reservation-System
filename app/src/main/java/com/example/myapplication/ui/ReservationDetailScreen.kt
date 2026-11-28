package com.example.myapplication.ui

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.R
import com.example.myapplication.data.AppDatabase
import com.example.myapplication.ui.theme.CardBackground
import com.example.myapplication.ui.theme.DarkBackground
import com.example.myapplication.ui.theme.SubtleText
import com.example.myapplication.ui.theme.Teal

/** Opened by "Check". Students only read; lecturers can also edit or delete. */
@Composable
fun ReservationDetailScreen(
    db: AppDatabase,
    reservationId: Long,
    canManage: Boolean,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDeleted: () -> Unit
) {
    val reservation = remember(reservationId) { db.reservation(reservationId) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            Modifier.fillMaxWidth().background(Teal).padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(painterResource(R.drawable.ic_back), "Back", tint = Color.Black)
            }
            Text("Reservation Details", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        }

        if (reservation == null) {
            Text(
                "Reservation not found.",
                color = SubtleText,
                fontSize = 14.sp,
                modifier = Modifier.padding(24.dp)
            )
            return@Column
        }

        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = CardBackground)
        ) {
            Column(Modifier.padding(20.dp)) {
                DetailRow("Course", reservation.course)
                DetailRow("Date", reservation.dateLabel)
                DetailRow("Time", reservation.timeRange)
                DetailRow("Hall / Lab", reservation.hall)
                DetailRow("Year of Study", reservation.yearOfStudy)
                DetailRow("Status", reservation.status)
            }
        }

        if (canManage) {
            Row(Modifier.padding(horizontal = 16.dp)) {
                Button(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Teal)
                ) { Text("Edit", color = Color.White) }
                Spacer(Modifier.width(12.dp))
                Button(
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB3261E))
                ) { Text("Delete", color = Color.White) }
            }
            Spacer(Modifier.height(8.dp))
        }
        Button(
            onClick = onBack,
            modifier = Modifier.padding(horizontal = 16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Teal)
        ) { Text("Back to Dashboard", color = Color.White) }

        if (showDeleteConfirm) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirm = false },
                title = { Text("Delete schedule?") },
                text = { Text("This reservation will be removed permanently.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            db.deleteReservation(reservationId)
                            showDeleteConfirm = false
                            onDeleted()
                        }
                    ) { Text("Delete", color = Color(0xFFD32F2F)) }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
                }
            )
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(label, color = SubtleText, fontSize = 13.sp, modifier = Modifier.width(110.dp))
        Text(value, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}
