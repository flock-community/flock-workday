package community.flock.eco.workday.application.config.properties

import org.springframework.boot.context.properties.ConfigurationProperties

/**
 * The agents of the aigentic slice. The prefix is still that of the inbox, the first agent, so
 * that the settings of the deployment keep working. Each agent publishes its runs to the
 * aigentic platform under its own name and secret, when it has them. The browser service
 * (browserless) opens web pages for the agents: [browserUrl], with [browserToken] when it has
 * one and a Google ID token when it runs on Cloud Run behind IAM ([browserGoogleAuth]).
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
    val aigenticJobAgent: String = "",
    val aigenticJobSecret: String = "",
    val aigenticStedinAgent: String = "",
    val aigenticStedinSecret: String = "",
    val geminiApiKey: String = "",
    val browserUrl: String = "",
    val browserToken: String = "",
    val browserGoogleAuth: Boolean = false,
) {
    override fun toString() =
        "InboxProperties(enabled=$enabled, mailbox=$mailbox, query=$query, maxMessages=$maxMessages, aigenticAgent=$aigenticAgent, " +
            "aigenticJobAgent=$aigenticJobAgent, aigenticStedinAgent=$aigenticStedinAgent, browserUrl=$browserUrl, " +
            "browserGoogleAuth=$browserGoogleAuth)"
}
