package community.flock.eco.workday.application.aggregation.domain.model

import java.time.LocalDate
import java.util.UUID

// The contracts as the aggregation slice gets them from the contract slice
abstract class ContractCostsFixture {
    private val testPerson =
        Person(
            internalId = 0,
            uuid = UUID.randomUUID(),
            firstname = "Test",
            lastname = "Test",
            active = true,
        )

    fun createContractExternal(
        startDate: LocalDate,
        endDate: LocalDate? = null,
        hourlyRate: Double,
        hoursPerWeek: Int,
    ): ExternalContract =
        ExternalContract(
            internalId = 1L,
            code = UUID.randomUUID().toString(),
            person = testPerson,
            from = startDate,
            to = endDate,
            hoursPerWeek = hoursPerWeek,
            hourlyRate = hourlyRate,
            billable = true,
        )

    fun createContractManagement(
        startDate: LocalDate,
        endDate: LocalDate? = null,
        salary: Double,
    ): ManagementContract =
        ManagementContract(
            internalId = 1L,
            code = UUID.randomUUID().toString(),
            person = testPerson,
            from = startDate,
            to = endDate,
            monthlyFee = salary,
        )

    fun createContractInternal(
        startDate: LocalDate,
        endDate: LocalDate? = null,
        salary: Double,
    ): InternalContract =
        InternalContract(
            internalId = 1L,
            code = UUID.randomUUID().toString(),
            person = testPerson,
            from = startDate,
            to = endDate,
            monthlySalary = salary,
            hoursPerWeek = 36,
            holidayHours = 30,
            hackTimeBudget = 12,
            billable = true,
        )
}
