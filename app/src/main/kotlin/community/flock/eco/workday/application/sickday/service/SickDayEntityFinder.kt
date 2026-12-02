package community.flock.eco.workday.application.sickday.service

import community.flock.eco.workday.application.common.domain.Status
import community.flock.eco.workday.application.sickday.adapters.outbound.database.SickdayRepository
import community.flock.eco.workday.application.sickday.adapters.outbound.database.model.SickDay
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID

/**
 * Looks up the JPA entities of sick days, for slices that work on entities and do not have an
 * isolated domain yet. Slices with an isolated domain use the domain SickDayService.
 */
@Component
class SickDayEntityFinder(
    private val sickDayRepository: SickdayRepository,
) {
    fun findAllByStatus(status: Status): Iterable<SickDay> = sickDayRepository.findAllByStatus(status)

    fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): Iterable<SickDay> = sickDayRepository.findAllActive(from, to).toSet()

    fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personCode: UUID,
    ): Iterable<SickDay> = sickDayRepository.findAllActiveByPerson(from, to, personCode).toSet()
}
