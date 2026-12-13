package community.flock.eco.workday.application.aigentic.adapters.outbound.aigentic

import community.flock.aigentic.core.dsl.AgentConfig
import community.flock.aigentic.gemini.dsl.geminiModel
import community.flock.aigentic.gemini.model.GeminiModelIdentifier
import community.flock.aigentic.platform.dsl.platform
import community.flock.eco.workday.application.config.properties.InboxProperties
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeParseException

/** The model the agents of the aigentic slice run on. */
fun <I : Any, O : Any> AgentConfig<I, O>.flockGemini(properties: InboxProperties) =
    geminiModel {
        apiKey(properties.geminiApiKey.also { check(it.isNotBlank()) { "flock.eco.workday.inbox.gemini-api-key is not set" } })
        modelIdentifier(GeminiModelIdentifier.Gemini3_5Flash)
    }

/**
 * The name and secret an agent publishes its runs to the aigentic platform with. Every agent is an
 * agent of its own on the platform, with a secret of its own: [setting] is the start of the names of
 * its settings, such as aigentic-job for aigentic-job-agent and aigentic-job-secret.
 */
data class PlatformAgent(
    val description: String,
    val setting: String,
    val name: String,
    val secret: String,
) {
    val publishes: Boolean get() = name.isNotBlank() && secret.isNotBlank()

    /** Tells in the log whether the runs of the agent are published, so that a missing setting is noticed. */
    fun logPublishing() {
        val properties = "flock.eco.workday.inbox.$setting-agent and flock.eco.workday.inbox.$setting-secret"
        when {
            publishes -> logger.info("The $description publishes its runs to the aigentic platform as agent '$name'")
            name.isBlank() && secret.isBlank() ->
                logger.warn("The $description does not publish its runs to the aigentic platform: $properties are not set")
            else ->
                logger.warn(
                    "The $description does not publish its runs to the aigentic platform: " +
                        "${if (name.isBlank()) "$setting-agent" else "$setting-secret"} is not set ($properties)",
                )
        }
    }

    private companion object {
        val logger: Logger = LoggerFactory.getLogger(PlatformAgent::class.java)
    }
}

/** Publishes the runs of the agent to the aigentic platform, when it has a name and a secret of its own there. */
fun <I : Any, O : Any> AgentConfig<I, O>.publishRuns(agent: PlatformAgent) {
    if (agent.publishes) {
        platform {
            name(agent.name)
            secret(agent.secret)
        }
    }
}

/** A date an agent gave as yyyy-MM-dd; null when it gave none or something else. */
fun String?.toLocalDateOrNull(): LocalDate? =
    this?.let {
        try {
            LocalDate.parse(it.trim())
        } catch (_: DateTimeParseException) {
            null
        }
    }

/** The zone of the times in the emails and pages the agents read. */
val DUTCH_TIME: ZoneId = ZoneId.of("Europe/Amsterdam")

/**
 * A deadline an agent gave in Dutch time: as yyyy-MM-ddTHH:mm, or as yyyy-MM-dd when the request gives
 * no time, which is then the end of that day. Null when it gave none or something else.
 */
fun String?.toDeadlineOrNull(): Instant? {
    val text = this?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val local =
        runCatching { LocalDateTime.parse(text) }.getOrNull()
            ?: text.toLocalDateOrNull()?.atTime(LocalTime.of(23, 59))
            ?: return null
    return local.atZone(DUTCH_TIME).toInstant()
}
