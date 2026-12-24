package community.flock.eco.workday.application.project.config

import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.project.adapters.outbound.audit.ProjectAuditAdapter
import community.flock.eco.workday.application.project.adapters.outbound.database.ProjectPersistenceAdapter
import community.flock.eco.workday.application.project.domain.services.ProjectService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class ProjectConfiguration {
    @Bean
    fun projectService(
        projectPersistenceAdapter: ProjectPersistenceAdapter,
        projectAuditAdapter: ProjectAuditAdapter,
        transactionAdapter: TransactionPort,
    ) = ProjectService(
        projectRepository = projectPersistenceAdapter,
        audit = projectAuditAdapter,
        transaction = transactionAdapter,
    )
}
