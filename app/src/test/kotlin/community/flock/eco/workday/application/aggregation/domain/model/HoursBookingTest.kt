package community.flock.eco.workday.application.aggregation.domain.model

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.sickday.domain.model.SickDay
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.math.BigDecimal
import java.time.LocalDate
import kotlin.test.assertEquals

class HoursBookingTest {
    private val friday: LocalDate = LocalDate.of(2021, 12, 3)
    private val monday: LocalDate = friday.plusDays(3)

    // Friday up to and including Monday, without the hours of each day
    private val booking = HoursBooking(friday, monday, 16.0, null)

    @Test
    fun `hours in a period are spread over the working days`() {
        assertEquals(
            listOf(BigDecimal("8.0000000000"), BigDecimal("0.0"), BigDecimal("0.0"), BigDecimal("8.0000000000")),
            booking.hoursPerDayInPeriod(friday, monday).values.toList(),
        )
    }

    @Test
    fun `hours per day are spread evenly over all days, the weekend included`() {
        val hours = booking.hoursPerDay()

        assertEquals(4, hours.size)
        hours.values.forEach {
            assertEquals(0, BigDecimal(4).compareTo(it))
            assertEquals(100, it.scale())
        }
        // So the same weekend counts 8 hours in one total and none in the other
        assertEquals(0, BigDecimal(8).compareTo(booking.totalHoursInPeriod(friday.plusDays(1), friday.plusDays(2))))
        assertEquals(BigDecimal("0.0"), listOf(booking).totalHoursInPeriod(friday.plusDays(1), friday.plusDays(2)))
    }

    @Test
    fun `totals keep the scale of the widest term`() {
        val withDays = HoursBooking(friday, friday, 7.5, listOf(7.5))

        assertEquals(BigDecimal("7.5"), listOf(withDays).totalHoursInPeriod(friday, friday))
        assertEquals(BigDecimal("15.5000000000"), listOf(withDays, booking).totalHoursInPeriod(friday, friday))
        assertEquals(BigDecimal.ZERO, emptyList<HoursBooking>().totalHoursInPeriod(friday, friday))
        assertEquals(BigDecimal.ZERO, emptyList<BigDecimal>().sum())
    }

    @Test
    fun `revenue is the hours of each date times the rate as written`() {
        assertEquals(BigDecimal("600.00"), mapOf(friday to BigDecimal("7.5")).calculateRevenue(80.0))
        assertEquals(BigDecimal("1280.00000000000"), booking.hoursPerDayInPeriod(friday, monday).calculateRevenue(80.0))
        assertEquals(BigDecimal("810.640000000000"), booking.hoursPerDayInPeriod(friday, friday).calculateRevenue(101.33))
    }

    @Test
    fun `a sick day without a period cannot be reported on`() {
        val sickDay =
            SickDay(
                internalId = 1,
                code = "code",
                from = friday,
                to = null,
                hours = 8.0,
                days = null,
                description = null,
                status = ApprovalStatus.REQUESTED,
                person = null,
            )

        assertThrows<IllegalStateException> { sickDay.booking() }
        assertEquals(HoursBooking(friday, friday, 8.0, null), sickDay.copy(to = friday).booking())
    }
}
