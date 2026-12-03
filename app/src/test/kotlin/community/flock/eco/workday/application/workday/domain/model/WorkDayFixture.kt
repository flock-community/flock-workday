package community.flock.eco.workday.application.workday.domain.model

import community.flock.eco.workday.application.assignment.domain.model.anAssignment
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.workday.adapters.outbound.assignment.toWorkDayAssignment
import java.time.LocalDate
import java.util.UUID

fun aWorkDay(assignment: WorkDayAssignment = anAssignment().toWorkDayAssignment()) =
    WorkDay(
        internalId = 3,
        code = "41b23e2e-bb80-45d3-aac5-f764aa7b2fc3",
        from = LocalDate.of(2024, 1, 1),
        to = LocalDate.of(2024, 1, 31),
        hours = 160.0,
        days = emptyList(),
        assignment = assignment,
        status = ApprovalStatus.REQUESTED,
        sheets = listOf(WorkDaySheet("some-sheet", UUID.fromString("51b23e2e-bb80-45d3-aac5-f764aa7b2fc3"))),
    )
