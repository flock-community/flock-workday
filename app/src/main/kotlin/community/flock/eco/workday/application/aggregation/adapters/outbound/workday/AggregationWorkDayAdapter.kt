package community.flock.eco.workday.application.aggregation.adapters.outbound.workday

import community.flock.eco.workday.application.aggregation.domain.model.Assignment
import community.flock.eco.workday.application.aggregation.domain.model.Client
import community.flock.eco.workday.application.aggregation.domain.model.Person
import community.flock.eco.workday.application.aggregation.domain.model.WorkDay
import community.flock.eco.workday.application.aggregation.domain.ports.WorkDayPort
import community.flock.eco.workday.application.workday.domain.services.WorkDayService
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.application.workday.domain.model.WorkDay as WorkDayModel

// The aggregation slice takes the work days from the domain service of the workday slice
@Component
class AggregationWorkDayAdapter(
    private val workDayService: WorkDayService,
) : WorkDayPort {
    override fun findAllActive(
        from: LocalDate,
        to: LocalDate,
    ): List<WorkDay> = workDayService.findAllActive(from, to).map { it.toAggregationWorkDay() }

    override fun findAllActiveByPerson(
        from: LocalDate,
        to: LocalDate,
        personUuid: UUID,
    ): List<WorkDay> = workDayService.findAllActiveByPerson(from, to, personUuid).map { it.toAggregationWorkDay() }
}

/** A work day of the workday slice as the aggregation slice knows it. */
fun WorkDayModel.toAggregationWorkDay(): WorkDay =
    WorkDay(
        code = code,
        from = from,
        to = to,
        hours = hours,
        days = days,
        assignment =
            assignment.let {
                Assignment(
                    internalId = it.internalId,
                    code = it.code,
                    role = it.role,
                    from = it.from,
                    to = it.to,
                    hourlyRate = it.hourlyRate,
                    hoursPerWeek = it.hoursPerWeek,
                    client = Client(it.client.internalId, it.client.code, it.client.name),
                    person = Person(it.person.internalId, it.person.uuid, it.person.firstname, it.person.lastname, it.person.active),
                )
            },
        status = status,
    )
