package community.flock.eco.workday.application.laptop.domain.model

import community.flock.eco.workday.application.person.domain.model.Person
import java.util.UUID

/** Thrown when a laptop form cannot be turned into a valid laptop. */
sealed class LaptopValidationException(
    override val message: String,
) : RuntimeException(message)

class LaptopInvalidInputException(
    message: String,
) : LaptopValidationException(message)

class LaptopSerialNumberInUseException(
    serialNumber: String,
) : LaptopValidationException("A laptop with serial number '$serialNumber' is already registered")

class LaptopPersonNotFoundException(
    personId: UUID,
) : LaptopValidationException("Person $personId not found")
