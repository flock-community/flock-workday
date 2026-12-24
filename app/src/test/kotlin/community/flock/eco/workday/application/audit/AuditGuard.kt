package community.flock.eco.workday.application.audit

import community.flock.eco.workday.application.aigentic.adapters.outbound.database.model.ProcessedEmail
import community.flock.eco.workday.application.assignment.adapters.outbound.database.model.Assignment
import community.flock.eco.workday.application.audit.adapters.outbound.database.model.AuditLog
import community.flock.eco.workday.application.client.adapters.outbound.database.model.Client
import community.flock.eco.workday.application.contract.adapters.outbound.database.model.Contract
import community.flock.eco.workday.application.cv.adapters.outbound.database.model.Cv
import community.flock.eco.workday.application.cv.adapters.outbound.database.model.CvRevision
import community.flock.eco.workday.application.event.adapters.outbound.database.model.Event
import community.flock.eco.workday.application.event.adapters.outbound.database.model.EventDay
import community.flock.eco.workday.application.event.adapters.outbound.database.model.EventRating
import community.flock.eco.workday.application.expense.adapters.outbound.database.model.Expense
import community.flock.eco.workday.application.job.adapters.outbound.database.model.Job
import community.flock.eco.workday.application.laptop.adapters.outbound.database.model.Laptop
import community.flock.eco.workday.application.leaveday.adapters.outbound.database.model.LeaveDay
import community.flock.eco.workday.application.logo.adapters.outbound.database.model.Logo
import community.flock.eco.workday.application.password.adapters.outbound.database.model.PasswordAudit
import community.flock.eco.workday.application.password.adapters.outbound.database.model.PasswordEntry
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person
import community.flock.eco.workday.application.person.adapters.outbound.database.model.PersonPhoto
import community.flock.eco.workday.application.project.adapters.outbound.database.model.Project
import community.flock.eco.workday.application.sickday.adapters.outbound.database.model.SickDay
import community.flock.eco.workday.application.unassignedday.adapters.outbound.database.model.UnassignedDay
import community.flock.eco.workday.application.user.adapters.outbound.database.model.User
import community.flock.eco.workday.application.user.adapters.outbound.database.model.UserAccount
import community.flock.eco.workday.application.user.adapters.outbound.database.model.UserGroup
import community.flock.eco.workday.application.workday.adapters.outbound.database.model.WorkDay
import jakarta.persistence.EntityManager
import jakarta.persistence.EntityManagerFactory
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.hibernate.engine.spi.SessionFactoryImplementor
import org.hibernate.event.service.spi.EventListenerRegistry
import org.hibernate.event.spi.EventType
import org.hibernate.event.spi.PostDeleteEvent
import org.hibernate.event.spi.PostDeleteEventListener
import org.hibernate.event.spi.PostInsertEvent
import org.hibernate.event.spi.PostInsertEventListener
import org.hibernate.event.spi.PostUpdateEvent
import org.hibernate.event.spi.PostUpdateEventListener
import org.hibernate.persister.entity.EntityPersister
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.transaction.support.TransactionSynchronizationManager
import org.springframework.web.filter.OncePerRequestFilter
import kotlin.reflect.KClass

/**
 * Fails a request of any integration test that stores something without a line in the audit trail
 * about it. Nothing reports itself to the audit trail, so this is what notices a forgotten call.
 *
 * It looks at what Hibernate writes during the request: for every entity there has to be a line of
 * the type in [AUDITED], unless it is deliberately left out in [EXCEPTIONS].
 */
@Order(Ordered.HIGHEST_PRECEDENCE)
class AuditGuard(
    entityManagerFactory: EntityManagerFactory,
    private val entityManager: EntityManager,
) : OncePerRequestFilter(),
    PostInsertEventListener,
    PostUpdateEventListener,
    PostDeleteEventListener {
    private class Written {
        val entities = mutableSetOf<Any>()
        val lines = mutableSetOf<String>()
    }

    private val written = ThreadLocal<Written>()

    init {
        entityManagerFactory
            .unwrap(SessionFactoryImplementor::class.java)
            .serviceRegistry
            .requireService(EventListenerRegistry::class.java)
            .apply {
                appendListeners(EventType.POST_INSERT, this@AuditGuard)
                appendListeners(EventType.POST_UPDATE, this@AuditGuard)
                appendListeners(EventType.POST_DELETE, this@AuditGuard)
            }
    }

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        chain: FilterChain,
    ) {
        // What the test itself prepared in its own transaction is not part of the request
        flush()
        val seen = Written().also(written::set)
        try {
            chain.doFilter(request, response)
            if (response.status < 400) {
                flush()
                val missing = seen.missing()
                check(missing.isEmpty()) { "${request.method} ${request.requestURI} has no line in the audit trail for $missing" }
            }
        } finally {
            written.remove()
        }
    }

    private fun flush() {
        if (TransactionSynchronizationManager.isActualTransactionActive()) entityManager.flush()
    }

    private fun Written.missing(): List<String> =
        entities
            .filter { entity -> EXCEPTIONS.keys.none { it.isInstance(entity) } }
            .filter { entity ->
                val type = AUDITED.entries.firstOrNull { it.key.isInstance(entity) }?.value
                type == null || lines.none { it.startsWith(type) }
            }.map { it.javaClass.simpleName }
            .distinct()

    override fun onPostInsert(event: PostInsertEvent) = wrote(event.entity)

    override fun onPostUpdate(event: PostUpdateEvent) = wrote(event.entity)

    override fun onPostDelete(event: PostDeleteEvent) = wrote(event.entity)

    private fun wrote(entity: Any) {
        val seen = written.get() ?: return
        if (entity is AuditLog) seen.lines += entity.itemType else seen.entities += entity
    }

    override fun requiresPostCommitHandling(persister: EntityPersister) = false

    companion object {
        /** Per entity what the type of its lines starts with; a part of an item is in the line of the item. */
        val AUDITED: Map<KClass<*>, String> =
            mapOf(
                Assignment::class to "ASSIGNMENT",
                Client::class to "CLIENT",
                Contract::class to "CONTRACT_",
                Cv::class to "CV",
                Event::class to "EVENT",
                EventDay::class to "EVENT",
                EventRating::class to "EVENT_RATING",
                Expense::class to "EXPENSE_",
                Job::class to "JOB",
                Laptop::class to "LAPTOP",
                LeaveDay::class to "LEAVE_DAY",
                Logo::class to "LOGO",
                Person::class to "PERSON",
                PersonPhoto::class to "PERSON_PHOTO",
                Project::class to "PROJECT",
                SickDay::class to "SICK_DAY",
                UnassignedDay::class to "UNASSIGNED_DAY",
                User::class to "USER",
                UserAccount::class to "USER_ACCOUNT_",
                UserGroup::class to "USER_GROUP",
                WorkDay::class to "WORK_DAY",
            )

        /** What does not get a line, and why. */
        val EXCEPTIONS: Map<KClass<*>, String> =
            mapOf(
                AuditLog::class to "The audit trail itself",
                CvRevision::class to "An earlier version of a CV, stored along with a change that has a line",
                PasswordEntry::class to "The password manager has an audit trail of its own, which also tells who looked",
                PasswordAudit::class to "The audit trail of the password manager",
                ProcessedEmail::class to "Remembers which mails were read, no data of anybody",
            )
    }
}
