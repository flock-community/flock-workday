package community.flock.eco.workday.application.assignment.adapters.outbound.database.model

import community.flock.eco.workday.application.client.adapters.outbound.database.model.Client
import community.flock.eco.workday.application.client.adapters.outbound.database.model.aClient
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person
import community.flock.eco.workday.application.person.adapters.outbound.database.model.aPerson
import java.time.LocalDate

fun anAssignment(
    person: Person = aPerson(),
    client: Client = aClient(),
) = Assignment(
    from = LocalDate.of(2024, 1, 1),
    to = LocalDate.of(2024, 12, 31),
    hourlyRate = 100.0,
    hoursPerWeek = 40,
    client = client,
    person = person,
)
