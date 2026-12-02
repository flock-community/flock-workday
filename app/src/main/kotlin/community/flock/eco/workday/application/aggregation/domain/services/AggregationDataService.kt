package community.flock.eco.workday.application.aggregation.domain.services

import community.flock.eco.workday.application.aggregation.domain.model.AggregationData
import community.flock.eco.workday.application.assignment.domain.ports.AssignmentPersistencePort
import community.flock.eco.workday.application.contract.domain.ports.ContractPersistencePort
import community.flock.eco.workday.application.event.domain.ports.EventPersistencePort
import community.flock.eco.workday.application.leaveday.domain.ports.LeaveDayPersistencePort
import community.flock.eco.workday.application.sickday.domain.ports.SickDayPersistencePort
import community.flock.eco.workday.application.workday.domain.ports.WorkDayPersistencePort
import java.time.LocalDate
import java.util.UUID

/** Loads what the reports are made of: six queries for a period, however much there is in it. */
class AggregationDataService(
    private val assignmentRepository: AssignmentPersistencePort,
    private val contractRepository: ContractPersistencePort,
    private val leaveDayRepository: LeaveDayPersistencePort,
    private val sickDayRepository: SickDayPersistencePort,
    private val workDayRepository: WorkDayPersistencePort,
    private val eventRepository: EventPersistencePort,
) {
    fun findAllData(
        from: LocalDate,
        to: LocalDate,
    ) = AggregationData(
        sickDay = sickDayRepository.findAllActive(from, to),
        leaveDay = leaveDayRepository.findAllActive(from, to),
        workDay = workDayRepository.findAllActive(from, to),
        eventDay = eventRepository.findAllActiveAttendances(from, to),
        assignment = assignmentRepository.findAllActive(from, to),
        contract = contractRepository.findAllActive(from, to),
    )

    fun findAllData(
        from: LocalDate,
        to: LocalDate,
        personId: UUID,
    ) = AggregationData(
        sickDay = sickDayRepository.findAllActiveByPerson(from, to, personId),
        leaveDay = leaveDayRepository.findAllActiveByPerson(from, to, personId),
        workDay = workDayRepository.findAllActiveByPerson(from, to, personId),
        eventDay = eventRepository.findAllActiveAttendancesByPerson(from, to, personId),
        assignment = assignmentRepository.findAllActiveByPerson(from, to, personId),
        contract = contractRepository.findAllActiveByPerson(from, to, personId),
    )
}
