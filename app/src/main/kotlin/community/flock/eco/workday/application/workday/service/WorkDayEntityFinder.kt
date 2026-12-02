package community.flock.eco.workday.application.workday.service

import community.flock.eco.workday.application.common.domain.Status
import community.flock.eco.workday.application.common.util.toNullable
import community.flock.eco.workday.application.workday.adapters.outbound.database.WorkDayRepository
import community.flock.eco.workday.application.workday.adapters.outbound.database.model.WorkDay
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID

/**
 * Looks up the JPA entities of work days, for slices that work on entities and do not have an
 * isolated domain yet. Slices with an isolated domain use the domain WorkDayService.
 */
@Component
class WorkDayEntityFinder(
    private val workDayRepository: WorkDayRepository,
) {
    fun findByCode(code: String): WorkDay? = workDayRepository.findByCode(code).toNullable()

    fun findAllByStatus(status: Status): Iterable<WorkDay> = workDayRepository.findAllByStatus(status)

    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): Iterable<WorkDay> = workDayRepository.findAllActive(from, to).toSet()

    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personCode: UUID,
    ): Iterable<WorkDay> = workDayRepository.findAllActiveByPerson(from, to, personCode).toSet()
}
