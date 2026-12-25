package community.flock.eco.workday.application.audit.adapters.outbound.json

import com.fasterxml.jackson.databind.JsonNode
import community.flock.eco.workday.application.audit.domain.model.AuditChange
import community.flock.eco.workday.application.audit.domain.model.AuditContent
import community.flock.eco.workday.application.audit.domain.model.AuditDescription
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

    override fun describe(content: AuditContent): AuditDescription {
        val item = AuditJson.parse(content.item)
        return AuditDescription(
            itemName =
                NAMES.firstNotNullOfOrNull { item.text(it) }
                    ?: item.fullName("")
                    ?: DESCRIPTIONS.firstNotNullOfOrNull { item.text(it) },
            personName = item.fullName("/person") ?: item.fullName("/assignment/person"),
            changes =
                content.changes
                    ?.let { AuditJson.parse(it).toList() }
                    .orEmpty()
                    .map { AuditChange(path = it.path("path").asText(), old = it.json("old"), new = it.json("new")) },
        )
    }

    /** A field that is null is as good as one that is not there. */
    private fun JsonNode.json(field: String): String? = get(field)?.takeUnless { it.isNull }?.let(AuditJson::write)

    private fun JsonNode.fullName(pointer: String): String? =
        listOfNotNull(text("$pointer/firstname"), text("$pointer/lastname")).joinToString(" ").ifBlank { null }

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

    private fun JsonNode.text(pointer: String): String? = at(pointer).takeIf { it.isValueNode && !it.isNull }?.asText()?.ifBlank { null }

    private companion object {
        /** Where the items have their name; one that has none is called by its description or by what it belongs to. */
        val NAMES = listOf("/name", "/title", "/label", "/role")
        val DESCRIPTIONS = listOf("/description", "/email", "/assignment/role", "/assignment/client/name")
    }
}
