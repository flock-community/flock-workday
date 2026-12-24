package community.flock.eco.workday.application.aggregation.adapters.inbound.mappers

import community.flock.eco.workday.application.aggregation.domain.model.AggregationClient
import community.flock.eco.workday.application.aggregation.domain.model.AggregationClientPersonAssignmentItem
import community.flock.eco.workday.application.aggregation.domain.model.AggregationClientPersonAssignmentOverview
import community.flock.eco.workday.application.aggregation.domain.model.AggregationClientPersonOverview
import community.flock.eco.workday.application.aggregation.domain.model.AggregationHackDay
import community.flock.eco.workday.application.aggregation.domain.model.AggregationIdentifier
import community.flock.eco.workday.application.aggregation.domain.model.AggregationLeaveDay
import community.flock.eco.workday.application.aggregation.domain.model.AggregationMonth
import community.flock.eco.workday.application.aggregation.domain.model.AggregationPerson
import community.flock.eco.workday.application.aggregation.domain.model.AggregationPersonClientRevenueItem
import community.flock.eco.workday.application.aggregation.domain.model.NonProductiveHours
import community.flock.eco.workday.application.aggregation.domain.model.PersonHackdayDetails
import community.flock.eco.workday.application.aggregation.domain.model.PersonHolidayDetails
import community.flock.eco.workday.application.person.domain.model.PersonReport
import community.flock.eco.workday.application.person.domain.model.PersonReportMonth
import java.math.BigDecimal
import community.flock.eco.workday.api.model.AggregationClient as AggregationClientApi
import community.flock.eco.workday.api.model.AggregationClientPersonAssignmentItem as AggregationClientPersonAssignmentItemApi
import community.flock.eco.workday.api.model.AggregationClientPersonAssignmentOverview as AggregationClientPersonAssignmentOverviewApi
import community.flock.eco.workday.api.model.AggregationClientPersonItem as AggregationClientPersonItemApi
import community.flock.eco.workday.api.model.AggregationClientPersonOverview as AggregationClientPersonOverviewApi
import community.flock.eco.workday.api.model.AggregationHackDay as AggregationHackDayApi
import community.flock.eco.workday.api.model.AggregationIdentifier as AggregationIdentifierApi
import community.flock.eco.workday.api.model.AggregationLeaveDay as AggregationLeaveDayApi
import community.flock.eco.workday.api.model.AggregationMonth as AggregationMonthApi
import community.flock.eco.workday.api.model.AggregationPerson as AggregationPersonApi
import community.flock.eco.workday.api.model.AggregationPersonClientRevenueItem as AggregationPersonClientRevenueItemApi
import community.flock.eco.workday.api.model.AggregationPersonClientRevenueOverview as AggregationPersonClientRevenueOverviewApi
import community.flock.eco.workday.api.model.NonProductiveHours as NonProductiveHoursApi
import community.flock.eco.workday.api.model.PersonHackdayDetails as PersonHackdayDetailsApi
import community.flock.eco.workday.api.model.PersonHolidayDetails as PersonHolidayDetailsApi
import community.flock.eco.workday.api.model.PersonReport as PersonReportApi
import community.flock.eco.workday.api.model.PersonReportMonth as PersonReportMonthApi
import community.flock.eco.workday.api.model.PersonReportTotal as PersonReportTotalApi

fun AggregationHackDay.produce() =
    AggregationHackDayApi(
        name = name,
        contractHours = contractHours.produce(),
        hackHoursUsed = usedHours.produce(),
        holidayOnHackDayHours = holidayOnHackDayHours.produce(),
        sickOnHackDayHours = sickOnHackDayHours.produce(),
        upcomingHackHoursUsed = upcomingUsedHours.produce(),
        upcomingHolidayOnHackDayHours = upcomingHolidayOnHackDayHours.produce(),
        upcomingSickOnHackDayHours = upcomingSickOnHackDayHours.produce(),
    )

fun AggregationLeaveDay.produce() =
    AggregationLeaveDayApi(
        name = name,
        contractHours = contractHours.produce(),
        plusHours = plusHours.produce(),
        holidayHours = holidayHours.produce(),
        paidParentalLeaveHours = paidParentalLeaveHours.produce(),
        unpaidParentalLeaveHours = unpaidParentalLeaveHours.produce(),
        paidLeaveHours = paidLeaveHours.produce(),
    )

fun PersonHolidayDetails.produce() =
    PersonHolidayDetailsApi(
        name = name,
        holidayHoursFromContract = holidayHoursFromContract.produce(),
        plusHours = plusHours.produce(),
        holidayHoursDone = holidayHoursDone.produce(),
        holidayHoursApproved = holidayHoursApproved.produce(),
        holidayHoursRequested = holidayHoursRequested.produce(),
        totalHoursAvailable = totalHoursAvailable.produce(),
        totalHoursUsed = totalHoursUsed.produce(),
        totalHoursRemaining = totalHoursRemaining.produce(),
    )

fun PersonHackdayDetails.produce() =
    PersonHackdayDetailsApi(
        name = name,
        hackHoursFromContract = hackHoursFromContract.produce(),
        hackHoursUsed = hackHoursUsed.produce(),
        holidayOnHackDayHours = holidayOnHackDayHours.produce(),
        sickOnHackDayHours = sickOnHackDayHours.produce(),
        totalHoursRemaining = totalHoursRemaining.produce(),
    )

fun PersonReport.produce() =
    PersonReportApi(
        id = person.uuid.toString(),
        name = person.getFullName(),
        active = person.active,
        firstMonth = months.firstOrNull()?.yearMonth?.toString(),
        lastMonth = months.lastOrNull()?.yearMonth?.toString(),
        total =
            PersonReportTotalApi(
                months = months.size,
                contractHours = total.contractHours.produce(),
                workHours = total.workHours.produce(),
                revenue = total.revenue.produce(),
                cost = total.cost.produce(),
                margin = total.margin.produce(),
                averageHourlyRate = total.averageHourlyRate?.produce(),
                utilization = total.utilization?.produce(),
                utilizationAvailable = total.utilizationAvailable?.produce(),
                availableHours = total.availableHours.produce(),
                sickHours = total.sickHours.produce(),
                leaveHours = total.leaveHours.produce(),
                holidayHours = total.holidayHours.produce(),
                paidLeaveHours = total.paidLeaveHours.produce(),
                paidParentalLeaveHours = total.paidParentalLeaveHours.produce(),
                unpaidParentalLeaveHours = total.unpaidParentalLeaveHours.produce(),
                eventHours = total.eventHours.produce(),
            ),
        months = months.map(PersonReportMonth::produce),
    )

fun PersonReportMonth.produce() =
    PersonReportMonthApi(
        yearMonth = yearMonth.toString(),
        contractTypes = contractTypes.map { it.name }.sorted(),
        contractHours = figures.contractHours.produce(),
        workHours = figures.workHours.produce(),
        revenue = figures.revenue.produce(),
        cost = figures.cost.produce(),
        margin = figures.margin.produce(),
        averageHourlyRate = figures.averageHourlyRate?.produce(),
        utilization = figures.utilization?.produce(),
        utilizationAvailable = figures.utilizationAvailable?.produce(),
        availableHours = figures.availableHours.produce(),
        sickHours = figures.sickHours.produce(),
        leaveHours = figures.leaveHours.produce(),
        holidayHours = figures.holidayHours.produce(),
        paidLeaveHours = figures.paidLeaveHours.produce(),
        paidParentalLeaveHours = figures.paidParentalLeaveHours.produce(),
        unpaidParentalLeaveHours = figures.unpaidParentalLeaveHours.produce(),
        eventHours = figures.eventHours.produce(),
    )

fun NonProductiveHours.produce() =
    NonProductiveHoursApi(
        sickHours = sickHours,
        holidayHours = holidayHours,
        paidParentalLeaveHours = paidParentalLeaveHours,
        unpaidParentalLeaveHours = unpaidParentalLeaveHours,
        paidLeaveHours = paidLeaveHours,
        unassignedHours = unassignedHours,
    )

fun AggregationClientPersonAssignmentOverview.produce() =
    AggregationClientPersonAssignmentOverviewApi(
        client = client.produce(),
        aggregationPersonAssignment = aggregationPersonAssignment.map(AggregationClientPersonAssignmentItem::produce),
        totals = totals.map(Float::toDouble),
    )

fun AggregationClientPersonAssignmentItem.produce() =
    AggregationClientPersonAssignmentItemApi(
        person = person.produce(),
        assignment = assignment.produce(),
        hours = hours.map(Float::produce),
        total = total.produce(),
    )

fun AggregationPerson.produce() =
    AggregationPersonApi(
        id = id.toString(),
        name = name,
        contractTypes = contractTypes.toList(),
        sickDays = sickDays.produce(),
        workDays = workDays.produce(),
        assignment = assignment,
        event = event,
        total = total,
        leaveDayUsed = leaveDayUsed.produce(),
        leaveDayBalance = leaveDayBalance.produce(),
        paidLeaveHours = paidLeaveHours.produce(),
        paidParentalLeaveUsed = paidParentalLeaveUsed.produce(),
        unpaidParentalLeaveUsed = unpaidParentalLeaveUsed.produce(),
        unassignedHours = unassignedHours.produce(),
        revenue =
            revenue?.let {
                AggregationPersonClientRevenueOverviewApi(
                    clients = it.clients.produce(),
                    total = it.total.produce(),
                )
            },
        cost = cost?.produce(),
    )

fun List<AggregationPersonClientRevenueItem>.produce(): List<AggregationPersonClientRevenueItemApi> =
    map {
        AggregationPersonClientRevenueItemApi(
            client = it.client.produce(),
            revenue = it.revenue.produce(),
        )
    }

fun AggregationClient.produce(): AggregationClientApi =
    AggregationClientApi(
        name = name,
        revenueGross = revenueGross.produce(),
        cost = cost.produce(),
    )

fun AggregationClientPersonOverview.produce() =
    AggregationClientPersonOverviewApi(
        client = client.produce(),
        aggregationPerson =
            aggregationPerson.map { personItem ->
                AggregationClientPersonItemApi(
                    personItem.person.produce(),
                    personItem.hours.map(Float::produce),
                    personItem.total.produce(),
                )
            },
        totals = totals.map(Float::produce),
    )

fun AggregationMonth.produce(): AggregationMonthApi =
    AggregationMonthApi(
        yearMonth = yearMonth,
        countContractInternal = countContractInternal,
        countContractManagement = countContractManagement,
        countContractExternal = countContractExternal,
        forecastRevenueGross = forecastRevenueGross.produce(),
        forecastRevenueNet = forecastRevenueNet.produce(),
        forecastHoursGross = forecastHoursGross.produce(),
        actualRevenue = actualRevenue.produce(),
        actualHours = actualHours.produce(),
        actualCostContractInternal = actualCostContractInternal.produce(),
        actualCostContractExternal = actualCostContractExternal.produce(),
        actualCostContractManagement = actualCostContractManagement.produce(),
        actualCostContractService = actualCostContractService.produce(),
        actualRevenueInternal = actualRevenueInternal.produce(),
        actualRevenueExternal = actualRevenueExternal.produce(),
        actualRevenueManagement = actualRevenueManagement.produce(),
    )

private fun BigDecimal.produce(): Double = toDouble()

private fun Float.produce(): Double = toDouble()

private fun Int.produce(): Double = toDouble()

fun AggregationIdentifier.produce() = AggregationIdentifierApi(id, name)
