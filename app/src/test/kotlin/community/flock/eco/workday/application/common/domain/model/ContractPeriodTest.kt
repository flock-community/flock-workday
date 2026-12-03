package community.flock.eco.workday.application.common.domain.model

import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ContractPeriodTest {
    private val year = ContractPeriod(LocalDate.of(2021, 1, 1), LocalDate.of(2021, 12, 31))

    @Test
    fun `counts the days of the period on which something runs`() {
        assertEquals(365, year.countDays())
        assertEquals(365, year.countDaysOf(LocalDate.of(2020, 1, 1), null))
        assertEquals(31, year.countDaysOf(LocalDate.of(2021, 12, 1), LocalDate.of(2022, 6, 30)))
        assertEquals(0, year.countDaysOf(LocalDate.of(2022, 1, 1), null))
        assertEquals(15, ContractPeriod.of(YearMonth.of(2021, 4)).countDaysOf(LocalDate.of(2021, 4, 16), null))
    }

    @Test
    fun `something that ends before it starts runs on no day`() {
        val from = LocalDate.of(2021, 6, 20)
        val to = LocalDate.of(2021, 6, 10)

        assertEquals(0, year.countDaysOf(from, to))
        assertEquals(0, ContractPeriod.of(YearMonth.of(2021, 6)).countDaysOf(from, to))
        assertFalse(runsOn(from, to, LocalDate.of(2021, 6, 15)))
    }

    @Test
    fun `runs on its first and last day and on every day when it has no end`() {
        val from = LocalDate.of(2021, 3, 1)
        val to = LocalDate.of(2021, 3, 31)

        assertTrue(runsOn(from, to, LocalDate.of(2021, 3, 1)))
        assertTrue(runsOn(from, to, LocalDate.of(2021, 3, 31)))
        assertFalse(runsOn(from, to, LocalDate.of(2021, 4, 1)))
        assertTrue(runsOn(from, null, LocalDate.of(2030, 1, 1)))
    }

    @Test
    fun `yearly hours and money are taken by the share of the days at ten decimals`() {
        val always = LocalDate.of(2020, 1, 1)
        val december = LocalDate.of(2021, 12, 1)

        assertEquals(BigDecimal("192.0000000000"), year.shareOf(192.toBigDecimal(), always, null))
        assertEquals(BigDecimal("16.3068493151"), year.shareOf(192.toBigDecimal(), december, null))
        assertEquals(BigDecimal("13.5890410959"), year.shareOf(160.toBigDecimal(), december, null))
        assertEquals(BigDecimal("3.3972602740"), year.shareOf(40.toBigDecimal(), december, null))
        assertEquals(BigDecimal("84.9315068493"), year.shareOf(BigDecimal("1000.00"), december, null))
        assertEquals(BigDecimal("0E-10"), year.shareOf(192.toBigDecimal(), LocalDate.of(2022, 1, 1), null))
    }
}
