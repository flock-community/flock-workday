package community.flock.eco.workday.application.logo.mapper

import community.flock.eco.workday.application.logo.domain.Logo
import community.flock.kmapper.mapper
import community.flock.eco.workday.api.model.Logo as LogoApi
import community.flock.eco.workday.application.logo.model.Logo as LogoEntity

fun LogoEntity.toDomain(): Logo = mapper()

fun Logo.toEntity(): LogoEntity = mapper()

fun Logo.produce(): LogoApi =
    mapper {
        id = it.id.toString()
        updatedAt = it.updatedAt.toString()
    }
