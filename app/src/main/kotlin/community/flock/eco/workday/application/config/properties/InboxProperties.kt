package community.flock.eco.workday.application.config.properties

import org.springframework.boot.context.properties.ConfigurationProperties

/**
 * The agents of the aigentic slice. The prefix is still that of the inbox, the first agent, so
 * that the settings of the deployment keep working. Each agent publishes its runs to the
 * aigentic platform under its own name and secret, when it has them. The browser agent drives
 * the Google Chrome of the container image; [browserExecutable] can name another Chrome or
 * Chromium, such as for local development.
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
    val aigenticBrowserAgent: String = "",
    val aigenticBrowserSecret: String = "",
    val geminiApiKey: String = "",
    val browserExecutable: String = "",
) {
    override fun toString() =
        "InboxProperties(enabled=$enabled, mailbox=$mailbox, query=$query, maxMessages=$maxMessages, aigenticAgent=$aigenticAgent, " +
            "aigenticJobAgent=$aigenticJobAgent, aigenticBrowserAgent=$aigenticBrowserAgent, browserExecutable=$browserExecutable)"
}
