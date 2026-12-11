package community.flock.eco.workday.application.password.domain.services

import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.password.adapters.outbound.crypto.AesGcmPasswordCipherAdapter
import community.flock.eco.workday.application.password.domain.model.PasswordAccessDeniedException
import community.flock.eco.workday.application.password.domain.model.PasswordActor
import community.flock.eco.workday.application.password.domain.model.PasswordAuditAction
import community.flock.eco.workday.application.password.domain.model.PasswordAuditEvent
import community.flock.eco.workday.application.password.domain.model.PasswordEntry
import community.flock.eco.workday.application.password.domain.model.PasswordEntryForm
import community.flock.eco.workday.application.password.domain.model.PasswordInvalidInputException
import community.flock.eco.workday.application.password.domain.model.PasswordOtpInvalidException
import community.flock.eco.workday.application.password.domain.model.PasswordSecret
import community.flock.eco.workday.application.password.domain.model.Totp
import community.flock.eco.workday.application.password.domain.ports.PasswordAuditPort
import community.flock.eco.workday.application.password.domain.ports.PasswordPersistencePort
import community.flock.eco.workday.application.password.domain.ports.PasswordTransactionPort
import community.flock.eco.workday.application.password.domain.ports.UserPort
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PasswordServiceTest {
    private val now = Instant.parse("2026-12-10T10:00:15Z")
    private val entries = InMemoryPasswords()
    private val trail = mutableListOf<PasswordAuditEvent>()
    private val audit =
        object : PasswordAuditPort {
            override fun record(event: PasswordAuditEvent) {
                trail.add(event)
            }

            override fun findLatestByEntryCode(entryCode: String) = trail.filter { it.entryCode == entryCode }.reversed()
        }
    private val transaction =
        object : PasswordTransactionPort {
            override fun <T> inTransaction(block: () -> T): T = block()
        }
    private val users =
        object : UserPort {
            override fun findNameByCode(code: String): String? = mapOf("bert" to "Bert Muppets", "ernie" to "Ernie Muppets")[code]
        }
    private val service =
        PasswordService(
            passwordRepository = entries,
            cipher = AesGcmPasswordCipherAdapter(ByteArray(32) { it.toByte() }),
            audit = audit,
            transaction = transaction,
            userPort = users,
            clock = Clock.fixed(now, ZoneOffset.UTC),
        )

    private val everything = Pageable(page = 0, size = 100, sort = null)
    private val bert = PasswordActor("bert")
    private val ernie = PasswordActor("ernie")
    private val admin = PasswordActor("pino", admin = true)

    private fun form(
        name: String = "GitHub",
        password: String = "hunter2",
        otp: String? = null,
        removeOtp: Boolean = false,
        notes: String? = null,
        shared: Boolean = false,
        url: String = "https://github.com/login",
        agents: Set<String>? = null,
    ) = PasswordEntryForm(
        name = name,
        url = url,
        username = "bert@sesam.straat",
        password = password,
        otp = otp,
        removeOtp = removeOtp,
        notes = notes,
        shared = shared,
        agents = agents,
    )

    @Test
    fun `stores the secrets encrypted and opens them for the owner`() {
        val created = service.create(bert, form(notes = "recovery: 1234-5678", otp = "JBSWY3DPEHPK3PXP"))

        val stored = entries.findByCode(created.code)!!
        assertEquals("bert", stored.ownerCode)
        assertEquals(now, stored.updatedAt)
        listOf(stored.password.value, stored.notes!!.value, stored.otp!!.value).forEach {
            assertFalse(it.contains("hunter2") || it.contains("recovery") || it.contains("JBSWY3DPEHPK3PXP"))
        }
        assertEquals(PasswordSecret("hunter2", "recovery: 1234-5678"), service.reveal(bert, created.code))
    }

    @Test
    fun `trims the readable fields and keeps the password as it was typed`() {
        val created =
            service.create(
                bert,
                PasswordEntryForm(name = "  GitHub ", url = "  ", username = " bert ", password = " hunter2 ", notes = "  "),
            )

        assertEquals("GitHub", created.name)
        assertNull(created.url)
        assertEquals("bert", created.username)
        assertEquals(PasswordSecret(" hunter2 ", null), service.reveal(bert, created.code))
    }

    @Test
    fun `refuses an entry without a name or a password, and one that is too long`() {
        assertThrows<PasswordInvalidInputException> { service.create(bert, form(name = "  ")) }
        assertThrows<PasswordInvalidInputException> { service.create(bert, form(password = "")) }
        assertThrows<PasswordInvalidInputException> { service.create(bert, form(name = "x".repeat(256))) }
        assertThrows<PasswordInvalidInputException> { service.create(bert, form(password = "x".repeat(1025))) }
        assertThrows<PasswordInvalidInputException> { service.create(bert, form(notes = "x".repeat(10_001))) }
        assertThrows<PasswordOtpInvalidException> { service.create(bert, form(otp = "not a key!")) }
    }

    @Test
    fun `a private entry does not exist for anyone else, not even an admin`() {
        val created = service.create(bert, form(otp = "JBSWY3DPEHPK3PXP"))

        listOf(ernie, admin).forEach { other ->
            assertNull(service.findByCode(other, created.code))
            assertNull(service.reveal(other, created.code))
            assertNull(service.otpCode(other, created.code))
            assertNull(service.update(other, created.code, form(password = "stolen")))
            assertFalse(service.deleteByCode(other, created.code))
            assertTrue(service.findAll(other, null, everything).content.isEmpty())
        }
        assertEquals("hunter2", service.reveal(bert, created.code)?.password)
    }

    @Test
    fun `a shared entry is there for everyone, with its secrets`() {
        val created = service.create(bert, form(shared = true))

        assertEquals(created.code, service.findByCode(ernie, created.code)?.code)
        assertEquals("hunter2", service.reveal(ernie, created.code)?.password)
        assertEquals(listOf(created.code), service.findAll(ernie, null, everything).content.map { it.code })
    }

    @Test
    fun `someone else can change a shared entry but it stays the owner's and shared`() {
        val created = service.create(bert, form(shared = true))

        val updated = service.update(ernie, created.code, form(name = "GitHub (team)", password = "new", shared = true))!!

        assertEquals("GitHub (team)", updated.name)
        assertEquals("bert", updated.ownerCode)
        assertEquals("new", service.reveal(bert, created.code)?.password)
        assertThrows<PasswordAccessDeniedException> { service.update(ernie, created.code, form(shared = false)) }
        assertTrue(service.findByCode(ernie, created.code)!!.shared)
    }

    @Test
    fun `the owner can stop sharing`() {
        val created = service.create(bert, form(shared = true))

        service.update(bert, created.code, form(shared = false))

        assertNull(service.findByCode(ernie, created.code))
    }

    @Test
    fun `a shared entry is deleted by its owner or an admin, not by anyone else`() {
        val first = service.create(bert, form(shared = true))
        val second = service.create(bert, form(shared = true))

        assertThrows<PasswordAccessDeniedException> { service.deleteByCode(ernie, first.code) }
        assertTrue(service.deleteByCode(admin, first.code))
        assertTrue(service.deleteByCode(bert, second.code))
        assertFalse(service.deleteByCode(bert, second.code))
        assertTrue(service.findAll(bert, null, everything).content.isEmpty())
    }

    @Test
    fun `gives the one-time password that is valid now`() {
        val created = service.create(bert, form(otp = "otpauth://totp/GitHub:bert?secret=JBSWY3DPEHPK3PXP&digits=8&period=60"))

        val otp = service.otpCode(bert, created.code)!!

        assertTrue(created.hasOtp)
        assertEquals(Totp("JBSWY3DPEHPK3PXP", digits = 8, period = 60).codeAt(now).code, otp.code)
        assertEquals(8, otp.code.length)
        assertEquals(45, otp.remainingSeconds)
    }

    @Test
    fun `an entry without two-factor authentication has no one-time password`() {
        val created = service.create(bert, form())

        assertFalse(created.hasOtp)
        assertNull(service.otpCode(bert, created.code))
    }

    @Test
    fun `changing an entry keeps the one-time passwords unless a new key is given or they are removed`() {
        val created = service.create(bert, form(otp = "JBSWY3DPEHPK3PXP"))
        val before = service.otpCode(bert, created.code)!!.code

        service.update(bert, created.code, form(password = "changed"))
        assertEquals(before, service.otpCode(bert, created.code)?.code)

        service.update(bert, created.code, form(otp = "GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ"))
        assertNotEquals(before, service.otpCode(bert, created.code)?.code)

        val removed = service.update(bert, created.code, form(removeOtp = true))!!
        assertFalse(removed.hasOtp)
        assertNull(service.otpCode(bert, created.code))
    }

    @Test
    fun `the audit trail says who created, changed, opened and deleted an entry`() {
        val created = service.create(bert, form(otp = "JBSWY3DPEHPK3PXP", shared = true))
        service.reveal(ernie, created.code)
        service.otpCode(ernie, created.code)
        service.update(ernie, created.code, form(password = "rotated", shared = true))

        val history = service.findAudit(bert, created.code)!!

        assertEquals(
            listOf(
                PasswordAuditAction.UPDATED to "Ernie Muppets",
                PasswordAuditAction.OTP_VIEWED to "Ernie Muppets",
                PasswordAuditAction.VIEWED to "Ernie Muppets",
                PasswordAuditAction.CREATED to "Bert Muppets",
            ),
            history.map { it.action to it.userName },
        )
        assertTrue(history.all { it.at == now && it.entryCode == created.code })

        service.deleteByCode(bert, created.code)
        assertEquals(PasswordAuditEvent(created.code, PasswordAuditAction.DELETED, "bert", now), trail.last())
        assertNull(service.findAudit(bert, created.code))
    }

    @Test
    fun `looking at an entry or a list is not in the audit trail, and what was refused neither`() {
        val created = service.create(bert, form())
        trail.clear()

        service.findByCode(bert, created.code)
        service.findAll(bert, null, everything)
        service.findAudit(bert, created.code)
        service.reveal(ernie, created.code)
        service.otpCode(bert, created.code)
        service.update(ernie, created.code, form())
        service.deleteByCode(ernie, created.code)

        assertTrue(trail.isEmpty())
        assertNull(service.findAudit(ernie, created.code))
    }

    @Test
    fun `a password that cannot be written down as opened is not given`() {
        val failing =
            PasswordService(
                passwordRepository = entries,
                cipher = AesGcmPasswordCipherAdapter(ByteArray(32) { it.toByte() }),
                audit =
                    object : PasswordAuditPort {
                        override fun record(event: PasswordAuditEvent) {
                            if (event.action == PasswordAuditAction.VIEWED) error("audit trail is down")
                        }

                        override fun findLatestByEntryCode(entryCode: String) = emptyList<PasswordAuditEvent>()
                    },
                transaction = transaction,
                userPort = users,
                clock = Clock.fixed(now, ZoneOffset.UTC),
            )
        val created = failing.create(bert, form())

        assertThrows<IllegalStateException> { failing.reveal(bert, created.code) }
    }

    /** The persistence port in memory; it filters like the database does. */
    @Test
    fun `gives an agent the login granted to it for the website it is on, and notes that in the audit trail`() {
        val created =
            service.create(
                bert,
                form(url = "stedin-vms.my.site.com/vms/login", otp = "JBSWY3DPEHPK3PXP", agents = setOf("stedin-vms")),
            )

        val login = service.loginForAgent("stedin-vms", "https://stedin-vms.my.site.com/vms/a1JQt00000Ft3uHMAR")!!

        assertEquals(created.code, login.entryCode)
        assertEquals("bert@sesam.straat", login.username)
        assertEquals("hunter2", login.password)
        assertEquals(service.otpCode(bert, created.code)!!.code, login.otp!!.code)
        assertFalse(login.toString().contains("hunter2"))
        assertEquals(
            PasswordAuditEvent(created.code, PasswordAuditAction.AGENT_USED, "bert", now, agent = "stedin-vms"),
            trail.first { it.action == PasswordAuditAction.AGENT_USED },
        )
    }

    @Test
    fun `gives an agent no login that was not granted to it, or that is for another website`() {
        service.create(bert, form(url = "https://stedin-vms.my.site.com/vms/login", agents = setOf("stedin-vms")))
        service.create(bert, form(url = "https://stedin-vms.my.site.com/vms/login"))

        assertNull(service.loginForAgent("assignment", "https://stedin-vms.my.site.com/vms/x"))
        assertNull(service.loginForAgent("stedin-vms", "https://stedin-vms.evil.example/vms/x"))
        assertNull(service.loginForAgent("stedin-vms", "not a link"))
        assertTrue(trail.none { it.action == PasswordAuditAction.AGENT_USED })
    }

    @Test
    fun `keeps the agents when a change leaves them out, and only the owner may change them`() {
        val created = service.create(bert, form(shared = true, agents = setOf("stedin-vms")))

        assertEquals(setOf("stedin-vms"), service.update(ernie, created.code, form(shared = true, password = "new"))!!.agents)
        assertEquals(setOf("stedin-vms"), service.update(ernie, created.code, form(shared = true, agents = setOf("stedin-vms")))!!.agents)
        assertThrows<PasswordAccessDeniedException> { service.update(ernie, created.code, form(shared = true, agents = emptySet())) }
        assertEquals(emptySet(), service.update(bert, created.code, form(shared = true, agents = emptySet()))!!.agents)
    }

    @Test
    fun `only grants agents by their key, and only for a password with a website`() {
        assertThrows<PasswordInvalidInputException> { service.create(bert, form(agents = setOf("Stedin VMS"))) }
        assertThrows<PasswordInvalidInputException> { service.create(bert, form(url = " ", agents = setOf("stedin-vms"))) }
        assertEquals(setOf("stedin-vms"), service.create(bert, form(agents = setOf(" stedin-vms "))).agents)
    }

    private class InMemoryPasswords : PasswordPersistencePort {
        private val entries = linkedMapOf<String, PasswordEntry>()

        override fun findAllVisibleTo(
            userCode: String,
            search: String?,
            pageable: Pageable,
        ): Page<PasswordEntry> =
            entries.values
                .filter { it.shared || it.ownerCode == userCode }
                .filter { search == null || it.name.contains(search, ignoreCase = true) }
                .let { Page(totalPages = 1, totalElements = it.size.toLong(), content = it) }

        override fun findByCode(code: String): PasswordEntry? = entries[code]

        override fun findAllGrantedTo(agent: String): List<PasswordEntry> = entries.values.filter { agent in it.agents }

        override fun save(entry: PasswordEntry): PasswordEntry =
            entry.copy(internalId = entry.internalId.takeIf { it != 0L } ?: (entries.size + 1L)).also { entries[it.code] = it }

        override fun deleteByCode(code: String) {
            entries.remove(code)
        }
    }
}
