package community.flock.eco.workday.application.aigentic.domain.model

/** Reads a link of an email for an agent: what the page says, or why it could not be read. */
fun interface LinkReader {
    fun read(url: String): String
}
