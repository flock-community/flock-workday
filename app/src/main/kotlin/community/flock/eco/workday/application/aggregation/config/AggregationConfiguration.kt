package community.flock.eco.workday.application.aggregation.config

import community.flock.eco.workday.application.ApplicationConstants
import community.flock.eco.workday.application.aggregation.domain.model.AverageOffDays
import community.flock.eco.workday.application.aggregation.domain.services.AggregationDataService
import community.flock.eco.workday.application.aggregation.domain.services.AggregationService
import community.flock.eco.workday.application.assignment.domain.services.AssignmentService
import community.flock.eco.workday.application.client.domain.services.ClientService
import community.flock.eco.workday.application.contract.domain.services.ContractService
import community.flock.eco.workday.application.event.domain.services.EventService
import community.flock.eco.workday.application.event.domain.services.HackDayAbsenceService
import community.flock.eco.workday.application.leaveday.domain.services.LeaveDayService
import community.flock.eco.workday.application.sickday.domain.services.SickDayService
import community.flock.eco.workday.application.workday.domain.services.WorkDayService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class AggregationConfiguration {
    @Bean
    fun aggregationDataService(
        assignmentService: AssignmentService,
        contractService: ContractService,
        leaveDayService: LeaveDayService,
        sickDayService: SickDayService,
        workDayService: WorkDayService,
        eventService: EventService,
    ) = AggregationDataService(
        assignmentService = assignmentService,
        contractService = contractService,
        leaveDayService = leaveDayService,
        sickDayService = sickDayService,
        workDayService = workDayService,
        eventService = eventService,
    )

    @Bean
    fun aggregationService(
        clientService: ClientService,
        aggregationDataService: AggregationDataService,
        applicationConstants: ApplicationConstants,
        workDayService: WorkDayService,
        leaveDayService: LeaveDayService,
        sickDayService: SickDayService,
        hackDayAbsenceService: HackDayAbsenceService,
    ) = AggregationService(
        clientService = clientService,
        dataService = aggregationDataService,
        averageOffDays =
            AverageOffDays(
                holiDays = applicationConstants.averageHoliDays.toInt(),
                sickDays = applicationConstants.averageSickDays.toInt(),
                publicDays = applicationConstants.averagePublicDays.toInt(),
                trainingDays = applicationConstants.averageTrainingDays.toInt(),
            ),
        workDayService = workDayService,
        leaveDayService = leaveDayService,
        sickDayService = sickDayService,
        hackDayAbsenceService = hackDayAbsenceService,
    )
}
