package community.flock.eco.workday.application.person.domain.services

import community.flock.eco.workday.application.common.domain.ports.ApplicationEventPublisherPort
import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.person.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person
import community.flock.eco.workday.application.person.domain.ports.AuditPort
import community.flock.eco.workday.application.person.domain.ports.PersonPersistencePort
import community.flock.eco.workday.application.person.domain.ports.UserPort
import community.flock.eco.workday.helpers.DirectTransaction
import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.junit5.MockKExtension
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import java.time.LocalDate
import java.time.Month
import kotlin.test.assertEquals

@ExtendWith(MockKExtension::class)
class PersonServiceTest {
    @MockK
    lateinit var repository: PersonPersistencePort

    @MockK
    lateinit var userPort: UserPort

    @RelaxedMockK
    lateinit var audit: AuditPort

    private val transaction: TransactionPort = DirectTransaction

    @RelaxedMockK
    lateinit var applicationEventPublisher: ApplicationEventPublisherPort

    @InjectMockKs
    lateinit var personService: PersonService

    @Test
    fun `find person events when birthday is in next year`() {
        val start = LocalDate.of(2022, Month.DECEMBER, 1)
        val end = LocalDate.of(2023, Month.JANUARY, 31)
        val person =
            Person(
                firstname = "john",
                lastname = "doe",
                email = "john@doe",
                position = "Software engineer",
                number = null,
                userId = null,
                birthdate = LocalDate.of(1985, Month.JANUARY, 1),
            )

        every { repository.findAllByActive(true) } returns listOf(person.toDomain(user = null))

        val result = personService.findAllPersonEvents(start, end)

        assertEquals(1, result.size)
    }

    @Test
    fun `find person events same year`() {
        val start = LocalDate.of(2022, Month.DECEMBER, 1)
        val end = LocalDate.of(2022, Month.DECEMBER, 31)
        val person =
            Person(
                firstname = "john",
                lastname = "doe",
                email = "john@doe",
                position = "Software engineer",
                number = null,
                userId = null,
                birthdate = LocalDate.of(1985, Month.DECEMBER, 15),
            )

        every { repository.findAllByActive(true) } returns listOf(person.toDomain(user = null))

        val result = personService.findAllPersonEvents(start, end)

        assertEquals(1, result.size)
    }
}
