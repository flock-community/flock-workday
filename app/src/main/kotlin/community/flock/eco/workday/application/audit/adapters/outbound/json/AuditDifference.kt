package community.flock.eco.workday.application.audit.adapters.outbound.json

import com.fasterxml.jackson.databind.JsonNode

/** At [path], such as `person.lastname` or `experiences[<id>].role`, [old] became [new]; null is nothing there. */
data class AuditDifference(
    val path: String,
    val old: JsonNode?,
    val new: JsonNode?,
)
