package community.flock.eco.workday.application.logo.adapters.outbound.database.mappers

import community.flock.eco.workday.application.logo.domain.model.Logo
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.logo.adapters.outbound.database.model.Logo as LogoEntity

fun LogoEntity.toDomain(): Logo = mapper()

fun Logo.toEntity(): LogoEntity = mapper()
