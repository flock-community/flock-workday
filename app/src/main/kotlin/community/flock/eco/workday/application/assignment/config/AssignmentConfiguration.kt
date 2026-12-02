package community.flock.eco.workday.application.assignment.config

import community.flock.eco.workday.application.assignment.adapters.outbound.database.AssignmentPersistenceAdapter
import community.flock.eco.workday.application.assignment.domain.services.AssignmentService
import community.flock.eco.workday.application.client.domain.services.ClientService
import community.flock.eco.workday.application.person.domain.services.PersonService
import community.flock.eco.workday.application.project.domain.services.ProjectService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class AssignmentConfiguration {
    @Bean
    fun assignmentService(
        assignmentPersistenceAdapter: AssignmentPersistenceAdapter,
        clientService: ClientService,
        personService: PersonService,
        projectService: ProjectService,
    ) = AssignmentService(
        assignmentRepository = assignmentPersistenceAdapter,
        clientService = clientService,
        personService = personService,
        projectService = projectService,
    )
}
