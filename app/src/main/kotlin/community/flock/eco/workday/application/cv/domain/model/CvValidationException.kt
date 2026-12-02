package community.flock.eco.workday.application.cv.domain.model

import community.flock.eco.workday.application.person.domain.model.Person
import java.util.UUID

/** Thrown when a CV form cannot be turned into a valid CV. */
sealed class CvValidationException(
    override val message: String,
) : RuntimeException(message)

class CvInvalidInputException(
    message: String,
) : CvValidationException(message)

class CvPersonNotFoundException(
    personId: UUID,
) : CvValidationException("Person $personId not found")

/** The CV cannot be saved or deleted as asked because of the other CVs of the person. */
open class CvConflictException(
    message: String,
) : CvValidationException(message)

class CvAlreadyExistsException(
    person: Person,
    name: String,
) : CvConflictException("${person.getFullName()} already has a CV named '$name'")

class CvBaseHasCopiesException(
    cv: Cv,
    action: String,
) : CvConflictException("'${cv.name}' is the base of other CVs; make one of those the base before $action")
