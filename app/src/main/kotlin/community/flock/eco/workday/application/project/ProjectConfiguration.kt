package community.flock.eco.workday.application.project

import community.flock.eco.workday.domain.project.ProjectService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class ProjectConfiguration {
    @Bean
    fun projectService(projectPersistenceAdapter: ProjectPersistenceAdapter) = ProjectService(projectPersistenceAdapter)
}
