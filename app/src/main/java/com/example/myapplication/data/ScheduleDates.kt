package com.example.myapplication.data

import java.util.Calendar
import java.util.GregorianCalendar

/**
 * Small date helpers for the calendar and history screens. Uses java.util.Calendar
 * (not java.time) so it also runs in plain JVM unit tests on minSdk 24.
 */
object ScheduleDates {
    val MONTH_NAMES = listOf(
        "JANUARY", "FEBRUARY", "MARCH", "APRIL", "MAY", "JUNE",
        "JULY", "AUGUST", "SEPTEMBER", "OCTOBER", "NOVEMBER", "DECEMBER"
    )

    /** 0-based month index, or -1 when the month name is unknown. */
    fun monthIndex(month: String): Int = MONTH_NAMES.indexOf(month.trim().uppercase())

    fun monthLabel(month: Int): String = MONTH_NAMES[month]

    private fun midnight(year: Int, month: Int, day: Int): Calendar =
        GregorianCalendar(year, month, day).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

    /** True when the reservation's date is strictly before today. */
    fun isPast(reservation: Reservation, now: Calendar = Calendar.getInstance()): Boolean {
        val month = monthIndex(reservation.month)
        if (month < 0) return false
        val day = midnight(reservation.year, month, reservation.day)
        val today = midnight(
            now.get(Calendar.YEAR),
            now.get(Calendar.MONTH),
            now.get(Calendar.DAY_OF_MONTH)
        )
        return day.before(today)
    }

    /** True when the reservation falls on this 0-based month and day. */
    fun isOn(reservation: Reservation, year: Int, month: Int, day: Int): Boolean =
        reservation.year == year &&
            monthIndex(reservation.month) == month &&
            reservation.day == day
}
