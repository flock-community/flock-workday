package community.flock.eco.workday.application.audit.adapters.outbound.json

import com.fasterxml.jackson.databind.JsonNode
import community.flock.eco.workday.application.audit.domain.model.AuditContent
import community.flock.eco.workday.application.audit.domain.ports.AuditContentPort
import org.springframework.stereotype.Component

/**
 * The domain objects as JSON, and the differences between two of them. The JSON is there to be
 * read, it is never turned back into a domain object, so a domain model is free to change.
 */
@Component
class AuditContentAdapter : AuditContentPort {
    override fun of(item: Any): AuditContent = item.toJson().let { content(it, changes = null) }

    override fun of(
        old: Any,
        new: Any,
    ): AuditContent {
        val before = old.toJson()
        val changes = AuditJson.differences(before, new.toJson())
        return content(before, changes = changes.takeIf { it.isNotEmpty() }?.toJson())
    }

    private fun content(
        item: JsonNode,
        changes: JsonNode?,
    ) = AuditContent(
        itemCode = item.text("/code") ?: item.text("/uuid"),
        // The item is about a person, about an assignment of a person, or it is the person
        personUuid = item.text("/person/uuid") ?: item.text("/assignment/person/uuid") ?: item.text("/uuid"),
        item = AuditJson.write(item),
        changes = changes?.let(AuditJson::write),
    )

    private fun Any.toJson(): JsonNode = AuditJson.read(this)

    private fun JsonNode.text(pointer: String): String? = at(pointer).takeIf { it.isValueNode && !it.isNull }?.asText()
}
