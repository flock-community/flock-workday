package community.flock.eco.workday.application.audit.adapters.outbound.json

import community.flock.eco.workday.application.audit.domain.model.AuditChange
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.common.domain.model.AuditSecret
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AuditContentAdapterTest {
    private data class Part(
        val id: Int,
        val name: String,
    )

    private data class Owner(
        val uuid: String,
        val name: String,
    )

    private data class Item(
        val code: String = "code-1",
        val name: String? = "Name",
        val amount: BigDecimal = BigDecimal("10"),
        val day: LocalDate = LocalDate.of(2026, 1, 2),
        val tags: List<String> = emptyList(),
        val parts: List<Part> = emptyList(),
        val person: Owner = Owner("uuid-1", "Ann"),
        @AuditSecret val secret: String? = null,
        val file: ByteArray? = null,
        val status: ApprovalStatus = ApprovalStatus.REQUESTED,
    ) {
        @Suppress("unused")
        val workedOut: String get() = error("Only what the object holds is stored, not what it works out")
    }

    private val adapter = AuditContentAdapter()

    private fun changes(
        old: Item,
        new: Item,
    ) = adapter.of(old, new).changes

    @Test
    fun `the item is stored in full, with its code and its person`() {
        val content = adapter.of(null, Item(parts = listOf(Part(1, "a"))))

        assertEquals(
            """{"code":"code-1","name":"Name","amount":10,"day":"2026-01-02","tags":[],"parts":[{"id":1,"name":"a"}],""" +
                """"person":{"uuid":"uuid-1","name":"Ann"},"secret":null,"file":null,"status":"REQUESTED"}""",
            content.new,
        )
        assertNull(content.old)
        assertEquals("code-1", content.itemCode)
        assertEquals("uuid-1", content.personUuid)
        assertNull(content.changes)
    }

    @Test
    fun `an update holds the old and the new item and what became different`() {
        val content = adapter.of(Item(), Item(name = null, person = Owner("uuid-1", "Bea")))

        assertEquals(adapter.of(Item(), null).old, content.old)
        assertEquals(adapter.of(null, Item(name = null, person = Owner("uuid-1", "Bea"))).new, content.new)
        assertEquals(
            """[{"path":"name","old":"Name","new":null},{"path":"person.name","old":"Ann","new":"Bea"}]""",
            content.changes,
        )
    }

    @Test
    fun `an approval is a change`() {
        assertEquals(
            """[{"path":"status","old":"REQUESTED","new":"APPROVED"}]""",
            changes(Item(), Item(status = ApprovalStatus.APPROVED)),
        )
    }

    @Test
    fun `an amount is the same with and without its decimals`() {
        assertNull(changes(Item(amount = BigDecimal("0")), Item(amount = BigDecimal("0.00"))))
    }

    @Test
    fun `the elements of a list are compared by their id`() {
        val old = Item(parts = listOf(Part(1, "a"), Part(2, "b")))

        assertEquals(
            """[{"path":"parts[1]","old":{"id":1,"name":"a"},"new":null},{"path":"parts[2].name","old":"b","new":"c"},""" +
                """{"path":"parts[3]","old":null,"new":{"id":3,"name":"d"}}]""",
            changes(old, old.copy(parts = listOf(Part(2, "c"), Part(3, "d")))),
        )
    }

    @Test
    fun `a list in another order, or without ids, is shown as a whole`() {
        assertEquals(
            """[{"path":"parts","old":[{"id":1,"name":"a"},{"id":2,"name":"b"}],"new":[{"id":2,"name":"b"},{"id":1,"name":"a"}]}]""",
            changes(Item(parts = listOf(Part(1, "a"), Part(2, "b"))), Item(parts = listOf(Part(2, "b"), Part(1, "a")))),
        )
        assertEquals("""[{"path":"tags","old":["x"],"new":["x","y"]}]""", changes(Item(tags = listOf("x")), Item(tags = listOf("x", "y"))))
    }

    @Test
    fun `of a secret only that it changed is stored`() {
        val content = adapter.of(Item(secret = "one"), Item(secret = "two"))

        assertEquals("""[{"path":"secret","old":"***","new":"***"}]""", content.changes)
        listOf(content.old, content.new).forEach {
            assertEquals("***", Regex(""""secret":"(.*?)"""").find(it!!)?.groupValues?.get(1))
        }
        assertEquals("""[{"path":"secret","old":null,"new":"***"}]""", changes(Item(), Item(secret = "one")))
        assertNull(changes(Item(secret = "one"), Item(secret = "one")))
    }

    @Test
    fun `of a file is stored which one it is, not what is in it`() {
        assertEquals(
            """[{"path":"file.sha256","old":"4bf5122f344554c53bde2ebb8cd2b7e3d1600ad631c385a5d7cce23c7785459a",""" +
                """"new":"dbc1b4c900ffe48d575b5da5c638040125f65db0fe3e24494b76ea986457d986"}]""",
            changes(Item(file = byteArrayOf(1)), Item(file = byteArrayOf(2))),
        )
    }

    @Test
    fun `an item is called by its name, or else by its role or its person`() {
        fun name(item: Any) = adapter.describe(adapter.of(null, item)).itemName

        assertEquals("Name", name(Item()))
        assertEquals("Ann Bee", name(mapOf("firstname" to "Ann", "lastname" to "Bee")))
        assertEquals("Developer", name(mapOf("role" to "Developer", "description" to "Something else")))
        assertEquals("Acme", name(mapOf("assignment" to mapOf("client" to mapOf("name" to "Acme")))))
        assertNull(name(mapOf("hours" to 8)))
    }

    @Test
    fun `a line is described with its person and its changes`() {
        val description =
            adapter.describe(
                adapter.of(
                    mapOf("person" to mapOf("firstname" to "Ann", "lastname" to "Bee"), "hours" to 8, "note" to null),
                    mapOf("person" to mapOf("firstname" to "Ann", "lastname" to "Bee"), "hours" to 4, "note" to "Ill"),
                ),
            )

        assertEquals("Ann Bee", description.personName)
        assertEquals(listOf(AuditChange("hours", "8", "4"), AuditChange("note", null, "\"Ill\"")), description.changes)
    }
}
