package community.flock.eco.workday.application.contract.domain.model

import community.flock.eco.workday.application.person.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.person.adapters.outbound.database.model.aPerson
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ContractPeriodTest {
    private val year = ContractPeriod(LocalDate.of(2021, 1, 1), LocalDate.of(2021, 12, 31))

    private fun contract(
        from: LocalDate,
        to: LocalDate?,
    ) = InternalContract(
        internalId = 1,
        code = "code",
        from = from,
        to = to,
        person = aPerson().toDomain(),
        monthlySalary = 4000.0,
        hoursPerWeek = 40,
        holidayHours = 192,
        hackTimeBudget = 160,
        billable = true,
        trainingTimeBudget = 40,
        trainingMoneyBudget = BigDecimal("1000.00"),
    )

    @Test
    fun `counts the days of the period on which the contract runs`() {
        assertEquals(365, year.countDays())
        assertEquals(365, year.countDaysOf(contract(LocalDate.of(2020, 1, 1), null)))
        assertEquals(31, year.countDaysOf(contract(LocalDate.of(2021, 12, 1), LocalDate.of(2022, 6, 30))))
        assertEquals(0, year.countDaysOf(contract(LocalDate.of(2022, 1, 1), null)))
        assertEquals(15, ContractPeriod.of(YearMonth.of(2021, 4)).countDaysOf(contract(LocalDate.of(2021, 4, 16), null)))
    }

    @Test
    fun `a contract that ends before it starts runs on no day`() {
        val inverted = contract(LocalDate.of(2021, 6, 20), LocalDate.of(2021, 6, 10))

        assertEquals(0, year.countDaysOf(inverted))
        assertEquals(0, ContractPeriod.of(YearMonth.of(2021, 6)).countDaysOf(inverted))
        assertFalse(inverted.runsOn(LocalDate.of(2021, 6, 15)))
    }

    @Test
    fun `runs on its first and last day and on every day when it has no end`() {
        val closed = contract(LocalDate.of(2021, 3, 1), LocalDate.of(2021, 3, 31))

        assertTrue(closed.runsOn(LocalDate.of(2021, 3, 1)))
        assertTrue(closed.runsOn(LocalDate.of(2021, 3, 31)))
        assertFalse(closed.runsOn(LocalDate.of(2021, 4, 1)))
        assertTrue(contract(LocalDate.of(2021, 3, 1), null).runsOn(LocalDate.of(2030, 1, 1)))
    }

    @Test
    fun `yearly hours and money are taken by the share of the days at ten decimals`() {
        val whole = contract(LocalDate.of(2020, 1, 1), null)
        val december = contract(LocalDate.of(2021, 12, 1), null)

        assertEquals(BigDecimal("192.0000000000"), whole.leaveHoursIn(year))
        assertEquals(BigDecimal("16.3068493151"), december.leaveHoursIn(year))
        assertEquals(BigDecimal("13.5890410959"), december.hackHoursIn(year))
        assertEquals(BigDecimal("3.3972602740"), december.trainingHoursIn(year))
        assertEquals(BigDecimal("84.9315068493"), december.trainingMoneyIn(year))
        assertEquals(BigDecimal("0E-10"), contract(LocalDate.of(2022, 1, 1), null).leaveHoursIn(year))
    }
}
