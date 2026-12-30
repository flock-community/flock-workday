package community.flock.eco.workday.application.assignment.config

import community.flock.eco.workday.application.assignment.adapters.outbound.audit.AssignmentAuditAdapter
import community.flock.eco.workday.application.assignment.adapters.outbound.client.AssignmentClientAdapter
import community.flock.eco.workday.application.assignment.adapters.outbound.database.AssignmentPersistenceAdapter
import community.flock.eco.workday.application.assignment.adapters.outbound.job.AssignmentJobAdapter
import community.flock.eco.workday.application.assignment.adapters.outbound.person.AssignmentPersonAdapter
import community.flock.eco.workday.application.assignment.adapters.outbound.project.AssignmentProjectAdapter
import community.flock.eco.workday.application.assignment.domain.services.AssignmentService
import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class AssignmentConfiguration {
    @Bean
    fun assignmentService(
        assignmentPersistenceAdapter: AssignmentPersistenceAdapter,
        assignmentClientAdapter: AssignmentClientAdapter,
        assignmentPersonAdapter: AssignmentPersonAdapter,
        assignmentProjectAdapter: AssignmentProjectAdapter,
        assignmentJobAdapter: AssignmentJobAdapter,
        assignmentAuditAdapter: AssignmentAuditAdapter,
        transactionAdapter: TransactionPort,
    ) = AssignmentService(
        assignmentRepository = assignmentPersistenceAdapter,
        clientPort = assignmentClientAdapter,
        personPort = assignmentPersonAdapter,
        projectPort = assignmentProjectAdapter,
        jobPort = assignmentJobAdapter,
        audit = assignmentAuditAdapter,
        transaction = transactionAdapter,
    )
}
