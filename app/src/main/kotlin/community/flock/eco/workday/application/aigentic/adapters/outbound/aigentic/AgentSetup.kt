package community.flock.eco.workday.application.aigentic.adapters.outbound.aigentic

import community.flock.aigentic.core.dsl.AgentConfig
import community.flock.aigentic.gemini.dsl.geminiModel
import community.flock.aigentic.gemini.model.GeminiModelIdentifier
import community.flock.aigentic.platform.dsl.platform
import community.flock.eco.workday.application.config.properties.InboxProperties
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

/** Publishes the runs of the agent to the aigentic platform, when it has credentials of its own there. */
fun <I : Any, O : Any> AgentConfig<I, O>.publishRuns(
    platformName: String,
    platformSecret: String,
) {
    if (platformName.isNotBlank()) {
        platform {
            name(platformName)
            secret(platformSecret)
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
