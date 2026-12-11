package community.flock.eco.workday.application.aigentic.domain.ports

/** Opens a public web page in a browser, so that what scripts render is there as well. */
fun interface WebPagePort {
    /** The text of the page at [url]; throws a WebReadException when it cannot be read. */
    fun read(url: String): String
}
