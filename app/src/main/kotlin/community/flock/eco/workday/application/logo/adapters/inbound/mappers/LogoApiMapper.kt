package community.flock.eco.workday.application.logo.adapters.inbound.mappers

import community.flock.eco.workday.application.logo.domain.model.Logo
import community.flock.kmapper.mapper
import community.flock.eco.workday.api.model.Logo as LogoApi

fun Logo.produce(): LogoApi =
    mapper {
        id = it.id.toString()
        updatedAt = it.updatedAt.toString()
    }
