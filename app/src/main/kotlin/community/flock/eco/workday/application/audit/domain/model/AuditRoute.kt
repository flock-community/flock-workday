package community.flock.eco.workday.application.audit.domain.model

/** The way a change came in. */
enum class AuditRoute {
    /** Someone in a browser, logged in or not. */
    WEBSITE,

    /** An AI client, through a tool of the MCP server. */
    MCP,

    /** A program that logs in with the API key of a user. */
    API_KEY,

    /** Another program that calls the API with an access token of flock-auth. */
    ACCESS_TOKEN,

    /** The application itself, such as for a scheduled task. */
    SYSTEM,

    /** Recorded before the routes were told apart. */
    UNKNOWN,
}
