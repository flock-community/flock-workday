package community.flock.eco.workday.application.aggregation.domain.model

import community.flock.eco.workday.application.contract.domain.model.ExternalContract
import community.flock.eco.workday.application.contract.domain.model.InternalContract
import community.flock.eco.workday.application.contract.domain.model.ManagementContract
import community.flock.eco.workday.application.contract.domain.model.ServiceContract
import community.flock.eco.workday.application.person.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.person.adapters.outbound.database.model.aPerson
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth
import kotlin.test.assertEquals

class ContractCostsTest {
    private val person = aPerson().toDomain()
    private val january = YearMonth.of(2020, 1)

    private fun internal(
        from: LocalDate,
        to: LocalDate?,
        monthlySalary: Double = 4000.0,
        hoursPerWeek: Int = 40,
    ) = InternalContract(1, "internal", from, to, person, monthlySalary, hoursPerWeek, 192, 160, true, 0, BigDecimal.ZERO)

    private fun external(
        from: LocalDate,
        to: LocalDate?,
    ) = ExternalContract(2, "external", from, to, person, hourlyRate = 75.0, hoursPerWeek = 40, billable = true)

    private fun management(
        from: LocalDate,
        to: LocalDate?,
    ) = ManagementContract(3, "management", from, to, person, monthlyFee = 9200.0)

    private fun service(
        from: LocalDate,
        to: LocalDate?,
    ) = ServiceContract(4, "service", from, to, monthlyCosts = 310.0, description = "Hosting")

    @Test
    fun `the kinds of contract keep the names the reports have always shown`() {
        val from = LocalDate.of(2020, 1, 1)

        assertEquals(
            listOf("ContractInternal", "ContractExternal", "ContractManagement", "ContractService"),
            listOf(internal(from, null), external(from, null), management(from, null), service(from, null)).map { it.reportTypeName },
        )
    }

    @Test
    fun `the cost in a month is the monthly amount by the share of the days of the contract`() {
        assertEquals(BigDecimal("4000.0000000000"), internal(LocalDate.of(2019, 1, 1), null).totalCostInPeriod(january))
        assertEquals(BigDecimal("2064.5161290323"), internal(LocalDate.of(2020, 1, 16), null).totalCostInPeriod(january))
        assertEquals(BigDecimal("4748.3870967742"), management(LocalDate.of(2020, 1, 16), null).totalCostInPeriod(january))
        assertEquals(BigDecimal("10.0000000000"), service(LocalDate.of(2019, 1, 1), LocalDate.of(2020, 1, 1)).totalCostInPeriod(january))
    }

    @Test
    fun `a month without a day of the contract costs nothing at ten decimals`() {
        assertEquals(BigDecimal("0E-10"), internal(LocalDate.of(2020, 2, 1), null).totalCostInPeriod(january))
        // A contract that ends before it starts
        assertEquals(BigDecimal("0E-10"), internal(LocalDate.of(2020, 1, 20), LocalDate.of(2020, 1, 10)).totalCostInPeriod(january))
    }

    @Test
    fun `the cost in a period counts the days over all its months together`() {
        val contract = internal(LocalDate.of(2020, 1, 16), null)

        // 16 days of January and 29 of February: 45 days times 2 months times 4000 over 60 days, where the
        // months taken one by one come to 6064.52. Kept as it was.
        assertEquals(BigDecimal("6000.0000000000"), contract.totalCostsInPeriod(LocalDate.of(2020, 1, 1), LocalDate.of(2020, 2, 29)))
        assertEquals(BigDecimal("2064.5161290323"), contract.totalCostsInPeriod(LocalDate.of(2020, 1, 1), LocalDate.of(2020, 1, 31)))
        assertEquals(BigDecimal("0"), contract.totalCostsInPeriod(LocalDate.of(2019, 1, 1), LocalDate.of(2019, 12, 31)))
        assertEquals(
            BigDecimal("9200.0000000000"),
            management(LocalDate.of(2019, 1, 1), LocalDate.of(2020, 12, 31)).totalCostsInPeriod(january.atDay(1), january.atEndOfMonth()),
        )
    }

    @Test
    fun `the hours in a period are a fifth of the week on each working day of the contract`() {
        val monday = LocalDate.of(2020, 1, 6)
        val sunday = monday.plusDays(6)

        assertEquals(BigDecimal("40.0000000000"), internal(LocalDate.of(2019, 1, 1), null).totalHoursInPeriod(monday, sunday))
        assertEquals(BigDecimal("12.8000000000"), internal(monday.plusDays(3), null, hoursPerWeek = 32).totalHoursInPeriod(monday, sunday))
        // Only the weekend, or no day at all
        assertEquals(BigDecimal("0.0"), internal(monday.plusDays(5), null).totalHoursInPeriod(monday, sunday))
        assertEquals(BigDecimal("0"), internal(sunday.plusDays(1), null).totalHoursInPeriod(monday, sunday))
        assertEquals(BigDecimal("0"), management(LocalDate.of(2019, 1, 1), null).totalHoursInPeriod(monday, sunday))
        assertEquals(
            40,
            listOf(internal(LocalDate.of(2019, 1, 1), null, hoursPerWeek = 24), external(monday.plusDays(3), null))
                .sumHoursWithinAPeriod(monday, sunday),
        )
    }

    @Test
    fun `an external contract costs its hours at the hourly rate`() {
        val monday = LocalDate.of(2020, 1, 6)

        assertEquals(
            BigDecimal("3000.00000000000"),
            external(LocalDate.of(2019, 1, 1), null).totalCostsInPeriod(monday, monday.plusDays(6)),
        )
    }

    @Test
    fun `a service contract has no costs or hours in a period`() {
        val contract = service(LocalDate.of(2019, 1, 1), null)

        assertThrows<NotImplementedError> { contract.totalCostsInPeriod(january.atDay(1), january.atEndOfMonth()) }
        assertThrows<NotImplementedError> { contract.totalHoursInPeriod(january.atDay(1), january.atEndOfMonth()) }
    }

    @Test
    fun `an hour costs the salary or fee of a working day spread over its hours`() {
        // January 2020 has 23 working days
        assertEquals(BigDecimal("25.0000000000"), internal(january.atDay(1), null, monthlySalary = 4600.0).costPerHour(january))
        assertEquals(BigDecimal("31.2500000000"), internal(january.atDay(1), null, 4600.0, hoursPerWeek = 32).costPerHour(january))
        assertEquals(BigDecimal.ZERO, internal(january.atDay(1), null, 4600.0, hoursPerWeek = 0).costPerHour(january))
        assertEquals(BigDecimal("75.0"), external(january.atDay(1), null).costPerHour(january))
        assertEquals(BigDecimal("50.0000000000"), management(january.atDay(1), null).costPerHour(january))
        assertEquals(BigDecimal.ZERO, service(january.atDay(1), null).costPerHour(january))
    }

    @Test
    fun `a working day costs a share of the month or a fifth of the week`() {
        assertEquals(BigDecimal("200.0000000000"), internal(january.atDay(1), null, monthlySalary = 4600.0).amountPerWorkingDay(january))
        assertEquals(BigDecimal("600.0000000000"), external(january.atDay(1), null).amountPerWorkingDay(january))
        assertEquals(BigDecimal("400.0000000000"), management(january.atDay(1), null).amountPerWorkingDay(january))
        assertEquals(BigDecimal("13.4782608696"), service(january.atDay(1), null).amountPerWorkingDay(january))
    }
}
