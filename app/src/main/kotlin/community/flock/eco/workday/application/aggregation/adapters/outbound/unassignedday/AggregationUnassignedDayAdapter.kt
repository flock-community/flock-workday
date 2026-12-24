package community.flock.eco.workday.application.aggregation.adapters.outbound.unassignedday

import community.flock.eco.workday.application.aggregation.domain.model.Person
import community.flock.eco.workday.application.aggregation.domain.model.UnassignedDay
import community.flock.eco.workday.application.aggregation.domain.ports.UnassignedDayPort
import community.flock.eco.workday.application.unassignedday.domain.services.UnassignedDayService
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.application.unassignedday.domain.model.UnassignedDay as UnassignedDayModel

// The aggregation slice takes the unassigned days from the domain service of the unassignedday slice
@Component
class AggregationUnassignedDayAdapter(
    private val unassignedDayService: UnassignedDayService,
) : UnassignedDayPort {
    override fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<UnassignedDay> = unassignedDayService.findAllActive(from, to).map { it.toSource() }

    override fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<UnassignedDay> = unassignedDayService.findAllActiveByPerson(from, to, personUuid).map { it.toSource() }

    private fun UnassignedDayModel.toSource(): UnassignedDay =
        UnassignedDay(
            from = from,
            to = to,
            hours = hours,
            days = days,
            person = person.let { Person(it.internalId, it.uuid, it.firstname, it.lastname, it.active) },
        )
}
