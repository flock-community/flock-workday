package community.flock.eco.workday.application.aggregation.domain.model

import community.flock.eco.workday.application.contract.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.contract.adapters.outbound.database.model.ContractExternal
import community.flock.eco.workday.application.contract.adapters.outbound.database.model.ContractInternal
import community.flock.eco.workday.application.contract.adapters.outbound.database.model.ContractManagement
import community.flock.eco.workday.application.contract.domain.model.ExternalContract
import community.flock.eco.workday.application.contract.domain.model.InternalContract
import community.flock.eco.workday.application.contract.domain.model.ManagementContract
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person
import java.time.LocalDate
import java.util.UUID

// The contracts as the database adapter hands them to the domain
abstract class ContractCostsFixture {
    private val testPerson =
        Person(
            id = 0,
            uuid = UUID.randomUUID(),
            firstname = "Test",
            lastname = "Test",
            email = "test@test.test",
            position = "Hm",
            number = null,
            reminders = false,
            user = null,
        )

    fun createContractExternal(
        startDate: LocalDate,
        endDate: LocalDate? = null,
        hourlyRate: Double,
        hoursPerWeek: Int,
    ): ExternalContract =
        ContractExternal(
            id = 1L,
            code = UUID.randomUUID().toString(),
            person = testPerson,
            from = startDate,
            to = endDate,
            hoursPerWeek = hoursPerWeek,
            hourlyRate = hourlyRate,
            billable = true,
        ).toDomain()

    fun createContractManagement(
        startDate: LocalDate,
        endDate: LocalDate? = null,
        salary: Double,
    ): ManagementContract =
        ContractManagement(
            id = 1L,
            code = UUID.randomUUID().toString(),
            person = testPerson,
            from = startDate,
            to = endDate,
            monthlyFee = salary,
        ).toDomain()

    fun createContractInternal(
        startDate: LocalDate,
        endDate: LocalDate? = null,
        salary: Double,
    ): InternalContract =
        ContractInternal(
            id = 1L,
            code = UUID.randomUUID().toString(),
            person = testPerson,
            from = startDate,
            to = endDate,
            monthlySalary = salary,
            hoursPerWeek = 36,
            holidayHours = 30,
            hackTimeBudget = 12,
            billable = true,
        ).toDomain()
}
