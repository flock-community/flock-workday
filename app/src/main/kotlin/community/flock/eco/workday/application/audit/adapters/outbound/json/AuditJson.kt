package community.flock.eco.workday.application.audit.adapters.outbound.json

import com.fasterxml.jackson.annotation.JsonAutoDetect.Visibility
import com.fasterxml.jackson.annotation.PropertyAccessor
import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.core.StreamWriteFeature
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.JsonSerializer
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.databind.SerializerProvider
import com.fasterxml.jackson.databind.cfg.JsonNodeFeature
import com.fasterxml.jackson.databind.introspect.Annotated
import com.fasterxml.jackson.databind.introspect.AnnotatedClass
import com.fasterxml.jackson.databind.introspect.JacksonAnnotationIntrospector
import com.fasterxml.jackson.databind.json.JsonMapper
import com.fasterxml.jackson.databind.module.SimpleModule
import com.fasterxml.jackson.databind.node.ArrayNode
import com.fasterxml.jackson.databind.node.ObjectNode
import com.fasterxml.jackson.databind.node.TextNode
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import community.flock.eco.workday.application.common.domain.model.AuditSecret
import java.security.MessageDigest

/**
 * The JSON of the audit trail, with a mapper of its own: it does not move with the settings of the
 * API. It holds what a domain object holds (its fields), not what it works out from that.
 */
internal object AuditJson {
    /** What the JSON shows instead of a secret. */
    const val REDACTED = "***"

    /** Only within this object: marks a secret, so that a change of it is noticed before its value is taken out. */
    private const val SECRET = "\$secret"

    /** What tells the elements of a list apart, the first one they all have. */
    private val ELEMENT_KEYS = listOf("itemId", "internalId", "id", "uuid", "code")

    private val mapper =
        JsonMapper
            .builder()
            .addModule(JavaTimeModule())
            .addModule(SimpleModule().addSerializer(ByteArray::class.java, FileSerializer))
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(JsonNodeFeature.STRIP_TRAILING_BIGDECIMAL_ZEROES)
            .enable(StreamWriteFeature.WRITE_BIGDECIMAL_AS_PLAIN)
            .annotationIntrospector(DomainIntrospector())
            .visibility(PropertyAccessor.ALL, Visibility.NONE)
            .visibility(PropertyAccessor.FIELD, Visibility.ANY)
            .build()

    /** [value] as JSON in which secrets are still marked; [write] takes them out. */
    fun read(value: Any): JsonNode = mapper.valueToTree(value)

    /** What [write] wrote. */
    fun parse(json: String): JsonNode = mapper.readTree(json)

    fun write(json: JsonNode): String = mapper.writeValueAsString(json.redacted())

    /** What is different in [new], field by field. */
    fun differences(
        old: JsonNode,
        new: JsonNode,
    ): List<AuditDifference> = differences("", old, new)

    private fun differences(
        path: String,
        old: JsonNode?,
        new: JsonNode?,
    ): List<AuditDifference> {
        if (same(old, new)) return emptyList()
        if (old is ObjectNode && new is ObjectNode && !old.has(SECRET)) {
            return (old.fieldNames().asSequence() + new.fieldNames().asSequence())
                .distinct()
                .flatMap { differences(if (path.isEmpty()) it else "$path.$it", old.get(it), new.get(it)) }
                .toList()
        }
        if (old is ArrayNode && new is ArrayNode) {
            val before = old.elementsByKey()
            val after = new.elementsByKey()
            // Without a key for every element, or in another order, the list is shown as a whole
            if (before != null && after != null &&
                (before.keys intersect after.keys).toList() == (after.keys intersect before.keys).toList()
            ) {
                return (before.keys + after.keys).flatMap { differences("$path[$it]", before[it], after[it]) }
            }
        }
        return listOf(AuditDifference(path, old, new))
    }

    /** Equal in value: the database gives an amount back with its two decimals, so 0 and 0.00 are the same. */
    private fun same(
        old: JsonNode?,
        new: JsonNode?,
    ): Boolean {
        if (old == null || new == null) return (old == null || old.isNull) && (new == null || new.isNull)
        return old.equals({ a, b ->
            when {
                a == b -> 0
                a.isNumber && b.isNumber -> a.decimalValue().compareTo(b.decimalValue())
                else -> 1
            }
        }, new)
    }

    private fun ArrayNode.elementsByKey(): Map<String, JsonNode>? {
        if (isEmpty) return emptyMap()
        val key = ELEMENT_KEYS.firstOrNull { key -> all { it.path(key).isValueNode && !it.path(key).isNull } } ?: return null
        return associateBy { it.path(key).asText() }.takeIf { it.size == size() }
    }

    private fun JsonNode.redacted(): JsonNode =
        when {
            this is ObjectNode && has(SECRET) -> TextNode(REDACTED)
            this is ObjectNode ->
                mapper.createObjectNode().also { copy ->
                    properties().forEach { (name, value) -> copy.set<JsonNode>(name, value.redacted()) }
                }
            this is ArrayNode -> mapper.createArrayNode().also { copy -> forEach { copy.add(it.redacted()) } }
            else -> this
        }

    private class DomainIntrospector : JacksonAnnotationIntrospector() {
        override fun findSerializer(annotated: Annotated): Any? =
            when {
                annotated.hasAnnotation(AuditSecret::class.java) -> SecretSerializer
                annotated is AnnotatedClass && annotated.rawType.isKotlinObject() -> NameSerializer
                else -> super.findSerializer(annotated)
            }

        // An empty list is an object of Kotlin too, but is written as the list it is
        private fun Class<*>.isKotlinObject() =
            declaredFields.any { it.name == "INSTANCE" && it.type == this } &&
                !Iterable::class.java.isAssignableFrom(this) &&
                !Map::class.java.isAssignableFrom(this)
    }

    /** An object, such as a status, holds nothing: it is its name. */
    private object NameSerializer : JsonSerializer<Any>() {
        override fun serialize(
            value: Any,
            generator: JsonGenerator,
            provider: SerializerProvider,
        ) = generator.writeString(value.javaClass.simpleName)
    }

    private object SecretSerializer : JsonSerializer<Any>() {
        override fun serialize(
            value: Any,
            generator: JsonGenerator,
            provider: SerializerProvider,
        ) {
            generator.writeStartObject()
            generator.writeStringField(SECRET, value.toString())
            generator.writeEndObject()
        }
    }

    /** Which file it is, not what is in it. */
    private object FileSerializer : JsonSerializer<ByteArray>() {
        override fun serialize(
            value: ByteArray,
            generator: JsonGenerator,
            provider: SerializerProvider,
        ) {
            generator.writeStartObject()
            generator.writeNumberField("size", value.size)
            generator.writeStringField("sha256", MessageDigest.getInstance("SHA-256").digest(value).joinToString("") { "%02x".format(it) })
            generator.writeEndObject()
        }
    }
}
