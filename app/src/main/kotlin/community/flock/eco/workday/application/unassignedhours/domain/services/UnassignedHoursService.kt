package community.flock.eco.workday.application.unassignedhours.domain.services

import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.unassignedhours.domain.model.UnassignedHours
import community.flock.eco.workday.application.unassignedhours.domain.model.UnassignedHoursForm
import community.flock.eco.workday.application.unassignedhours.domain.model.UnassignedHoursPersonNotFoundException
import community.flock.eco.workday.application.unassignedhours.domain.ports.PersonPort
import community.flock.eco.workday.application.unassignedhours.domain.ports.UnassignedHoursPersistencePort
import java.time.LocalDate
import java.util.UUID

/** Unassigned hours. Only an admin registers them, so unlike sick days and leave days they need no approval. */
class UnassignedHoursService(
    private val unassignedHoursRepository: UnassignedHoursPersistencePort,
    private val personPort: PersonPort,
) {
    fun findAll(pageable: Pageable): Page<UnassignedHours> = unassignedHoursRepository.findAll(pageable)

    fun findByCode(code: String): UnassignedHours? = unassignedHoursRepository.findByCode(code)

    fun findAllByPersonUuid(
        personUuid: UUID,
        pageable: Pageable,
    ): Page<UnassignedHours> = unassignedHoursRepository.findAllByPersonUuid(personUuid, pageable)

    fun findAllByPersonUserCode(
        userCode: String,
        pageable: Pageable,
    ): Page<UnassignedHours> = unassignedHoursRepository.findAllByPersonUserCode(userCode, pageable)

    /** The unassigned hours that have at least one day between [from] and [to]. */
    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<UnassignedHours> = unassignedHoursRepository.findAllActive(from, to)

    /** The unassigned hours of the person with [personUuid] that have at least one day between [from] and [to]. */
    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<UnassignedHours> = unassignedHoursRepository.findAllActiveByPerson(from, to, personUuid)

    fun create(form: UnassignedHoursForm): UnassignedHours = form.save(internalId = 0, code = UUID.randomUUID().toString())

    /** Replaces the unassigned hours with [code] by [form]; null when there are none with that code. */
    fun update(
        code: String,
        form: UnassignedHoursForm,
    ): UnassignedHours? =
        unassignedHoursRepository
            .findByCode(code)
            ?.let { form.save(internalId = it.internalId, code = it.code) }

    fun deleteByCode(code: String) = unassignedHoursRepository.deleteByCode(code)

    private fun UnassignedHoursForm.save(
        internalId: Long,
        code: String,
    ): UnassignedHours {
        validate()
        return unassignedHoursRepository.save(
            UnassignedHours(
                internalId = internalId,
                code = code,
                from = from,
                to = to,
                hours = hours,
                days = days,
                description = description,
                person = personPort.findByUuid(personId) ?: throw UnassignedHoursPersonNotFoundException(personId),
            ),
        )
    }
}
