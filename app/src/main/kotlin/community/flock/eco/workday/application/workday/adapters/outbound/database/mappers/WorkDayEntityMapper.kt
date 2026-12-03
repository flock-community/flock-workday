package community.flock.eco.workday.application.workday.adapters.outbound.database.mappers

import community.flock.eco.workday.application.assignment.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.common.adapters.outbound.database.mappers.toEntity
import community.flock.eco.workday.application.workday.adapters.outbound.assignment.toWorkDayAssignment
import community.flock.eco.workday.application.workday.domain.model.WorkDay
import community.flock.eco.workday.application.workday.domain.model.WorkDaySheet
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.assignment.adapters.outbound.database.model.Assignment as AssignmentEntity
import community.flock.eco.workday.application.workday.adapters.outbound.database.model.WorkDay as WorkDayEntity
import community.flock.eco.workday.application.workday.adapters.outbound.database.model.WorkDaySheet as WorkDaySheetEntity

fun WorkDayEntity.toDomain(): WorkDay =
    mapper {
        internalId = it.id
        days = it.days?.toList()
        assignment = it.assignment.toDomain().toWorkDayAssignment()
        status = it.status.toDomain()
        sheets = it.sheets.map { sheet -> sheet.toDomain() }
    }

/** The entity to save for [this] work day; [assignment] is the entity of the assignment it is booked on. */
fun WorkDay.toEntity(assignment: AssignmentEntity): WorkDayEntity =
    mapper {
        id = it.internalId
        days = it.days?.toMutableList()
        this.assignment = assignment
        status = it.status.toEntity()
        sheets = it.sheets.map { sheet -> sheet.toEntity() }
    }

fun WorkDaySheetEntity.toDomain(): WorkDaySheet = mapper()

fun WorkDaySheet.toEntity(): WorkDaySheetEntity = mapper()
