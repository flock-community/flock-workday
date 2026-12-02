package community.flock.eco.workday.application.aggregation.config

import community.flock.eco.workday.application.ApplicationConstants
import community.flock.eco.workday.application.aggregation.domain.model.AverageOffDays
import community.flock.eco.workday.application.aggregation.domain.services.AggregationDataService
import community.flock.eco.workday.application.aggregation.domain.services.AggregationService
import community.flock.eco.workday.application.assignment.adapters.outbound.database.AssignmentPersistenceAdapter
import community.flock.eco.workday.application.client.adapters.outbound.database.ClientPersistenceAdapter
import community.flock.eco.workday.application.contract.adapters.outbound.database.ContractPersistenceAdapter
import community.flock.eco.workday.application.event.adapters.outbound.database.EventPersistenceAdapter
import community.flock.eco.workday.application.event.domain.services.HackDayAbsenceService
import community.flock.eco.workday.application.leaveday.adapters.outbound.database.LeaveDayPersistenceAdapter
import community.flock.eco.workday.application.sickday.adapters.outbound.database.SickDayPersistenceAdapter
import community.flock.eco.workday.application.workday.adapters.outbound.database.WorkDayPersistenceAdapter
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class AggregationConfiguration {
    @Bean
    fun aggregationDataService(
        assignmentPersistenceAdapter: AssignmentPersistenceAdapter,
        contractPersistenceAdapter: ContractPersistenceAdapter,
        leaveDayPersistenceAdapter: LeaveDayPersistenceAdapter,
        sickDayPersistenceAdapter: SickDayPersistenceAdapter,
        workDayPersistenceAdapter: WorkDayPersistenceAdapter,
        eventPersistenceAdapter: EventPersistenceAdapter,
    ) = AggregationDataService(
        assignmentRepository = assignmentPersistenceAdapter,
        contractRepository = contractPersistenceAdapter,
        leaveDayRepository = leaveDayPersistenceAdapter,
        sickDayRepository = sickDayPersistenceAdapter,
        workDayRepository = workDayPersistenceAdapter,
        eventRepository = eventPersistenceAdapter,
    )

    @Bean
    fun aggregationService(
        clientPersistenceAdapter: ClientPersistenceAdapter,
        aggregationDataService: AggregationDataService,
        applicationConstants: ApplicationConstants,
        workDayPersistenceAdapter: WorkDayPersistenceAdapter,
        leaveDayPersistenceAdapter: LeaveDayPersistenceAdapter,
        sickDayPersistenceAdapter: SickDayPersistenceAdapter,
        hackDayAbsenceService: HackDayAbsenceService,
    ) = AggregationService(
        clientRepository = clientPersistenceAdapter,
        dataService = aggregationDataService,
        averageOffDays =
            AverageOffDays(
                holiDays = applicationConstants.averageHoliDays.toInt(),
                sickDays = applicationConstants.averageSickDays.toInt(),
                publicDays = applicationConstants.averagePublicDays.toInt(),
                trainingDays = applicationConstants.averageTrainingDays.toInt(),
            ),
        workDayRepository = workDayPersistenceAdapter,
        leaveDayRepository = leaveDayPersistenceAdapter,
        sickDayRepository = sickDayPersistenceAdapter,
        hackDayAbsenceService = hackDayAbsenceService,
    )
}
