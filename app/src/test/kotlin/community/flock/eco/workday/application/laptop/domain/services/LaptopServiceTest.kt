package community.flock.eco.workday.application.laptop.domain.services

import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.laptop.adapters.outbound.person.toLaptopPerson
import community.flock.eco.workday.application.laptop.domain.model.Laptop
import community.flock.eco.workday.application.laptop.domain.model.LaptopForm
import community.flock.eco.workday.application.laptop.domain.model.LaptopPerson
import community.flock.eco.workday.application.laptop.domain.model.LaptopPersonNotFoundException
import community.flock.eco.workday.application.laptop.domain.model.LaptopSerialNumberInUseException
import community.flock.eco.workday.application.laptop.domain.ports.AuditPort
import community.flock.eco.workday.application.laptop.domain.ports.LaptopPersistencePort
import community.flock.eco.workday.application.laptop.domain.ports.PersonPort
import community.flock.eco.workday.application.person.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.person.domain.model.aPerson
import community.flock.eco.workday.helpers.DirectTransaction
import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.junit5.MockKExtension
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import java.time.LocalDate
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

@ExtendWith(MockKExtension::class)
class LaptopServiceTest {
    @MockK
    lateinit var laptopRepository: LaptopPersistencePort

    @MockK
    lateinit var personPort: PersonPort

    @RelaxedMockK
    lateinit var audit: AuditPort

    private val transaction: TransactionPort = DirectTransaction

    @InjectMockKs
    lateinit var laptopService: LaptopService

    private fun form(
        name: String = "MacBook Pro",
        serialNumber: String = "C02XK1",
        contractSigned: Boolean = false,
        purchaseDate: LocalDate? = null,
        personId: UUID? = null,
    ) = LaptopForm(
        name = name,
        serialNumber = serialNumber,
        contractSigned = contractSigned,
        purchaseDate = purchaseDate,
        personId = personId,
    )

    private fun aLaptop(
        internalId: Long,
        code: String = UUID.randomUUID().toString(),
        name: String,
        serialNumber: String,
        person: LaptopPerson? = null,
    ) = Laptop(
        internalId = internalId,
        code = code,
        name = name,
        serialNumber = serialNumber,
        contractSigned = false,
        purchaseDate = null,
        person = person,
    )

    private fun stubSave() {
        val saved = slot<Laptop>()
        every { laptopRepository.save(capture(saved)) } answers { saved.captured }
    }

    @Test
    fun `create trims the name and serial number and links the person`() {
        val person = aPerson().toLaptopPerson()
        every { laptopRepository.findBySerialNumberIgnoreCase("C02XK1") } returns null
        every { personPort.findByUuid(person.uuid) } returns person
        stubSave()

        val laptop =
            laptopService.create(
                form(
                    name = "  MacBook Pro ",
                    serialNumber = " C02XK1 ",
                    contractSigned = true,
                    purchaseDate = LocalDate.of(2024, 5, 3),
                    personId = person.uuid,
                ),
            )

        assertEquals("MacBook Pro", laptop.name)
        assertEquals("C02XK1", laptop.serialNumber)
        assertEquals(true, laptop.contractSigned)
        assertEquals(LocalDate.of(2024, 5, 3), laptop.purchaseDate)
        assertSame(person, laptop.person)
    }

    @Test
    fun `create without a person leaves the laptop unassigned`() {
        every { laptopRepository.findBySerialNumberIgnoreCase("C02XK1") } returns null
        stubSave()

        val laptop = laptopService.create(form())

        assertNull(laptop.person)
        verify(exactly = 0) { personPort.findByUuid(any()) }
    }

    @Test
    fun `create rejects a serial number that another laptop already has`() {
        every { laptopRepository.findBySerialNumberIgnoreCase("C02XK1") } returns
            aLaptop(internalId = 7, name = "Other", serialNumber = "c02xk1")

        assertThrows<LaptopSerialNumberInUseException> { laptopService.create(form()) }
        verify(exactly = 0) { laptopRepository.save(any()) }
    }

    @Test
    fun `create rejects an unknown person`() {
        val personId = UUID.randomUUID()
        every { laptopRepository.findBySerialNumberIgnoreCase("C02XK1") } returns null
        every { personPort.findByUuid(personId) } returns null

        assertThrows<LaptopPersonNotFoundException> { laptopService.create(form(personId = personId)) }
        verify(exactly = 0) { laptopRepository.save(any()) }
    }

    @Test
    fun `update keeps the id and code and may keep its own serial number`() {
        val existing =
            aLaptop(
                internalId = 7,
                code = "the-code",
                name = "Old name",
                serialNumber = "C02XK1",
                person = aPerson().toLaptopPerson(),
            )
        every { laptopRepository.findByCodeForUpdate("the-code") } returns existing
        every { laptopRepository.findBySerialNumberIgnoreCase("C02XK1") } returns existing
        stubSave()

        val updated = laptopService.update("the-code", form(name = "New name", contractSigned = true))

        assertEquals(7, updated?.internalId)
        assertEquals("the-code", updated?.code)
        assertEquals("New name", updated?.name)
        assertEquals(true, updated?.contractSigned)
        assertNull(updated?.person)
    }

    @Test
    fun `update rejects the serial number of another laptop`() {
        val existing = aLaptop(internalId = 7, code = "the-code", name = "Mine", serialNumber = "MINE")
        every { laptopRepository.findByCodeForUpdate("the-code") } returns existing
        every { laptopRepository.findBySerialNumberIgnoreCase("THEIRS") } returns
            aLaptop(internalId = 8, name = "Theirs", serialNumber = "THEIRS")

        assertThrows<LaptopSerialNumberInUseException> { laptopService.update("the-code", form(serialNumber = "THEIRS")) }
        verify(exactly = 0) { laptopRepository.save(any()) }
    }

    @Test
    fun `update of an unknown code returns null`() {
        every { laptopRepository.findByCodeForUpdate("unknown") } returns null

        assertNull(laptopService.update("unknown", form()))
        verify(exactly = 0) { laptopRepository.save(any()) }
    }
}
