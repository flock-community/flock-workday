package community.flock.eco.workday.application.project.config

import community.flock.eco.workday.application.project.adapters.outbound.database.ProjectPersistenceAdapter
import community.flock.eco.workday.application.project.domain.services.ProjectService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class ProjectConfiguration {
    @Bean
    fun projectService(projectPersistenceAdapter: ProjectPersistenceAdapter) = ProjectService(projectPersistenceAdapter)
}
