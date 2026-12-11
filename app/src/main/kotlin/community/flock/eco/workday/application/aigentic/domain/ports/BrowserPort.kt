package community.flock.eco.workday.application.aigentic.domain.ports

/** A browser, such as Chrome. */
interface BrowserPort {
    /**
     * Opens a browser for [block] and closes it afterwards. The browser does not leave [allowedHost]:
     * it does not go to a page of another host.
     */
    fun <T> session(
        allowedHost: String,
        block: (BrowserSessionPort) -> T,
    ): T
}
