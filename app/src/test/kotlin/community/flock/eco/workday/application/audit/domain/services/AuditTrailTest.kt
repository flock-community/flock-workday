package community.flock.eco.workday.application.audit.domain.services

import community.flock.eco.workday.WorkdayIntegrationTest
import community.flock.eco.workday.application.audit.adapters.outbound.database.AuditLogRepository
import community.flock.eco.workday.application.audit.adapters.outbound.database.model.AuditLog
import community.flock.eco.workday.application.client.adapters.outbound.database.ClientPersistenceAdapter
import community.flock.eco.workday.application.client.domain.model.ClientForm
import community.flock.eco.workday.application.client.domain.ports.AuditPort
import community.flock.eco.workday.application.client.domain.services.ClientService
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.contract.domain.model.ManagementContractForm
import community.flock.eco.workday.application.contract.domain.services.ContractService
import community.flock.eco.workday.application.cv.domain.model.CvForm
import community.flock.eco.workday.application.cv.domain.model.CvLanguage
import community.flock.eco.workday.application.cv.domain.services.CvService
import community.flock.eco.workday.application.event.adapters.outbound.person.EventPersonAdapter
import community.flock.eco.workday.application.event.domain.model.EventRatingForm
import community.flock.eco.workday.application.event.domain.services.EventRatingService
import community.flock.eco.workday.application.event.domain.services.EventService
import community.flock.eco.workday.application.expense.domain.model.CostExpense
import community.flock.eco.workday.application.expense.domain.model.TravelExpense
import community.flock.eco.workday.application.expense.domain.services.CostExpenseService
import community.flock.eco.workday.application.expense.domain.services.ExpenseService
import community.flock.eco.workday.application.expense.domain.services.TravelExpenseService
import community.flock.eco.workday.application.person.domain.services.PersonService
import community.flock.eco.workday.application.project.domain.model.ProjectForm
import community.flock.eco.workday.application.project.domain.services.ProjectService
import community.flock.eco.workday.application.user.domain.model.UserAccountPasswordForm
import community.flock.eco.workday.application.user.domain.model.UserForm
import community.flock.eco.workday.application.user.domain.model.UserGroupForm
import community.flock.eco.workday.application.user.domain.services.UserAccountService
import community.flock.eco.workday.application.user.domain.services.UserGroupService
import community.flock.eco.workday.application.user.domain.services.UserService
import community.flock.eco.workday.helpers.CreateHelper
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.security.authentication.TestingAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.transaction.IllegalTransactionStateException
import org.springframework.web.context.request.RequestContextHolder
import org.springframework.web.context.request.ServletRequestAttributes
import java.time.LocalDate
import java.util.UUID
import java.util.concurrent.CompletableFuture
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AuditTrailTest(
    @Autowired private val auditLogRepository: AuditLogRepository,
    @Autowired private val auditService: AuditService,
    @Autowired private val contractService: ContractService,
    @Autowired private val clientService: ClientService,
    @Autowired private val clientPersistenceAdapter: ClientPersistenceAdapter,
    @Autowired private val transactionPort: TransactionPort,
    @Autowired private val cvService: CvService,
    @Autowired private val eventService: EventService,
    @Autowired private val eventPersonAdapter: EventPersonAdapter,
    @Autowired private val eventRatingService: EventRatingService,
    @Autowired private val expenseService: ExpenseService,
    @Autowired private val costExpenseService: CostExpenseService,
    @Autowired private val travelExpenseService: TravelExpenseService,
    @Autowired private val projectService: ProjectService,
    @Autowired private val personService: PersonService,
    @Autowired private val userService: UserService,
    @Autowired private val userGroupService: UserGroupService,
    @Autowired private val userAccountService: UserAccountService,
    @Autowired private val createHelper: CreateHelper,
) : WorkdayIntegrationTest() {
    @AfterEach
    fun logOut() {
        SecurityContextHolder.clearContext()
        RequestContextHolder.resetRequestAttributes()
    }

    private fun lines(type: String): List<AuditLog> = auditLogRepository.findAll().filter { it.itemType == type }.sortedBy { it.id }

    @Test
    fun `a contract leaves a line when it is created, updated and deleted`() {
        val person = createHelper.createPersonEntity()
        val user = userService.create(UserForm(name = "Ann Admin", email = "ann@example.com"))
        SecurityContextHolder.getContext().authentication = TestingAuthenticationToken(user.code, null, "ANY")
        val form = ManagementContractForm(person.uuid, monthlyFee = 1000.0, from = LocalDate.of(2026, 1, 1), to = null)

        val contract = contractService.create(form)
        contractService.update(contract.code, form.copy(monthlyFee = 1250.0))
        contractService.update(contract.code, form.copy(monthlyFee = 1250.0))
        contractService.deleteByCode(contract.code)

        val (created, updated, deleted) =
            lines(
                "CONTRACT_MANAGEMENT",
            ).also { assertEquals(3, it.size, "An update without a change has no line") }
        assertEquals(listOf("CREATED", "UPDATED", "DELETED"), listOf(created, updated, deleted).map { it.action })
        listOf(created, updated, deleted).forEach {
            assertEquals(contract.internalId.toString(), it.itemId)
            assertEquals(contract.code, it.itemCode)
            assertEquals(person.uuid.toString(), it.personUuid)
            assertEquals(user.code, it.actorCode)
            assertEquals("Ann Admin", it.actorName)
            assertEquals("SYSTEM", it.route)
        }
        assertNull(created.oldItem)
        assertContains(created.newItem!!, """"monthlyFee":1000.0""")
        assertNull(created.changes)
        assertContains(updated.oldItem!!, """"monthlyFee":1000.0""")
        assertContains(updated.newItem!!, """"monthlyFee":1250.0""")
        assertEquals("""[{"path":"monthlyFee","old":1000.0,"new":1250.0}]""", updated.changes)
        assertContains(deleted.oldItem!!, """"monthlyFee":1250.0""")
        assertNull(deleted.newItem)
        assertNull(deleted.changes)
    }

    @Test
    fun `a change is undone when it cannot be recorded`() {
        val client = clientService.create(ClientForm("Before"))
        val failing =
            ClientService(
                clientRepository = clientPersistenceAdapter,
                audit = AuditPort { _, _ -> error("The audit trail is down") },
                transaction = transactionPort,
            )

        assertThrows<IllegalStateException> { failing.create(ClientForm("New")) }
        assertThrows<IllegalStateException> { failing.update(client.code, ClientForm("After")) }
        assertThrows<IllegalStateException> { failing.delete(client.code) }

        assertEquals(listOf(client), clientService.findAll())
    }

    @Test
    fun `nothing is recorded of a change that is undone`() {
        assertThrows<IllegalStateException> {
            transactionPort.inTransaction {
                clientService.create(ClientForm("New"))
                error("Something else went wrong")
            }
        }

        assertEquals(emptyList(), clientService.findAll())
        assertEquals(emptyList(), lines("CLIENT"))
    }

    @Test
    fun `of changes at the same time, each starts from what the one before it left`() {
        val client = clientService.create(ClientForm("Name"))

        (1..2)
            .map { thread ->
                CompletableFuture.runAsync { repeat(10) { clientService.update(client.code, ClientForm("$thread-$it")) } }
            }.forEach { it.join() }

        val names =
            lines("CLIENT")
                .filter {
                    it.action == "UPDATED"
                }.map { Regex(""""old":"(.*)","new":"(.*)"""").find(it.changes!!)!!.destructured }
        assertEquals(20, names.size)
        // The ids follow the order in which the changes got the lock
        assertEquals(listOf("Name") + names.dropLast(1).map { (_, new) -> new }, names.map { (old, _) -> old })
        assertEquals(clientService.findByCode(client.code)?.name, names.last().component2())
    }

    @Test
    fun `a line cannot be added apart from its change`() {
        assertThrows<IllegalTransactionStateException> { auditService.record("CLIENT", "1", null, "client") }
    }

    @Test
    fun `without a user the actor is empty, and one request has one id`() {
        clientService.create(ClientForm("Outside a request"))
        RequestContextHolder.setRequestAttributes(ServletRequestAttributes(MockHttpServletRequest()))
        clientService.create(ClientForm("One"))
        clientService.create(ClientForm("Two"))

        val (outside, one, two) = lines("CLIENT")
        assertNull(one.actorCode)
        assertEquals(one.requestId, two.requestId)
        assertNotEquals(outside.requestId, one.requestId)
    }

    @Test
    fun `the CVs that go along with a person have lines of their own`() {
        val person = createHelper.createPerson()
        val base = cvService.create(CvForm(personId = person.uuid, name = "Base", language = CvLanguage.NL))
        val copy = cvService.create(CvForm(personId = person.uuid, name = "Copy", language = CvLanguage.NL, basedOn = base.code))

        personService.deleteByUuid(person.uuid)

        assertNull(personService.findByUuid(person.uuid))
        assertNull(cvService.findByCode(base.code))
        assertEquals(listOf(copy.code, base.code), lines("CV").filter { it.action == "DELETED" }.map { it.itemCode })
        assertEquals(listOf("CREATED", "DELETED"), lines("PERSON").map { it.action })
    }

    @Test
    fun `a project leaves a line when it is created, updated and deleted`() {
        val project = projectService.create(ProjectForm("Before"))
        projectService.update(project.code, ProjectForm("After"))
        projectService.deleteByCode(project.code)

        assertEquals(listOf("CREATED", "UPDATED", "DELETED"), lines("PROJECT").map { it.action })
        assertEquals("""[{"path":"name","old":"Before","new":"After"}]""", lines("PROJECT")[1].changes)
    }

    @Test
    fun `the approval of an expense is recorded`() {
        val person = expenseService.findPerson(createHelper.createPerson().uuid)!!
        val day = LocalDate.of(2026, 3, 4)
        val cost: CostExpense<ApprovalStatus> =
            CostExpense(UUID.randomUUID(), day, "Book", person, ApprovalStatus.REQUESTED, amount = 25.0, files = emptyList())
        val travel: TravelExpense<ApprovalStatus> =
            TravelExpense(UUID.randomUUID(), day, "Train", person, ApprovalStatus.REQUESTED, distance = 10.0, allowance = 0.23)

        costExpenseService.create(cost)
        costExpenseService.update(cost.id, cost.copy(status = ApprovalStatus.APPROVED), isUpdatedByOwner = true)
        travelExpenseService.create(travel)
        travelExpenseService.update(travel.id, travel.copy(status = ApprovalStatus.APPROVED), isUpdatedByOwner = true)
        expenseService.deleteById(travel.id)

        val approved = """[{"path":"status","old":"REQUESTED","new":"APPROVED"}]"""
        assertEquals(listOf(null, approved), lines("EXPENSE_COST").map { it.changes })
        assertEquals(listOf(null, approved, null), lines("EXPENSE_TRAVEL").map { it.changes })
        assertEquals("DELETED", lines("EXPENSE_TRAVEL").last().action)
    }

    @Test
    fun `the ratings that go along with an event have lines of their own`() {
        val person = createHelper.createPerson()
        val day = LocalDate.of(2026, 3, 4)
        val event = createHelper.createEvent(day, day, persons = listOf(person.uuid))
        eventRatingService.create(EventRatingForm(person.uuid, event.code, rating = 3))
        eventRatingService.create(EventRatingForm(person.uuid, event.code, rating = 5))

        eventService.deleteByCode(event.code)

        assertEquals(
            listOf("CREATED" to null, "UPDATED" to """[{"path":"rating","old":3,"new":5}]""", "DELETED" to null),
            lines("EVENT_RATING").map { it.action to it.changes },
        )
        assertEquals("DELETED", lines("EVENT").last().action)
    }

    @Test
    fun `a sign-up is a change of the event`() {
        val person = createHelper.createPerson()
        val day = LocalDate.of(2026, 3, 4)
        val event = createHelper.createEvent(day, day, persons = emptyList())

        eventService.subscribeToEvent(event.code, eventPersonAdapter.findByUuid(person.uuid)!!)

        val line = lines("EVENT").last()
        assertEquals("UPDATED", line.action)
        assertContains(line.changes!!, """"path":"eventDays[""")
        assertContains(line.changes!!, person.uuid.toString())
    }

    @Test
    fun `a new password is recorded, but neither the old nor the new one`() {
        val account = userAccountService.createUserAccountPassword(UserAccountPasswordForm(email = "bob@example.com", password = "first"))
        val secret = account.account.secret!!
        val resetCode = userAccountService.generateResetCodeForUserCode(account.user.code)
        userAccountService.resetPasswordWithResetCode(resetCode, "second")
        val key = userAccountService.generateKeyForUserCode(account.user.code, "script")!!
        userService.delete(account.user.code)

        val lines = auditLogRepository.findAll()
        assertEquals(listOf("CREATED", "UPDATED", "UPDATED", "DELETED"), lines("USER_ACCOUNT_PASSWORD").map { it.action })
        assertContains(lines("USER_ACCOUNT_PASSWORD")[1].changes!!, """{"path":"resetCode","old":null,"new":"***"}""")
        assertEquals(listOf("CREATED", "DELETED"), lines("USER_ACCOUNT_KEY").map { it.action })
        assertEquals(listOf("CREATED", "DELETED"), lines("USER").map { it.action })
        lines.forEach { line ->
            val stored = "${line.oldItem}${line.newItem}${line.changes}"
            listOf(secret, resetCode, key.plainKey, "\$2a\$").forEach { assertFalse(stored.contains(it), "$it is in $stored") }
        }
    }

    @Test
    fun `a user who is deleted leaves the groups`() {
        val user = userService.create(UserForm(name = "Bob", email = "bob@example.com"))
        val group = userGroupService.create(UserGroupForm(name = "Group", users = setOf(user.code)))

        userService.delete(user.code)

        val line = lines("USER_GROUP").last()
        assertEquals(group.code, line.itemCode)
        assertEquals("UPDATED", line.action)
        assertContains(line.changes!!, "bob@example.com")
        assertTrue(transactionPort.inTransaction { userGroupService.findByCode(group.code)!!.users }.isEmpty())
    }

    @Test
    fun `the authorities of a user are compared with those before the change`() {
        val user = userService.create(UserForm(name = "Bob", email = "bob@example.com", authorities = setOf("A")))

        userService.update(user.code, UserForm(name = "Bob", email = "bob@example.com", authorities = setOf("B")))

        assertEquals("""[{"path":"authorities","old":["A"],"new":["B"]}]""", lines("USER").last().changes)
    }
}
