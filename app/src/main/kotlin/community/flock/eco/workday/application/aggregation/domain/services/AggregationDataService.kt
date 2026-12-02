package community.flock.eco.workday.application.aggregation.domain.services

import community.flock.eco.workday.application.aggregation.domain.model.AggregationData
import community.flock.eco.workday.application.assignment.domain.services.AssignmentService
import community.flock.eco.workday.application.contract.domain.services.ContractService
import community.flock.eco.workday.application.event.domain.services.EventService
import community.flock.eco.workday.application.leaveday.domain.services.LeaveDayService
import community.flock.eco.workday.application.sickday.domain.services.SickDayService
import community.flock.eco.workday.application.workday.domain.services.WorkDayService
import java.time.LocalDate
import java.util.UUID

/** Loads what the reports are made of: six queries for a period, however much there is in it. */
class AggregationDataService(
    private val assignmentService: AssignmentService,
    private val contractService: ContractService,
    private val leaveDayService: LeaveDayService,
    private val sickDayService: SickDayService,
    private val workDayService: WorkDayService,
    private val eventService: EventService,
) {
    fun findAllData(
        from: LocalDate,
        to: LocalDate,
    ) = AggregationData(
        sickDay = sickDayService.findAllActive(from, to),
        leaveDay = leaveDayService.findAllActive(from, to),
        workDay = workDayService.findAllActive(from, to),
        eventDay = eventService.findAllActiveAttendances(from, to),
        assignment = assignmentService.findAllActive(from, to),
        contract = contractService.findAllActive(from, to),
    )

    fun findAllData(
        from: LocalDate,
        to: LocalDate,
        personId: UUID,
    ) = AggregationData(
        sickDay = sickDayService.findAllActiveByPerson(from, to, personId),
        leaveDay = leaveDayService.findAllActiveByPerson(from, to, personId),
        workDay = workDayService.findAllActiveByPerson(from, to, personId),
        eventDay = eventService.findAllActiveAttendancesByPerson(from, to, personId),
        assignment = assignmentService.findAllActiveByPerson(from, to, personId),
        contract = contractService.findAllActiveByPerson(from, to, personId),
    )
}
