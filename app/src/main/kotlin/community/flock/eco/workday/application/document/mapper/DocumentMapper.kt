package community.flock.eco.workday.application.document.mapper

import community.flock.eco.workday.application.common.domain.Document
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.document.model.Document as DocumentEntity

fun Document.toEntity(): DocumentEntity = mapper()

fun DocumentEntity.toDomain(): Document = mapper()
