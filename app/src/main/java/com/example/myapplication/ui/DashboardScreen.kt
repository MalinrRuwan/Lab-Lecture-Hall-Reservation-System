package com.example.myapplication.ui

import android.widget.Toast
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.R
import com.example.myapplication.data.AppDatabase
import com.example.myapplication.data.Reservation
import com.example.myapplication.data.User
import com.example.myapplication.ui.theme.CardBackground
import com.example.myapplication.ui.theme.DarkBackground
import com.example.myapplication.ui.theme.DropdownBackground
import com.example.myapplication.ui.theme.SubtleText
import com.example.myapplication.ui.theme.Teal

enum class DashTab { Home, History, Calendar, Settings }

@Composable
fun DashboardScreen(
    db: AppDatabase,
    user: User?,
    onOpenDetail: (Long) -> Unit,
    onAddSchedule: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val courses = remember { db.courses() }
    val allReservations = remember { db.reservations() }
    val canManage = user?.role == "Lecturer"
    var selectedCourse by remember { mutableStateOf<String?>(null) }
    var expanded by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(DashTab.Home) }
    val visible = remember(selectedCourse) { db.reservations(selectedCourse) }

    Column(Modifier.fillMaxSize().background(Teal)) {
        // Teal header
        Column(
            Modifier
                .fillMaxWidth()
                .background(Teal)
                .statusBarsPadding()
                .padding(horizontal = 24.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Dashboard", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                Spacer(Modifier.weight(1f))
                IconButton(
                    onClick = {
                        Toast.makeText(context, "No new notifications", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Icon(painterResource(R.drawable.ic_bell), "Notifications", tint = Color.Black)
                }
            }
            Text(
                "TODAY'S SCHEDULE",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(Modifier.height(10.dp))
            Box {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(DropdownBackground)
                        .clickable { expanded = true }
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedCourse ?: "All Courses",
                        color = Color.White,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(painterResource(R.drawable.ic_chevron_down), null, tint = Color.White)
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    DropdownMenuItem(
                        text = { Text("All Courses") },
                        onClick = { selectedCourse = null; expanded = false }
                    )
                    courses.forEach { course ->
                        DropdownMenuItem(
                            text = { Text(course, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            onClick = { selectedCourse = course; expanded = false }
                        )
                    }
                }
            }
            // Only lecturers may create schedules; students stay read-only.
            if (canManage) {
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onAddSchedule,
                    modifier = Modifier.fillMaxWidth().height(40.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Teal
                    )
                ) { Text("+ New Schedule", fontWeight = FontWeight.Bold, fontSize = 14.sp) }
            }
            Spacer(Modifier.height(20.dp))
        }

        // Dark body with rounded top corners
        Box(
            Modifier
                .weight(1f)
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .background(DarkBackground)
        ) {
            when (selectedTab) {
                DashTab.Home -> ReservationList(visible, canManage, onOpenDetail)
                DashTab.History -> HistorySection(allReservations, onOpenDetail)
                DashTab.Calendar -> CalendarSection(allReservations, onOpenDetail)
                DashTab.Settings -> SettingsContent(user, onLogout)
            }
        }

        BottomBar(selectedTab) { selectedTab = it }
    }
}

@Composable
private fun ReservationList(
    list: List<Reservation>,
    canManage: Boolean,
    onOpenDetail: (Long) -> Unit
) {
    if (list.isEmpty()) {
        CenteredMessage(
            R.drawable.ic_clock,
            "No reservations",
            if (canManage) "Nothing here yet. Tap + New Schedule to add one."
            else "Nothing scheduled for this course."
        )
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(list, key = { it.id }) { reservation ->
            ReservationCard(reservation) { onOpenDetail(reservation.id) }
        }
    }
}

@Composable
fun ReservationCard(reservation: Reservation, onCheck: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(CardBackground)
            .padding(14.dp)
    ) {
        Column(Modifier.width(78.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(reservation.month, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(reservation.day.toString(), fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text(reservation.year.toString(), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Box(Modifier.width(1.dp).height(66.dp).background(Teal))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                reservation.course,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            InfoRow(R.drawable.ic_clock, reservation.timeRange)
            InfoRow(R.drawable.ic_building, reservation.hall)
            InfoRow(R.drawable.ic_person, reservation.yearOfStudy)
            Spacer(Modifier.height(6.dp))
            Button(
                onClick = onCheck,
                modifier = Modifier.align(Alignment.CenterHorizontally),
                shape = RoundedCornerShape(4.dp),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 2.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Teal)
            ) { Text("Check", color = Color.White, fontSize = 12.sp) }
        }
    }
}

@Composable
fun InfoRow(icon: Int, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            painterResource(icon),
            null,
            tint = SubtleText,
            modifier = Modifier.size(14.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(text, color = SubtleText, fontSize = 12.sp)
    }
}

@Composable
fun CenteredMessage(icon: Int, title: String, subtitle: String) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(painterResource(icon), null, tint = SubtleText, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(12.dp))
        Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(subtitle, color = SubtleText, fontSize = 13.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun SettingsContent(user: User?, onLogout: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(painterResource(R.drawable.ic_settings), null, tint = Color.White, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(12.dp))
        Text(user?.fullName ?: "Guest", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text("${user?.role ?: "-"} - ${user?.userId ?: ""}", color = SubtleText, fontSize = 13.sp)
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onLogout,
            colors = ButtonDefaults.buttonColors(containerColor = Teal)
        ) { Text("Log out", color = Color.White) }
    }
}

@Composable
private fun BottomBar(selected: DashTab, onSelect: (DashTab) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(DarkBackground)
            .navigationBarsPadding()
            .height(64.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BottomBarItem(R.drawable.ic_home, "Home", DashTab.Home, selected, onSelect)
        BottomBarItem(R.drawable.ic_clock, "History", DashTab.History, selected, onSelect)
        BottomBarItem(R.drawable.ic_calendar, "Calendar", DashTab.Calendar, selected, onSelect)
        BottomBarItem(R.drawable.ic_settings, "Settings", DashTab.Settings, selected, onSelect)
    }
}

@Composable
private fun BottomBarItem(
    icon: Int,
    label: String,
    tab: DashTab,
    selected: DashTab,
    onSelect: (DashTab) -> Unit
) {
    Box(
        Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected == tab) Teal else Color.Transparent)
            .clickable { onSelect(tab) },
        contentAlignment = Alignment.Center
    ) {
        Icon(painterResource(icon), label, tint = Color.White, modifier = Modifier.size(24.dp))
    }
}
