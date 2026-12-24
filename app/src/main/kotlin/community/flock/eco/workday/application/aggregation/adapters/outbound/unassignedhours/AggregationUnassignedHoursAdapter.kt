package community.flock.eco.workday.application.aggregation.adapters.outbound.unassignedhours

import community.flock.eco.workday.application.aggregation.domain.model.Person
import community.flock.eco.workday.application.aggregation.domain.model.UnassignedHours
import community.flock.eco.workday.application.aggregation.domain.ports.UnassignedHoursPort
import community.flock.eco.workday.application.unassignedhours.domain.services.UnassignedHoursService
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.application.unassignedhours.domain.model.UnassignedHours as UnassignedHoursModel

// The aggregation slice takes the unassigned hours from the domain service of the unassignedhours slice
@Component
class AggregationUnassignedHoursAdapter(
    private val unassignedHoursService: UnassignedHoursService,
) : UnassignedHoursPort {
    override fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<UnassignedHours> = unassignedHoursService.findAllActive(from, to).map { it.toSource() }

    override fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<UnassignedHours> = unassignedHoursService.findAllActiveByPerson(from, to, personUuid).map { it.toSource() }

    private fun UnassignedHoursModel.toSource(): UnassignedHours =
        UnassignedHours(
            from = from,
            to = to,
            hours = hours,
            days = days,
            person = person.let { Person(it.internalId, it.uuid, it.firstname, it.lastname, it.active) },
        )
}
