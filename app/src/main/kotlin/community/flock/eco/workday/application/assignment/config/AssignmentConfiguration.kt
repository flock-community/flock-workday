package community.flock.eco.workday.application.assignment.config

import community.flock.eco.workday.application.assignment.adapters.outbound.database.AssignmentPersistenceAdapter
import community.flock.eco.workday.application.assignment.domain.services.AssignmentService
import community.flock.eco.workday.application.client.adapters.outbound.database.ClientPersistenceAdapter
import community.flock.eco.workday.application.person.adapters.outbound.database.PersonPersistenceAdapter
import community.flock.eco.workday.application.project.adapters.outbound.database.ProjectPersistenceAdapter
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class AssignmentConfiguration {
    @Bean
    fun assignmentService(
        assignmentPersistenceAdapter: AssignmentPersistenceAdapter,
        clientPersistenceAdapter: ClientPersistenceAdapter,
        personPersistenceAdapter: PersonPersistenceAdapter,
        projectPersistenceAdapter: ProjectPersistenceAdapter,
    ) = AssignmentService(
        assignmentRepository = assignmentPersistenceAdapter,
        clientRepository = clientPersistenceAdapter,
        personRepository = personPersistenceAdapter,
        projectRepository = projectPersistenceAdapter,
    )
}
