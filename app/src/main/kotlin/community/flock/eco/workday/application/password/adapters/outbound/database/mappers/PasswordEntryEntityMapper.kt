package community.flock.eco.workday.application.password.adapters.outbound.database.mappers

import community.flock.eco.workday.application.password.domain.model.EncryptedValue
import community.flock.eco.workday.application.password.domain.model.PasswordEntry
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.password.adapters.outbound.database.model.PasswordEntry as PasswordEntryEntity

fun PasswordEntryEntity.toDomain(): PasswordEntry =
    mapper {
        internalId = it.id
        password = EncryptedValue(it.password)
        otp = it.otp?.let(::EncryptedValue)
        notes = it.notes?.let(::EncryptedValue)
        agents = it.agents.toSet()
    }

fun PasswordEntry.toEntity(): PasswordEntryEntity =
    mapper {
        id = it.internalId
        password = it.password.value
        otp = it.otp?.value
        notes = it.notes?.value
        agents = it.agents.toMutableSet()
    }
