package community.flock.eco.workday.application.document

import community.flock.eco.workday.domain.common.Document
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.document.Document as DocumentEntity

fun Document.toEntity(): DocumentEntity = mapper()

fun DocumentEntity.toDomain(): Document = mapper()
