package community.flock.eco.workday.application.aggregation.service

import community.flock.eco.workday.application.assignment.adapters.outbound.database.model.Assignment
import community.flock.eco.workday.application.assignment.service.AssignmentEntityFinder
import community.flock.eco.workday.application.contract.adapters.outbound.database.model.Contract
import community.flock.eco.workday.application.contract.service.ContractEntityFinder
import community.flock.eco.workday.application.event.adapters.outbound.database.model.EventDay
import community.flock.eco.workday.application.event.service.EventEntityFinder
import community.flock.eco.workday.application.leaveday.adapters.outbound.database.model.LeaveDay
import community.flock.eco.workday.application.leaveday.service.LeaveDayEntityFinder
import community.flock.eco.workday.application.sickday.adapters.outbound.database.model.SickDay
import community.flock.eco.workday.application.sickday.service.SickDayEntityFinder
import community.flock.eco.workday.application.workday.adapters.outbound.database.model.WorkDay
import community.flock.eco.workday.application.workday.service.WorkDayEntityFinder
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.util.UUID

data class Data(
    val sickDay: Iterable<SickDay>,
    val leaveDay: Iterable<LeaveDay>,
    val workDay: Iterable<WorkDay>,
    val eventDay: Iterable<EventDay>,
    val assignment: Iterable<Assignment>,
    val contract: Iterable<Contract>,
)

@Service
class DataService(
    private val assignmentEntityFinder: AssignmentEntityFinder,
    private val contractEntityFinder: ContractEntityFinder,
    private val leaveDayEntityFinder: LeaveDayEntityFinder,
    private val sickDayEntityFinder: SickDayEntityFinder,
    private val workDayEntityFinder: WorkDayEntityFinder,
    private val eventEntityFinder: EventEntityFinder,
) {
    fun findAllData(
        from: LocalDate,
        to: LocalDate,
    ) = Data(
        sickDay = sickDayEntityFinder.findAllActive(from, to),
        leaveDay = leaveDayEntityFinder.findAllActive(from, to),
        workDay = workDayEntityFinder.findAllActive(from, to),
        eventDay = eventEntityFinder.findAllActiveDays(from, to),
        assignment = assignmentEntityFinder.findAllActive(from, to),
        contract = contractEntityFinder.findAllActive(from, to),
    )

    fun findAllData(
        from: LocalDate,
        to: LocalDate,
        personId: UUID,
    ) = Data(
        sickDay = sickDayEntityFinder.findAllActiveByPerson(from, to, personId),
        leaveDay = leaveDayEntityFinder.findAllActiveByPerson(from, to, personId),
        workDay = workDayEntityFinder.findAllActiveByPerson(from, to, personId),
        eventDay = eventEntityFinder.findAllActiveDaysByPerson(from, to, personId),
        assignment = assignmentEntityFinder.findAllActiveByPerson(from, to, personId),
        contract = contractEntityFinder.findAllActiveByPerson(from, to, personId),
    )
}
