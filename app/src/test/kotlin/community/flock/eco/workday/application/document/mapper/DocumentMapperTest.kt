package community.flock.eco.workday.application.document.mapper

import community.flock.eco.workday.application.common.domain.Document
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.util.UUID

class DocumentMapperTest {
    @Test
    fun `maps a document to its entity and back`() {
        val document = Document(name = "receipt.jpg", file = UUID.randomUUID())

        val entity = document.toEntity()

        assertEquals(document.name, entity.name)
        assertEquals(document.file, entity.file)
        assertEquals(document, entity.toDomain())
    }
}
