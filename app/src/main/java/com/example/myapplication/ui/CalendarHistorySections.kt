package com.example.myapplication.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.R
import com.example.myapplication.data.Reservation
import com.example.myapplication.data.ScheduleDates
import com.example.myapplication.ui.theme.CardBackground
import com.example.myapplication.ui.theme.SubtleText
import com.example.myapplication.ui.theme.Teal
import java.util.Calendar
import java.util.GregorianCalendar

/** Month-grid calendar; days with bookings get a teal dot and can be opened. */
@Composable
fun CalendarSection(reservations: List<Reservation>, onOpenDetail: (Long) -> Unit) {
    val today = remember { Calendar.getInstance() }
    var year by remember { mutableStateOf(today.get(Calendar.YEAR)) }
    var month by remember { mutableStateOf(today.get(Calendar.MONTH)) } // 0-based
    var selectedDay by remember { mutableStateOf<Int?>(null) }

    fun moveMonth(delta: Int) {
        val c = GregorianCalendar(year, month, 1)
        c.add(Calendar.MONTH, delta)
        year = c.get(Calendar.YEAR)
        month = c.get(Calendar.MONTH)
        selectedDay = null
    }

    val firstOfMonth = GregorianCalendar(year, month, 1)
    val leadingBlanks = (firstOfMonth.get(Calendar.DAY_OF_WEEK) + 5) % 7 // Monday first
    val daysInMonth = firstOfMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
    val rows = (leadingBlanks + daysInMonth + 6) / 7

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { moveMonth(-1) }) {
                Icon(painterResource(R.drawable.ic_back), "Previous month", tint = Color.White)
            }
            Text(
                "${ScheduleDates.monthLabel(month)} $year",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { moveMonth(1) }) {
                Icon(
                    painterResource(R.drawable.ic_back),
                    "Next month",
                    tint = Color.White,
                    modifier = Modifier.rotate(180f)
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth()) {
            listOf("M", "T", "W", "T", "F", "S", "S").forEach { label ->
                Text(
                    label,
                    color = SubtleText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        repeat(rows) { row ->
            Row(Modifier.fillMaxWidth()) {
                repeat(7) { column ->
                    val day = row * 7 + column - leadingBlanks + 1
                    val valid = day in 1..daysInMonth
                    val hasBooking = valid && reservations.any {
                        ScheduleDates.isOn(it, year, month, day)
                    }
                    val isToday = valid &&
                        year == today.get(Calendar.YEAR) &&
                        month == today.get(Calendar.MONTH) &&
                        day == today.get(Calendar.DAY_OF_MONTH)
                    val isSelected = valid && selectedDay == day
                    Box(
                        Modifier
                            .weight(1f)
                            .height(40.dp)
                            .padding(2.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                when {
                                    isSelected -> Teal
                                    hasBooking -> CardBackground
                                    else -> Color.Transparent
                                }
                            )
                            .clickable(enabled = valid) { selectedDay = day },
                        contentAlignment = Alignment.Center
                    ) {
                        if (valid) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    day.toString(),
                                    color = if (isToday) Teal else Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
                                )
                                if (hasBooking) {
                                    Spacer(Modifier.height(2.dp))
                                    Box(Modifier.size(4.dp).clip(CircleShape).background(Teal))
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        val day = selectedDay
        if (day == null) {
            Text("Tap a day to see its bookings", color = SubtleText, fontSize = 13.sp)
        } else {
            val dayBookings = reservations.filter { ScheduleDates.isOn(it, year, month, day) }
            Text(
                "${ScheduleDates.monthLabel(month)} $day, $year - ${dayBookings.size} booking(s)",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))
            if (dayBookings.isEmpty()) {
                Text("No bookings on this day.", color = SubtleText, fontSize = 13.sp)
            } else {
                dayBookings.forEach { reservation ->
                    ReservationCard(reservation) { onOpenDetail(reservation.id) }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

/** Past bookings only, newest first. */
@Composable
fun HistorySection(reservations: List<Reservation>, onOpenDetail: (Long) -> Unit) {
    val past = remember(reservations) {
        reservations.filter { ScheduleDates.isPast(it) }
            .sortedWith(
                compareByDescending<Reservation> { it.year }
                    .thenByDescending { ScheduleDates.monthIndex(it.month) }
                    .thenByDescending { it.day }
            )
    }
    if (past.isEmpty()) {
        CenteredMessage(
            R.drawable.ic_clock,
            "No past bookings",
            "Completed bookings will appear here."
        )
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Past bookings (${past.size})", color = SubtleText, fontSize = 13.sp)
        }
        items(past, key = { it.id }) { reservation ->
            ReservationCard(reservation) { onOpenDetail(reservation.id) }
        }
    }
}
