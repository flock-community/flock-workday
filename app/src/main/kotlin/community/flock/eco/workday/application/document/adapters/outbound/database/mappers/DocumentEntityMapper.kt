package community.flock.eco.workday.application.document.adapters.outbound.database.mappers

import community.flock.eco.workday.application.common.domain.model.Document
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.document.adapters.outbound.database.model.Document as DocumentEntity

fun Document.toEntity(): DocumentEntity = mapper()

fun DocumentEntity.toDomain(): Document = mapper()
