package community.flock.eco.workday.application.password.adapters.inbound.mappers

import community.flock.eco.workday.application.password.domain.model.OtpCode
import community.flock.eco.workday.application.password.domain.model.PasswordActor
import community.flock.eco.workday.application.password.domain.model.PasswordAuditEvent
import community.flock.eco.workday.application.password.domain.model.PasswordEntry
import community.flock.eco.workday.application.password.domain.model.PasswordEntryForm
import community.flock.eco.workday.application.password.domain.model.PasswordSecret
import community.flock.kmapper.mapper
import community.flock.eco.workday.api.model.PasswordAuditAction as PasswordAuditActionApi
import community.flock.eco.workday.api.model.PasswordAuditEvent as PasswordAuditEventApi
import community.flock.eco.workday.api.model.PasswordEntry as PasswordEntryApi
import community.flock.eco.workday.api.model.PasswordEntryForm as PasswordEntryFormApi
import community.flock.eco.workday.api.model.PasswordOtp as PasswordOtpApi
import community.flock.eco.workday.api.model.PasswordSecret as PasswordSecretApi

/** The entry as [actor] gets it: without its secrets. */
fun PasswordEntry.produce(actor: PasswordActor): PasswordEntryApi =
    PasswordEntryApi(
        id = internalId,
        code = code,
        name = name,
        url = url,
        username = username,
        hasOtp = hasOtp,
        shared = shared,
        mine = isOwnedBy(actor),
        agents = agents.sorted(),
        updatedAt = updatedAt.toString(),
    )

fun PasswordSecret.produce(): PasswordSecretApi = mapper { }

fun OtpCode.produce(): PasswordOtpApi = mapper { }

fun PasswordAuditEvent.produce(): PasswordAuditEventApi =
    PasswordAuditEventApi(
        action = PasswordAuditActionApi.valueOf(action.name),
        user = userName,
        userCode = userCode,
        agent = agent,
        at = at.toString(),
    )

/** The contract states what is required; the lengths and the one-time password key are the service's to check. */
fun PasswordEntryFormApi.consume(): PasswordEntryForm =
    PasswordEntryForm(
        name = name.value,
        url = url,
        username = username,
        password = password,
        otp = otp,
        removeOtp = removeOtp ?: false,
        notes = notes,
        shared = shared ?: false,
        agents = agents?.toSet(),
    )
