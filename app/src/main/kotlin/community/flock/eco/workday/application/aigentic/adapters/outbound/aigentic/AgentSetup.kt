package community.flock.eco.workday.application.aigentic.adapters.outbound.aigentic

import community.flock.aigentic.core.dsl.AgentConfig
import community.flock.aigentic.gemini.dsl.geminiModel
import community.flock.aigentic.gemini.model.GeminiModelIdentifier
import community.flock.aigentic.platform.dsl.platform
import community.flock.eco.workday.application.config.properties.InboxProperties
import java.time.LocalDate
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
