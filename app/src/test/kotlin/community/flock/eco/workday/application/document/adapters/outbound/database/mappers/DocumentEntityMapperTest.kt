package community.flock.eco.workday.application.document.adapters.outbound.database.mappers

import community.flock.eco.workday.application.common.domain.model.Document
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.util.UUID

class DocumentEntityMapperTest {
    @Test
    fun `maps a document to its entity and back`() {
        val document = Document(name = "receipt.jpg", file = UUID.randomUUID())

        val entity = document.toEntity()

        assertEquals(document.name, entity.name)
        assertEquals(document.file, entity.file)
        assertEquals(document, entity.toDomain())
    }
}
