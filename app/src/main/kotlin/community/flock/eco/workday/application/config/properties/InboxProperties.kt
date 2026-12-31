package community.flock.eco.workday.application.config.properties

import org.springframework.boot.context.properties.ConfigurationProperties

/**
 * The agents of the aigentic slice. The prefix is still that of the inbox, the first agent, so
 * that the settings of the deployment keep working. All agents publish their runs to the
 * aigentic platform as one agent there, [aigenticAgent] with [aigenticSecret], when they are set. The browser agent drives
 * the Chrome of the browser service, the container of the browser module, at [browserUrl]. Without it no website is read.
 */
@ConfigurationProperties(prefix = "flock.eco.workday.inbox")
data class InboxProperties(
    val enabled: Boolean = false,
    val mailbox: String = "",
    val query: String = "in:inbox newer_than:7d",
    val maxMessages: Long = 50,
    val syncToken: String = "",
    val serviceAccountKey: String = "",
    val aigenticAgent: String = "",
    val aigenticSecret: String = "",
    val geminiApiKey: String = "",
    val browserUrl: String = "",
) {
    override fun toString() =
        "InboxProperties(enabled=$enabled, mailbox=$mailbox, query=$query, maxMessages=$maxMessages, aigenticAgent=$aigenticAgent, " +
            "browserUrl=$browserUrl)"
}
