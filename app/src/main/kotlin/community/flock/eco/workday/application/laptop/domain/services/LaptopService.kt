package community.flock.eco.workday.application.laptop.domain.services

import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.laptop.domain.model.Laptop
import community.flock.eco.workday.application.laptop.domain.model.LaptopForm
import community.flock.eco.workday.application.laptop.domain.model.LaptopPerson
import community.flock.eco.workday.application.laptop.domain.model.LaptopPersonNotFoundException
import community.flock.eco.workday.application.laptop.domain.model.LaptopSerialNumberInUseException
import community.flock.eco.workday.application.laptop.domain.ports.AuditPort
import community.flock.eco.workday.application.laptop.domain.ports.LaptopPersistencePort
import community.flock.eco.workday.application.laptop.domain.ports.PersonPort
import java.util.UUID

class LaptopService(
    private val laptopRepository: LaptopPersistencePort,
    private val personPort: PersonPort,
    private val audit: AuditPort,
    private val transaction: TransactionPort,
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

    fun create(form: LaptopForm): Laptop =
        transaction.inTransaction {
            laptopRepository.save(form.internalize()).also { audit.record(old = null, new = it) }
        }

    fun update(
        code: String,
        form: LaptopForm,
    ): Laptop? =
        transaction.inTransaction {
            laptopRepository.findByCodeForUpdate(code)?.let { existing ->
                laptopRepository.save(form.internalize(existing)).also { audit.record(old = existing, new = it) }
            }
        }

    fun deleteByCode(code: String) {
        transaction.inTransaction {
            laptopRepository.findByCodeForUpdate(code)?.let { existing ->
                laptopRepository.deleteByCode(code)
                audit.record(old = existing, new = null)
            }
        }
    }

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

    private fun findPerson(personId: UUID): LaptopPerson =
        personPort.findByUuid(personId)
            ?: throw LaptopPersonNotFoundException(personId)
}
