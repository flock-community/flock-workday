package community.flock.eco.workday.application.workday.adapters.outbound.database.mappers

import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.workday.domain.model.WorkDay
import community.flock.eco.workday.application.workday.domain.model.WorkDayAssignment
import community.flock.eco.workday.application.workday.domain.model.WorkDaySheet
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.workday.adapters.outbound.database.model.WorkDay as WorkDayEntity
import community.flock.eco.workday.application.workday.adapters.outbound.database.model.WorkDaySheet as WorkDaySheetEntity

/** The domain work day of [this] entity; [assignment] is the assignment its assignment id refers to. */
fun WorkDayEntity.toDomain(assignment: WorkDayAssignment): WorkDay =
    mapper {
        internalId = it.id
        days = it.days?.toList()
        this.assignment = assignment
        status = it.status.toDomain()
        sheets = it.sheets.map { sheet -> sheet.toDomain() }
    }

fun WorkDay.toEntity(): WorkDayEntity =
    mapper {
        id = it.internalId
        days = it.days?.toMutableList()
        assignmentId = it.assignment.internalId
        status = it.status.toEntity()
        sheets = it.sheets.map { sheet -> sheet.toEntity() }
    }

fun WorkDaySheetEntity.toDomain(): WorkDaySheet = mapper()

fun WorkDaySheet.toEntity(): WorkDaySheetEntity = mapper()
