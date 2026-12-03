package community.flock.eco.workday.application.assignment.domain.model

import community.flock.eco.workday.application.assignment.adapters.outbound.person.toAssignmentPerson
import community.flock.eco.workday.application.person.domain.model.aPerson
import java.time.LocalDate
import java.util.UUID

fun anAssignment(
    person: AssignmentPerson = aPerson().toAssignmentPerson(),
    client: AssignmentClient = AssignmentClient(internalId = 5, code = "27620486-77f5-4484-b155-6e318bd24921", name = "DHL"),
) = Assignment(
    internalId = 0,
    code = UUID.randomUUID().toString(),
    role = null,
    from = LocalDate.of(2024, 1, 1),
    to = LocalDate.of(2024, 12, 31),
    hourlyRate = 100.0,
    hoursPerWeek = 40,
    client = client,
    person = person,
    project = null,
)
