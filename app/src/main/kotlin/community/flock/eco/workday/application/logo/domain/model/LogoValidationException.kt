package community.flock.eco.workday.application.logo.domain.model

sealed class LogoValidationException(
    override val message: String,
) : RuntimeException(message)

class LogoInvalidInputException(
    message: String,
) : LogoValidationException(message)

class LogoNameInUseException(
    name: String,
) : LogoValidationException("There already is a logo named '$name'")
