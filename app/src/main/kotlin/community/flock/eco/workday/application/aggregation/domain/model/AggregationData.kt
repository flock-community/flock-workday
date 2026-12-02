package community.flock.eco.workday.application.aggregation.domain.model

import community.flock.eco.workday.application.assignment.domain.model.Assignment
import community.flock.eco.workday.application.contract.domain.model.Contract
import community.flock.eco.workday.application.event.domain.model.EventAttendance
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDay
import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.eco.workday.application.sickday.domain.model.SickDay
import community.flock.eco.workday.application.workday.domain.model.WorkDay

/** Everything the reports are made of, for one period: of everyone, or of one person. */
data class AggregationData(
    val sickDay: List<SickDay>,
    val leaveDay: List<LeaveDay>,
    val workDay: List<WorkDay>,
    val eventDay: List<EventAttendance>,
    val assignment: List<Assignment>,
    val contract: List<Contract>,
) {
    /**
     * Everyone with an assignment, contract, sick day, leave day or work day in the data, in the order
     * they are first met in. Someone with nothing but event days is not in it. Kept as it was.
     */
    fun allPersons(): List<Person> =
        (
            assignment.map { it.person } +
                contract.map { it.person } +
                sickDay.map { it.person } +
                leaveDay.map { it.person } +
                workDay.map { it.assignment.person }
        ).filterNotNull()
            .distinctBy { it.uuid }
}

/** Whether this is [person]. A person is told apart by uuid, as the entities the reports once worked on were. */
infix fun Person?.isPerson(person: Person): Boolean = this?.uuid == person.uuid
