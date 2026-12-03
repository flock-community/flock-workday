package community.flock.eco.workday.application.event.domain.services

import community.flock.eco.workday.WorkdayIntegrationTest
import community.flock.eco.workday.application.person.adapters.outbound.database.PersonRepository
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person
import community.flock.eco.workday.helpers.CreateHelper
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.time.LocalDate

class PeriodicReviewServiceIntegrationTest(
    @Autowired private val service: PeriodicReviewService,
    @Autowired private val personRepository: PersonRepository,
    @Autowired private val createHelper: CreateHelper,
) : WorkdayIntegrationTest() {
    @Test
    fun `lists the active persons with an internal contract running on the date`() {
        val today = LocalDate.of(2026, 10, 30)
        val running = createHelper.createPersonEntity("Running", "Internal")
        val openEnded = createHelper.createPersonEntity("OpenEnded", "Internal")
        val ended = createHelper.createPersonEntity("Ended", "Internal")
        val future = createHelper.createPersonEntity("Future", "Internal")
        val external = createHelper.createPersonEntity("Running", "External")
        val inactive =
            personRepository.save(
                Person(
                    firstname = "Inactive",
                    lastname = "Internal",
                    email = "inactive@internal",
                    position = "",
                    number = null,
                    userId = null,
                    active = false,
                ),
            )

        createHelper.createContractInternal(running, today.minusYears(1), today)
        createHelper.createContractInternal(openEnded, today.minusYears(1), null)
        // A second contract for the same person must not list them twice.
        createHelper.createContractInternal(openEnded, today.minusYears(2), today.plusMonths(1))
        createHelper.createContractInternal(ended, today.minusYears(1), today.minusDays(1))
        createHelper.createContractInternal(future, today.plusDays(1), null)
        createHelper.createContractExternal(external, today.minusYears(1), null)
        createHelper.createContractInternal(inactive, today.minusYears(1), null)

        val res = service.findAllInternal(today)

        assertThat(res.map { it.person.uuid }).containsExactlyInAnyOrder(running.uuid, openEnded.uuid)
    }
}
