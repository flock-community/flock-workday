package community.flock.eco.workday.application.aggregation.domain.model

/** Everything the reports are made of, for one period: of everyone, or of one person. */
data class AggregationData(
    val sickDay: List<SickDay>,
    val leaveDay: List<LeaveDay>,
    val workDay: List<WorkDay>,
    val eventDay: List<EventAttendance>,
    val assignment: List<Assignment>,
    val contract: List<Contract>,
    val unassignedHours: List<UnassignedHours>,
) {
    /**
     * Everyone with an assignment, contract, sick day, leave day, work day or unassigned hours in
     * the data, in the order they are first met in. Someone with nothing but event days is not in it. Kept as it was.
     */
    fun allPersons(): List<Person> =
        (
            assignment.map { it.person } +
                contract.map { it.person } +
                sickDay.map { it.person } +
                leaveDay.map { it.person } +
                workDay.map { it.assignment.person } +
                unassignedHours.map { it.person }
        ).filterNotNull()
            .distinctBy { it.uuid }
}

/** Whether this is [person]. A person is told apart by uuid, as the entities the reports once worked on were. */
infix fun Person?.isPerson(person: Person): Boolean = this?.uuid == person.uuid
