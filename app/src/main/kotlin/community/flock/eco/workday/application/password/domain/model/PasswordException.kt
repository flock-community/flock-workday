package community.flock.eco.workday.application.password.domain.model

/** Thrown when a password form cannot be turned into a valid password entry. */
sealed class PasswordValidationException(
    override val message: String,
) : RuntimeException(message)

class PasswordInvalidInputException(
    message: String,
) : PasswordValidationException(message)

class PasswordOtpInvalidException(
    message: String,
) : PasswordValidationException(message)

/** Thrown when someone may see a password entry, but not do what they ask with it. */
class PasswordAccessDeniedException(
    override val message: String,
) : RuntimeException(message)

/** Thrown when the secrets cannot be opened or stored, because the encryption key is missing or not the one they were stored with. */
class PasswordVaultUnavailableException(
    override val message: String,
) : RuntimeException(message)
