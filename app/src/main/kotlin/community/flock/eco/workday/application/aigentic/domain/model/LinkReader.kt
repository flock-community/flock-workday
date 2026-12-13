package community.flock.eco.workday.application.aigentic.domain.model

/** Reads the links of one email for an agent. */
interface LinkReader {
    /** What the page at [url] says, or why it could not be read. [caller] is the run of the agent that asks. */
    fun read(
        url: String,
        caller: AgentTrace,
    ): String

    /** The pages kept word for word while reading the links, in the order they were kept. */
    val keptPages: List<KeptPage>
}
