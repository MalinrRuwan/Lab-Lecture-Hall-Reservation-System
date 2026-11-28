package com.example.myapplication.data

/** Pure input checks, kept separate from Android so they are easy to unit test. */
object Validation {
    fun userIdError(value: String): String? = when {
        value.isBlank() -> "User ID is required"
        value.trim().length < 3 -> "User ID must be at least 3 characters"
        else -> null
    }

    fun passwordError(value: String): String? = when {
        value.isEmpty() -> "Password is required"
        value.length < 4 -> "Password must be at least 4 characters"
        else -> null
    }

    fun nameError(value: String): String? =
        if (value.isBlank()) "Full name is required" else null

    fun confirmError(password: String, confirm: String): String? =
        if (password != confirm) "Passwords do not match" else null

    /** Checks every field of a new or edited schedule before it is saved. */
    fun scheduleError(reservation: Reservation): String? = when {
        reservation.course.isBlank() -> "Course is required"
        reservation.month.isBlank() -> "Month is required"
        reservation.day !in 1..31 -> "Day must be between 1 and 31"
        reservation.year < 2000 -> "Enter a valid year"
        reservation.startTime.isBlank() -> "Start time is required"
        reservation.endTime.isBlank() -> "End time is required"
        reservation.hall.isBlank() -> "Hall / Lab is required"
        reservation.yearOfStudy.isBlank() -> "Year of study is required"
        reservation.status.isBlank() -> "Status is required"
        else -> null
    }
}
