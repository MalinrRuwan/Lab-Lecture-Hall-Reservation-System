package com.example.myapplication

import com.example.myapplication.data.Reservation
import com.example.myapplication.data.ScheduleDates
import com.example.myapplication.data.Validation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.GregorianCalendar

class ValidationTest {
    @Test fun blankUserIdIsRejected() = assertNotNull(Validation.userIdError(""))

    @Test fun shortUserIdIsRejected() = assertNotNull(Validation.userIdError("ab"))

    @Test fun validUserIdPasses() = assertNull(Validation.userIdError("STU001"))

    @Test fun emptyPasswordIsRejected() = assertNotNull(Validation.passwordError(""))

    @Test fun shortPasswordIsRejected() = assertNotNull(Validation.passwordError("123"))

    @Test fun validPasswordPasses() = assertNull(Validation.passwordError("1234"))

    @Test fun blankNameIsRejected() = assertNotNull(Validation.nameError("   "))

    @Test fun mismatchedConfirmIsRejected() = assertNotNull(Validation.confirmError("1234", "9999"))

    @Test fun matchingConfirmPasses() = assertNull(Validation.confirmError("1234", "1234"))

    @Test fun scheduleWithBlankCourseIsRejected() =
        assertNotNull(Validation.scheduleError(validSchedule().copy(course = "  ")))

    @Test fun scheduleWithInvalidDayIsRejected() =
        assertNotNull(Validation.scheduleError(validSchedule().copy(day = 40)))

    @Test fun scheduleWithInvalidYearIsRejected() =
        assertNotNull(Validation.scheduleError(validSchedule().copy(year = 1999)))

    @Test fun validSchedulePasses() = assertNull(Validation.scheduleError(validSchedule()))

    @Test fun monthIndexIsZeroBased() = assertEquals(5, ScheduleDates.monthIndex("JUNE"))

    @Test fun monthIndexIgnoresCase() = assertEquals(10, ScheduleDates.monthIndex(" november "))

    @Test fun isOnMatchesDate() =
        assertTrue(ScheduleDates.isOn(validSchedule(), 2024, 5, 10))

    @Test fun isOnRejectsWrongDay() =
        assertFalse(ScheduleDates.isOn(validSchedule(), 2024, 5, 11))

    @Test fun oldBookingIsPast() = assertTrue(
        ScheduleDates.isPast(validSchedule(), fixedNow())
    )

    @Test fun todaysBookingIsNotPast() = assertFalse(
        ScheduleDates.isPast(
            validSchedule().copy(month = "NOVEMBER", year = 2026, day = 28),
            fixedNow()
        )
    )

    @Test fun futureBookingIsNotPast() = assertFalse(
        ScheduleDates.isPast(
            validSchedule().copy(month = "DECEMBER", year = 2026, day = 4),
            fixedNow()
        )
    )

    private fun fixedNow() = GregorianCalendar(2026, Calendar.NOVEMBER, 28)

    private fun validSchedule() = Reservation(
        id = 0L,
        course = "Operating System",
        month = "JUNE",
        day = 10,
        year = 2024,
        startTime = "8:00 AM",
        endTime = "10:00 AM",
        hall = "SF 01",
        yearOfStudy = "1st Year",
        status = "Confirmed"
    )
}
