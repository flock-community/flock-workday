package community.flock.eco.workday.application.person.adapters.outbound.database

import community.flock.eco.workday.WorkdayIntegrationTest
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Address
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person
import community.flock.eco.workday.helpers.CreateHelper
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.data.domain.Pageable
import java.time.LocalDate

class PersonRepositoryTest(
    @Autowired private val repository: PersonRepository,
    @Autowired private val createHelper: CreateHelper,
) : WorkdayIntegrationTest() {
    @Test
    fun `should create person without email`() {
        val person =
            Person(
                firstname = "Maurice",
                lastname = "Moss",
                email = "",
                position = "",
                number = null,
                userId = null,
            )

        repository.save(person)
        val res = repository.findByUuid(person.uuid)
        assertThat(res).isNotEmpty
    }

    @Test
    fun `should create person with email`() {
        val person =
            Person(
                firstname = "Roy",
                lastname = "Trennerman",
                email = "roy@reynholm-industries.co.uk",
                position = "",
                number = null,
                userId = null,
            )

        repository.save(person)

        val res = repository.findByUuid(person.uuid)
        assertThat(res).isNotEmpty
    }

    @Test
    fun `should persist and hydrate an embedded address`() {
        val address =
            Address(
                street = "Sesamstraat",
                houseNumber = "123",
                houseNumberAddition = "A",
                postalCode = "1234 AB",
                city = "Hilversum",
            )
        val person =
            Person(
                firstname = "Bert",
                lastname = "Muppets",
                email = "bert@sesam.straat",
                position = "",
                number = null,
                userId = null,
                address = address,
            )

        repository.save(person)

        val res = repository.findByUuid(person.uuid)
        assertThat(res).isNotEmpty
        assertThat(res.get().address).isEqualTo(address)
    }

    @Test
    fun `should hydrate a person without address as address null`() {
        val person =
            Person(
                firstname = "Ernie",
                lastname = "Muppets",
                email = "ernie@sesam.straat",
                position = "",
                number = null,
                userId = null,
            )

        repository.save(person)

        val res = repository.findByUuid(person.uuid)
        assertThat(res).isNotEmpty
        assertThat(res.get().address).isNull()
    }

    @Test
    fun `should find person by firstname`() {
        val persons =
            listOf(
                Person(
                    firstname = "Roy",
                    lastname = "Jensen",
                    email = "roy@jensen-industries.co.uk",
                    position = "",
                    number = null,
                    userId = null,
                ),
                Person(
                    firstname = "Rob",
                    lastname = "Jansen",
                    email = "rob@jansen-industries.co.uk",
                    position = "",
                    number = null,
                    userId = null,
                ),
            )

        repository.saveAll(persons)

        val res1 = repository.findAllByFullName(Pageable.unpaged(), "ro")
        assertThat(res1.totalElements).isEqualTo(2)

        val res2 = repository.findAllByFullName(Pageable.unpaged(), "rob")
        assertThat(res2.totalElements).isEqualTo(1)

        val res3 = repository.findAllByFullName(Pageable.unpaged(), "ba")
        assertThat(res3.totalElements).isEqualTo(0)

        val res4 = repository.findAllByFullName(Pageable.unpaged(), "ROB")
        assertThat(res4.totalElements).isEqualTo(1)
    }

    @Test
    fun `should find person by lastname`() {
        val persons =
            listOf(
                Person(
                    firstname = "Roy",
                    lastname = "Jensen",
                    email = "roy@jensen-industries.co.uk",
                    position = "",
                    number = null,
                    userId = null,
                ),
                Person(
                    firstname = "Rob",
                    lastname = "Jansen",
                    email = "rob@jansen-industries.co.uk",
                    position = "",
                    number = null,
                    userId = null,
                ),
            )

        repository.saveAll(persons)

        val res1 = repository.findAllByFullName(Pageable.unpaged(), "j")
        assertThat(res1.totalElements).isEqualTo(2)

        val res2 = repository.findAllByFullName(Pageable.unpaged(), "jansen")
        assertThat(res2.totalElements).isEqualTo(1)

        val res3 = repository.findAllByFullName(Pageable.unpaged(), "ba")
        assertThat(res3.totalElements).isEqualTo(0)

        val res4 = repository.findAllByFullName(Pageable.unpaged(), "JANSEN")
        assertThat(res4.totalElements).isEqualTo(1)
    }

    @Test
    fun `should find person by full name`() {
        val persons =
            listOf(
                Person(
                    firstname = "Roy",
                    lastname = "Jensen",
                    email = "roy@jensen-industries.co.uk",
                    position = "",
                    number = null,
                    userId = null,
                ),
                Person(
                    firstname = "Rob",
                    lastname = "Jansen",
                    email = "rob@jansen-industries.co.uk",
                    position = "",
                    number = null,
                    userId = null,
                ),
            )

        repository.saveAll(persons)

        val res1 = repository.findAllByFullName(Pageable.unpaged(), "rob ja")
        assertThat(res1.totalElements).isEqualTo(1)

        val res2 = repository.findAllByFullName(Pageable.unpaged(), "roy jansen")
        assertThat(res2.totalElements).isEqualTo(0)
    }
}
