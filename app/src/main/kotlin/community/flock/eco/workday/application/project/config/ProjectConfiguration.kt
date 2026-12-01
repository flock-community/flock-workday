package community.flock.eco.workday.application.project.config

import community.flock.eco.workday.application.project.domain.ProjectService
import community.flock.eco.workday.application.project.repository.ProjectPersistenceAdapter
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class ProjectConfiguration {
    @Bean
    fun projectService(projectPersistenceAdapter: ProjectPersistenceAdapter) = ProjectService(projectPersistenceAdapter)
}
