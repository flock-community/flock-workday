package community.flock.eco.workday.application.aggregation.domain.services

import community.flock.eco.workday.application.aggregation.domain.model.AggregationData
import community.flock.eco.workday.application.aggregation.domain.ports.AssignmentPort
import community.flock.eco.workday.application.aggregation.domain.ports.ContractPort
import community.flock.eco.workday.application.aggregation.domain.ports.EventPort
import community.flock.eco.workday.application.aggregation.domain.ports.LeaveDayPort
import community.flock.eco.workday.application.aggregation.domain.ports.SickDayPort
import community.flock.eco.workday.application.aggregation.domain.ports.UnassignedHoursPort
import community.flock.eco.workday.application.aggregation.domain.ports.WorkDayPort
import java.time.LocalDate
import java.util.UUID

/** Loads what the reports are made of: seven queries for a period, however much there is in it. */
class AggregationDataService(
    private val assignmentPort: AssignmentPort,
    private val contractPort: ContractPort,
    private val leaveDayPort: LeaveDayPort,
    private val sickDayPort: SickDayPort,
    private val workDayPort: WorkDayPort,
    private val eventPort: EventPort,
    private val unassignedHoursPort: UnassignedHoursPort,
) {
    fun findAllData(
        from: LocalDate,
        to: LocalDate,
    ) = AggregationData(
        sickDay = sickDayPort.findAllActive(from, to),
        leaveDay = leaveDayPort.findAllActive(from, to),
        workDay = workDayPort.findAllActive(from, to),
        eventDay = eventPort.findAllActiveAttendances(from, to),
        assignment = assignmentPort.findAllActive(from, to),
        contract = contractPort.findAllActive(from, to),
        unassignedHours = unassignedHoursPort.findAllActive(from, to),
    )

    fun findAllData(
        from: LocalDate,
        to: LocalDate,
        personId: UUID,
    ) = AggregationData(
        sickDay = sickDayPort.findAllActiveByPerson(from, to, personId),
        leaveDay = leaveDayPort.findAllActiveByPerson(from, to, personId),
        workDay = workDayPort.findAllActiveByPerson(from, to, personId),
        eventDay = eventPort.findAllActiveAttendancesByPerson(from, to, personId),
        assignment = assignmentPort.findAllActiveByPerson(from, to, personId),
        contract = contractPort.findAllActiveByPerson(from, to, personId),
        unassignedHours = unassignedHoursPort.findAllActiveByPerson(from, to, personId),
    )
}
