package community.flock.eco.workday.application.password.domain.model

/**
 * A secret as it is stored: encrypted by the cipher port. The domain passes it around
 * without knowing what is in it; only the service asks the cipher to open it.
 */
@JvmInline
value class EncryptedValue(
    val value: String,
) {
    override fun toString(): String = "EncryptedValue(***)"
}
