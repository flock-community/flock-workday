package community.flock.eco.workday.application.contract.domain.services

import community.flock.eco.workday.WorkdayIntegrationTest
import community.flock.eco.workday.application.contract.domain.model.ExternalContractForm
import community.flock.eco.workday.application.contract.domain.model.InternalContractForm
import community.flock.eco.workday.application.contract.domain.model.ManagementContractForm
import community.flock.eco.workday.application.contract.domain.model.ServiceContractForm
import community.flock.eco.workday.helpers.CreateHelper
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.math.BigDecimal
import java.time.LocalDate
import kotlin.test.assertEquals

class ContractServiceTest(
    @Autowired val contractService: ContractService,
    @Autowired val createHelper: CreateHelper,
) : WorkdayIntegrationTest() {
    private val from = LocalDate.of(2026, 1, 1)

    @Test
    fun `an internal contract keeps its code when it is updated`() {
        val form =
            InternalContractForm(
                personId = createHelper.createPersonEntity().uuid,
                monthlySalary = 4000.0,
                hoursPerWeek = 40,
                from = from,
                to = null,
                holidayHours = 192,
                hackTimeBudget = 160,
                billable = true,
                // As the database gives it back, with two decimals
                trainingMoneyBudget = BigDecimal("3200.00"),
            )
        val contract = contractService.create(form)

        val updated = contractService.update(contract.code, form.copy(monthlySalary = 4500.0))

        assertEquals(contract.code, updated?.code)
        assertEquals(updated, contractService.findByCode(contract.code))
    }

    @Test
    fun `an external contract keeps its code when it is updated`() {
        val form =
            ExternalContractForm(
                personId = createHelper.createPersonEntity().uuid,
                hourlyRate = 75.0,
                hoursPerWeek = 40,
                from = from,
                to = null,
                billable = true,
            )
        val contract = contractService.create(form)

        val updated = contractService.update(contract.code, form.copy(hourlyRate = 80.0))

        assertEquals(contract.code, updated?.code)
        assertEquals(updated, contractService.findByCode(contract.code))
    }

    @Test
    fun `a management contract keeps its code when it is updated`() {
        val form =
            ManagementContractForm(
                personId = createHelper.createPersonEntity().uuid,
                from = from,
                to = null,
                monthlyFee = 1000.0,
            )
        val contract = contractService.create(form)

        val updated = contractService.update(contract.code, form.copy(monthlyFee = 1200.0))

        assertEquals(contract.code, updated?.code)
        assertEquals(updated, contractService.findByCode(contract.code))
    }

    @Test
    fun `a service contract keeps its code when it is updated`() {
        val form = ServiceContractForm(from = from, to = null, monthlyCosts = 100.0, description = "Hosting")
        val contract = contractService.create(form)

        val updated = contractService.update(contract.code, form.copy(monthlyCosts = 120.0))

        assertEquals(contract.code, updated?.code)
        assertEquals(updated, contractService.findByCode(contract.code))
    }
}
