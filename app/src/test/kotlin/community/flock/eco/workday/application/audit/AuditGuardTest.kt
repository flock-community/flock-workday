package community.flock.eco.workday.application.audit

import community.flock.eco.workday.WorkdayIntegrationTest
import jakarta.persistence.EntityManagerFactory
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.lang.reflect.Modifier
import kotlin.test.assertEquals

class AuditGuardTest(
    @Autowired private val entityManagerFactory: EntityManagerFactory,
) : WorkdayIntegrationTest() {
    @Test
    fun `every entity is in the audit trail, or left out on purpose`() {
        val decided = AuditGuard.AUDITED.keys + AuditGuard.EXCEPTIONS.keys

        val undecided =
            entityManagerFactory.metamodel.entities
                .map { it.javaType }
                .filterNot { Modifier.isAbstract(it.modifiers) }
                .filter { entity -> decided.none { it.java.isAssignableFrom(entity) } }

        assertEquals(emptyList(), undecided, "Report the changes to the audit slice, or add an exception with the reason")
    }
}
