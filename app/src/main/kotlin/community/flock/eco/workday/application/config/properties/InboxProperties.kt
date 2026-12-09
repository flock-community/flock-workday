package community.flock.eco.workday.application.config.properties

import org.springframework.boot.context.properties.ConfigurationProperties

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
) {
    override fun toString() =
        "InboxProperties(enabled=$enabled, mailbox=$mailbox, query=$query, maxMessages=$maxMessages, aigenticAgent=$aigenticAgent)"
}
