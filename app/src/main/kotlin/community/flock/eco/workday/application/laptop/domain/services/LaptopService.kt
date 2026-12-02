package community.flock.eco.workday.application.laptop.domain.services

import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.laptop.domain.model.Laptop
import community.flock.eco.workday.application.laptop.domain.model.LaptopForm
import community.flock.eco.workday.application.laptop.domain.model.LaptopPersonNotFoundException
import community.flock.eco.workday.application.laptop.domain.model.LaptopSerialNumberInUseException
import community.flock.eco.workday.application.laptop.domain.ports.LaptopPersistencePort
import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.eco.workday.application.person.domain.ports.PersonPersistencePort
import java.util.UUID

class LaptopService(
    private val laptopRepository: LaptopPersistencePort,
    private val personRepository: PersonPersistencePort,
) {
    fun findAll(pageable: Pageable): Page<Laptop> = laptopRepository.findAll(pageable)

    fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<Laptop> = laptopRepository.findAllByPersonUuid(personUuid, pageable)

    /**
     * The laptops handed out to the person behind the user with [userCode], sorted by
     * name. A user without a person cannot have a laptop, so that is simply an empty list.
     */
    fun findAllByUserCode(userCode: String): List<Laptop> = laptopRepository.findAllByUserCode(userCode)

    fun findByCode(code: String): Laptop? = laptopRepository.findByCode(code)

    fun create(form: LaptopForm): Laptop = laptopRepository.save(form.internalize())

    fun update(
        code: String,
        form: LaptopForm,
    ): Laptop? = findByCode(code)?.let { laptopRepository.save(form.internalize(it)) }

    fun deleteByCode(code: String) = laptopRepository.deleteByCode(code)

    /**
     * Builds the laptop to persist. The serial number must be unique across laptops
     * (ignoring case); when updating, the laptop being updated may of course keep its
     * own serial number. Presence and shape of the fields are the contract's concern.
     */
    private fun LaptopForm.internalize(existing: Laptop? = null): Laptop {
        val name = name.trim()
        val serialNumber = serialNumber.trim()
        laptopRepository
            .findBySerialNumberIgnoreCase(serialNumber)
            ?.takeIf { it.internalId != existing?.internalId }
            ?.let { throw LaptopSerialNumberInUseException(serialNumber) }
        return Laptop(
            internalId = existing?.internalId ?: 0,
            code = existing?.code ?: UUID.randomUUID().toString(),
            name = name,
            serialNumber = serialNumber,
            contractSigned = contractSigned,
            purchaseDate = purchaseDate,
            person = personId?.let { findPerson(it) },
        )
    }

    private fun findPerson(personId: UUID): Person =
        personRepository.findByUuid(personId)
            ?: throw LaptopPersonNotFoundException(personId)
}
