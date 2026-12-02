package community.flock.eco.workday.application.common.domain.model

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.math.BigDecimal
import java.time.LocalDate
import kotlin.test.assertEquals

class WorkingDaysTest {
    private val monday: LocalDate = LocalDate.of(2021, 12, 6)
    private val sunday: LocalDate = monday.plusDays(6)

    @Test
    fun `a date range has both ends and is empty when it ends before it starts`() {
        assertEquals(listOf(monday, monday.plusDays(1)), dateRange(monday, monday.plusDays(1)))
        assertEquals(emptyList(), dateRange(monday, monday.minusDays(1)))
    }

    @Test
    fun `working days are monday up to and including friday`() {
        assertEquals(5, countWorkDaysInPeriod(monday, sunday))
        assertEquals(0, countWorkDaysInPeriod(sunday.minusDays(1), sunday))
        assertEquals(listOf(true, true, true, true, true, false, false), dateRange(monday, sunday).map { it.isWorkingDay() })
    }

    @Test
    fun `hours without days are spread over the working days at ten decimals`() {
        val hours = workingDayHoursPerDay(monday, sunday, 13.3, null)

        assertEquals(dateRange(monday, sunday), hours.keys.toList())
        // Equal to the last digit and the scale: the totals of the reports are sums of these
        assertEquals(List(5) { BigDecimal("2.6600000000") } + List(2) { BigDecimal("0.0") }, hours.values.toList())
    }

    @Test
    fun `the spread is rounded half up at the tenth decimal`() {
        val hours = workingDayHoursPerDay(monday, monday.plusDays(1), 0.3, null)

        assertEquals(listOf(BigDecimal("0.1500000000"), BigDecimal("0.1500000000")), hours.values.toList())
        assertEquals(BigDecimal("1.0499999999"), workingDayHoursPerDay(monday, monday, 1.0499999999, null).getValue(monday))
        assertEquals(BigDecimal("0.0333333333"), workingDayHoursPerDay(monday, monday.plusDays(2), 0.1, null).getValue(monday))
    }

    @Test
    fun `hours with days are the hours of each day as written`() {
        val hours = workingDayHoursPerDay(monday, monday.plusDays(2), 13.5, listOf(8.0, 5.5, 0.0))

        assertEquals(listOf(BigDecimal("8.0"), BigDecimal("5.5"), BigDecimal("0.0")), hours.values.toList())
    }

    @Test
    fun `days that do not cover the period are left out and the hours are spread`() {
        val hours = workingDayHoursPerDay(monday, monday.plusDays(1), 16.0, listOf(8.0))

        assertEquals(listOf(BigDecimal("8.0000000000"), BigDecimal("8.0000000000")), hours.values.toList())
    }

    @Test
    fun `hours in a period have every date of that period and none outside of the days`() {
        val hours = workingDayHoursPerDayInPeriod(monday, monday, 8.0, listOf(8.0), monday.minusDays(1), monday.plusDays(1))

        assertEquals(dateRange(monday.minusDays(1), monday.plusDays(1)), hours.keys.toList())
        assertEquals(listOf(BigDecimal("0.0"), BigDecimal("8.0"), BigDecimal("0.0")), hours.values.toList())
    }

    @Test
    fun `hours without days and without a working day cannot be spread`() {
        assertThrows<ArithmeticException> { workingDayHoursPerDay(sunday.minusDays(1), sunday, 8.0, null) }
    }
}
