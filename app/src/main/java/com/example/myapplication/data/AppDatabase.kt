package com.example.myapplication.data

import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/** A registered student or lecturer. */
data class User(val userId: String, val fullName: String, val role: String)

/** One lecture/lab reservation shown on the dashboard. */
data class Reservation(
    val id: Long,
    val course: String,
    val month: String,
    val day: Int,
    val year: Int,
    val startTime: String,
    val endTime: String,
    val hall: String,
    val yearOfStudy: String,
    val status: String
) {
    val timeRange: String get() = "$startTime - $endTime"
    val dateLabel: String get() = "$month $day $year"
}

/**
 * Small SQLite helper holding the users and the schedule data.
 * Plain SQLiteOpenHelper is used on purpose: no extra dependencies are needed.
 */
class AppDatabase(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DB_NAME, null, DB_VERSION) {

    companion object {
        private const val DB_NAME = "reservations.db"
        private const val DB_VERSION = 2
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE users (
                user_id TEXT PRIMARY KEY,
                password TEXT NOT NULL,
                full_name TEXT NOT NULL,
                role TEXT NOT NULL)"""
        )
        db.execSQL(
            """CREATE TABLE reservations (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                course TEXT NOT NULL,
                month TEXT NOT NULL,
                day INTEGER NOT NULL,
                year INTEGER NOT NULL,
                start_time TEXT NOT NULL,
                end_time TEXT NOT NULL,
                hall TEXT NOT NULL,
                year_of_study TEXT NOT NULL,
                status TEXT NOT NULL)"""
        )
        seed(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS reservations")
        db.execSQL("DROP TABLE IF EXISTS users")
        onCreate(db)
    }

    private fun seed(db: SQLiteDatabase) {
        insertUser(db, "STU001", "1234", "Kasun Perera", "Student")
        insertUser(db, "LEC001", "1234", "Dr. Nimal Silva", "Lecturer")

        insertReservation(db, "Operating System", "JUNE", 10, 2024, "8:00 AM", "10:00 AM", "SF 01", "1st Year", "Confirmed")
        insertReservation(db, "Operating System", "JUNE", 10, 2024, "10:00 AM", "12:00 PM", "SF 01", "1st Year", "Confirmed")
        insertReservation(db, "Operating System", "JUNE", 10, 2024, "1:00 PM", "3:00 PM", "SF 01", "1st Year", "Pending")
        insertReservation(db, "Operating System", "JUNE", 11, 2024, "8:00 AM", "10:00 AM", "LH 02", "1st Year", "Confirmed")
        insertReservation(db, "Information Communication Technology", "JUNE", 12, 2024, "9:00 AM", "11:00 AM", "LAB 02", "2nd Year", "Confirmed")
        insertReservation(db, "Database Systems", "JUNE", 13, 2024, "1:00 PM", "3:00 PM", "LH 03", "2nd Year", "Confirmed")
        insertReservation(db, "Computer Networks", "JUNE", 14, 2024, "8:00 AM", "10:00 AM", "LAB 01", "3rd Year", "Pending")

        // Upcoming sessions so the calendar has days to highlight.
        insertReservation(db, "Operating System", "NOVEMBER", 28, 2026, "8:00 AM", "10:00 AM", "SF 01", "1st Year", "Confirmed")
        insertReservation(db, "Information Communication Technology", "NOVEMBER", 30, 2026, "9:00 AM", "11:00 AM", "LAB 02", "2nd Year", "Confirmed")
        insertReservation(db, "Database Systems", "DECEMBER", 4, 2026, "1:00 PM", "3:00 PM", "LH 03", "2nd Year", "Confirmed")
    }

    private fun insertUser(db: SQLiteDatabase, id: String, password: String, name: String, role: String) {
        db.execSQL(
            "INSERT INTO users (user_id, password, full_name, role) VALUES (?, ?, ?, ?)",
            arrayOf<Any?>(id, password, name, role)
        )
    }

    private fun insertReservation(
        db: SQLiteDatabase,
        course: String,
        month: String,
        day: Int,
        year: Int,
        start: String,
        end: String,
        hall: String,
        yearOfStudy: String,
        status: String
    ) {
        db.execSQL(
            """INSERT INTO reservations
               (course, month, day, year, start_time, end_time, hall, year_of_study, status)
               VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""",
            arrayOf<Any?>(course, month, day, year, start, end, hall, yearOfStudy, status)
        )
    }

    /** Returns true when the pair of credentials exists in the users table. */
    fun isValidLogin(userId: String, password: String): Boolean {
        val cursor = readableDatabase.rawQuery(
            "SELECT 1 FROM users WHERE user_id = ? AND password = ?",
            arrayOf(userId.trim(), password)
        )
        return cursor.use { it.moveToFirst() }
    }

    fun getUser(userId: String): User? {
        val cursor = readableDatabase.rawQuery(
            "SELECT user_id, full_name, role FROM users WHERE user_id = ?",
            arrayOf(userId)
        )
        return cursor.use {
            if (!it.moveToFirst()) null
            else User(it.getString(0), it.getString(1), it.getString(2))
        }
    }

    /** Returns false when the User ID is already taken. */
    fun registerUser(userId: String, password: String, fullName: String, role: String): Boolean {
        return try {
            writableDatabase.execSQL(
                "INSERT INTO users (user_id, password, full_name, role) VALUES (?, ?, ?, ?)",
                arrayOf<Any?>(userId.trim(), password, fullName.trim(), role)
            )
            true
        } catch (e: SQLiteConstraintException) {
            false
        }
    }

    /** Distinct course names used to fill the dashboard filter. */
    fun courses(): List<String> {
        val cursor = readableDatabase.rawQuery(
            "SELECT DISTINCT course FROM reservations ORDER BY course",
            null
        )
        return cursor.use { c ->
            buildList { while (c.moveToNext()) add(c.getString(0)) }
        }
    }

    /** [course] null means "all courses". */
    fun reservations(course: String? = null): List<Reservation> {
        val sql = if (course == null) {
            "SELECT * FROM reservations ORDER BY id"
        } else {
            "SELECT * FROM reservations WHERE course = ? ORDER BY id"
        }
        val args = if (course == null) null else arrayOf(course)
        val cursor = readableDatabase.rawQuery(sql, args)
        return cursor.use { c ->
            buildList { while (c.moveToNext()) add(c.toReservation()) }
        }
    }

    /** Lecturer-only: create a new schedule entry. The [Reservation.id] is ignored. */
    fun addReservation(reservation: Reservation) {
        writableDatabase.execSQL(
            """INSERT INTO reservations
               (course, month, day, year, start_time, end_time, hall, year_of_study, status)
               VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""",
            arrayOf<Any?>(
                reservation.course, reservation.month, reservation.day, reservation.year,
                reservation.startTime, reservation.endTime, reservation.hall,
                reservation.yearOfStudy, reservation.status
            )
        )
    }

    /** Lecturer-only: update an existing schedule entry. */
    fun updateReservation(reservation: Reservation) {
        writableDatabase.execSQL(
            """UPDATE reservations SET course = ?, month = ?, day = ?, year = ?,
               start_time = ?, end_time = ?, hall = ?, year_of_study = ?, status = ?
               WHERE id = ?""",
            arrayOf<Any?>(
                reservation.course, reservation.month, reservation.day, reservation.year,
                reservation.startTime, reservation.endTime, reservation.hall,
                reservation.yearOfStudy, reservation.status, reservation.id
            )
        )
    }

    /** Lecturer-only: remove a schedule entry. */
    fun deleteReservation(id: Long) {
        writableDatabase.execSQL(
            "DELETE FROM reservations WHERE id = ?",
            arrayOf(id.toString())
        )
    }

    fun reservation(id: Long): Reservation? {
        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM reservations WHERE id = ?",
            arrayOf(id.toString())
        )
        return cursor.use { if (it.moveToFirst()) it.toReservation() else null }
    }

    private fun Cursor.toReservation() = Reservation(
        id = getLong(getColumnIndexOrThrow("id")),
        course = getString(getColumnIndexOrThrow("course")),
        month = getString(getColumnIndexOrThrow("month")),
        day = getInt(getColumnIndexOrThrow("day")),
        year = getInt(getColumnIndexOrThrow("year")),
        startTime = getString(getColumnIndexOrThrow("start_time")),
        endTime = getString(getColumnIndexOrThrow("end_time")),
        hall = getString(getColumnIndexOrThrow("hall")),
        yearOfStudy = getString(getColumnIndexOrThrow("year_of_study")),
        status = getString(getColumnIndexOrThrow("status"))
    )
}
