package community.flock.eco.workday.application.person.domain.model

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

fun aPerson() =
    Person(
        internalId = 3,
        uuid = UUID.randomUUID(),
        firstname = "Henk",
        lastname = "Henkszoon",
        email = "henk@hotmail.com",
        position = "Links-achter",
        number = "drie",
        birthdate = LocalDate.of(1990, 5, 27),
        joinDate = LocalDate.of(2020, 4, 5),
        active = true,
        lastActiveAt = Instant.now(),
        reminders = true,
        receiveEmail = true,
        shoeSize = null,
        shirtSize = null,
        googleDriveId = null,
        address = null,
        user =
            PersonUser(
                internalId = 4,
                code = UUID.randomUUID().toString(),
                name = "Henk Henkszoon",
                email = "henk@hotmail.com",
                enabled = true,
                authorities = emptySet(),
                created = LocalDateTime.of(2020, 4, 5, 14, 30),
            ),
    )
