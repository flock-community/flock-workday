package community.flock.eco.workday.application.aggregation.config

import community.flock.eco.workday.application.ApplicationConstants
import community.flock.eco.workday.application.aggregation.adapters.outbound.assignment.AggregationAssignmentAdapter
import community.flock.eco.workday.application.aggregation.adapters.outbound.client.AggregationClientAdapter
import community.flock.eco.workday.application.aggregation.adapters.outbound.contract.AggregationContractAdapter
import community.flock.eco.workday.application.aggregation.adapters.outbound.event.AggregationEventAdapter
import community.flock.eco.workday.application.aggregation.adapters.outbound.leaveday.AggregationLeaveDayAdapter
import community.flock.eco.workday.application.aggregation.adapters.outbound.person.AggregationPersonAdapter
import community.flock.eco.workday.application.aggregation.adapters.outbound.sickday.AggregationSickDayAdapter
import community.flock.eco.workday.application.aggregation.adapters.outbound.unassignedday.AggregationUnassignedDayAdapter
import community.flock.eco.workday.application.aggregation.adapters.outbound.workday.AggregationWorkDayAdapter
import community.flock.eco.workday.application.aggregation.domain.model.AverageOffDays
import community.flock.eco.workday.application.aggregation.domain.services.AggregationDataService
import community.flock.eco.workday.application.aggregation.domain.services.AggregationService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class AggregationConfiguration {
    @Bean
    fun aggregationDataService(
        aggregationAssignmentAdapter: AggregationAssignmentAdapter,
        aggregationContractAdapter: AggregationContractAdapter,
        aggregationLeaveDayAdapter: AggregationLeaveDayAdapter,
        aggregationSickDayAdapter: AggregationSickDayAdapter,
        aggregationWorkDayAdapter: AggregationWorkDayAdapter,
        aggregationEventAdapter: AggregationEventAdapter,
        aggregationUnassignedDayAdapter: AggregationUnassignedDayAdapter,
    ) = AggregationDataService(
        assignmentPort = aggregationAssignmentAdapter,
        contractPort = aggregationContractAdapter,
        leaveDayPort = aggregationLeaveDayAdapter,
        sickDayPort = aggregationSickDayAdapter,
        workDayPort = aggregationWorkDayAdapter,
        eventPort = aggregationEventAdapter,
        unassignedDayPort = aggregationUnassignedDayAdapter,
    )

    @Bean
    fun aggregationService(
        aggregationClientAdapter: AggregationClientAdapter,
        aggregationDataService: AggregationDataService,
        applicationConstants: ApplicationConstants,
        aggregationWorkDayAdapter: AggregationWorkDayAdapter,
        aggregationLeaveDayAdapter: AggregationLeaveDayAdapter,
        aggregationSickDayAdapter: AggregationSickDayAdapter,
        aggregationEventAdapter: AggregationEventAdapter,
        aggregationPersonAdapter: AggregationPersonAdapter,
        aggregationUnassignedDayAdapter: AggregationUnassignedDayAdapter,
    ) = AggregationService(
        clientPort = aggregationClientAdapter,
        dataService = aggregationDataService,
        averageOffDays =
            AverageOffDays(
                holiDays = applicationConstants.averageHoliDays.toInt(),
                sickDays = applicationConstants.averageSickDays.toInt(),
                publicDays = applicationConstants.averagePublicDays.toInt(),
                trainingDays = applicationConstants.averageTrainingDays.toInt(),
            ),
        workDayPort = aggregationWorkDayAdapter,
        leaveDayPort = aggregationLeaveDayAdapter,
        sickDayPort = aggregationSickDayAdapter,
        eventPort = aggregationEventAdapter,
        personPort = aggregationPersonAdapter,
        unassignedDayPort = aggregationUnassignedDayAdapter,
    )
}
