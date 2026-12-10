package community.flock.eco.workday.application.password.adapters.inbound.controllers

import community.flock.eco.workday.api.endpoint.DeletePassword
import community.flock.eco.workday.api.endpoint.GetPasswordAll
import community.flock.eco.workday.api.endpoint.GetPasswordAudit
import community.flock.eco.workday.api.endpoint.GetPasswordByCode
import community.flock.eco.workday.api.endpoint.GetPasswordOtp
import community.flock.eco.workday.api.endpoint.GetPasswordSecret
import community.flock.eco.workday.api.endpoint.PostPassword
import community.flock.eco.workday.api.endpoint.PutPassword
import community.flock.eco.workday.api.model.Error
import community.flock.eco.workday.application.common.adapters.inbound.mappers.parseSort
import community.flock.eco.workday.application.common.adapters.inbound.mappers.toDomain
import community.flock.eco.workday.application.password.adapters.inbound.mappers.consume
import community.flock.eco.workday.application.password.adapters.inbound.mappers.produce
import community.flock.eco.workday.application.password.authority.PasswordAuthority
import community.flock.eco.workday.application.password.domain.model.PasswordAccessDeniedException
import community.flock.eco.workday.application.password.domain.model.PasswordActor
import community.flock.eco.workday.application.password.domain.model.PasswordInvalidInputException
import community.flock.eco.workday.application.password.domain.model.PasswordValidationException
import community.flock.eco.workday.application.password.domain.model.PasswordVaultUnavailableException
import community.flock.eco.workday.application.password.domain.services.PasswordService
import org.springframework.data.domain.PageRequest
import org.springframework.http.HttpStatus
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import community.flock.eco.workday.api.model.PasswordEntryForm as PasswordEntryFormApi

/**
 * The password manager over HTTP, for the browser and for agents with an API key. The
 * authorities say who may use it at all; which entries someone gets is up to the service.
 * An entry someone may not see is a 404, like one that does not exist.
 *
 * A password is only given by [getPasswordSecret], for one entry per call; the list and
 * every other answer are without secrets. The service keeps the audit trail.
 */
@RestController
class PasswordController(
    private val passwordService: PasswordService,
) : GetPasswordAll.Handler,
    GetPasswordByCode.Handler,
    GetPasswordSecret.Handler,
    GetPasswordOtp.Handler,
    GetPasswordAudit.Handler,
    PostPassword.Handler,
    PutPassword.Handler,
    DeletePassword.Handler {
    @PreAuthorize("hasAuthority('PasswordAuthority.READ')")
    override suspend fun getPasswordAll(request: GetPasswordAll.Request): GetPasswordAll.Response<*> {
        val actor = actor()
        val page = passwordService.findAll(actor, request.queries.search, request.queries.toPageable().toDomain())
        return GetPasswordAll.Response200(
            body = page.content.map { it.produce(actor) },
            xTotal = page.totalElements.toInt(),
        )
    }

    @PreAuthorize("hasAuthority('PasswordAuthority.READ')")
    override suspend fun getPasswordByCode(request: GetPasswordByCode.Request): GetPasswordByCode.Response<*> {
        val actor = actor()
        return passwordService
            .findByCode(actor, request.path.code)
            ?.let { GetPasswordByCode.Response200(it.produce(actor)) }
            ?: GetPasswordByCode.Response404(notFound())
    }

    @PreAuthorize("hasAuthority('PasswordAuthority.READ')")
    override suspend fun getPasswordSecret(request: GetPasswordSecret.Request): GetPasswordSecret.Response<*> {
        val actor = actor()
        return try {
            passwordService
                .reveal(actor, request.path.code)
                ?.let { GetPasswordSecret.Response200(it.produce()) }
                ?: GetPasswordSecret.Response404(notFound())
        } catch (e: PasswordVaultUnavailableException) {
            GetPasswordSecret.Response503(Error(e.message))
        }
    }

    @PreAuthorize("hasAuthority('PasswordAuthority.READ')")
    override suspend fun getPasswordOtp(request: GetPasswordOtp.Request): GetPasswordOtp.Response<*> {
        val actor = actor()
        return try {
            passwordService
                .otpCode(actor, request.path.code)
                ?.let { GetPasswordOtp.Response200(it.produce()) }
                ?: GetPasswordOtp.Response404(Error("Password not found, or it has no one-time passwords"))
        } catch (e: PasswordVaultUnavailableException) {
            GetPasswordOtp.Response503(Error(e.message))
        }
    }

    /** Who created, changed, opened or deleted the entry, newest first. */
    @PreAuthorize("hasAuthority('PasswordAuthority.READ')")
    override suspend fun getPasswordAudit(request: GetPasswordAudit.Request): GetPasswordAudit.Response<*> =
        passwordService
            .findAudit(actor(), request.path.code)
            ?.let { events -> GetPasswordAudit.Response200(events.map { it.produce() }) }
            ?: GetPasswordAudit.Response404(notFound())

    @PreAuthorize("hasAuthority('PasswordAuthority.WRITE')")
    override suspend fun postPassword(request: PostPassword.Request): PostPassword.Response<*> {
        val actor = actor()
        return try {
            PostPassword.Response200(passwordService.create(actor, request.body.validated().consume()).produce(actor))
        } catch (e: PasswordValidationException) {
            PostPassword.Response400(Error(e.message))
        } catch (e: PasswordVaultUnavailableException) {
            PostPassword.Response503(Error(e.message))
        }
    }

    @PreAuthorize("hasAuthority('PasswordAuthority.WRITE')")
    override suspend fun putPassword(request: PutPassword.Request): PutPassword.Response<*> {
        val actor = actor()
        return try {
            passwordService
                .update(actor, request.path.code, request.body.validated().consume())
                ?.let { PutPassword.Response200(it.produce(actor)) }
                ?: PutPassword.Response404(notFound())
        } catch (e: PasswordValidationException) {
            PutPassword.Response400(Error(e.message))
        } catch (e: PasswordAccessDeniedException) {
            PutPassword.Response403(Error(e.message))
        } catch (e: PasswordVaultUnavailableException) {
            PutPassword.Response503(Error(e.message))
        }
    }

    @PreAuthorize("hasAuthority('PasswordAuthority.WRITE')")
    override suspend fun deletePassword(request: DeletePassword.Request): DeletePassword.Response<*> =
        try {
            when (passwordService.deleteByCode(actor(), request.path.code)) {
                true -> DeletePassword.Response204
                false -> DeletePassword.Response404(notFound())
            }
        } catch (e: PasswordAccessDeniedException) {
            DeletePassword.Response403(Error(e.message))
        }

    /** Applies the pattern of the contract to the name; a body that misses a required field never gets here. */
    private fun PasswordEntryFormApi.validated() =
        also {
            if (!it.name.validate()) {
                throw PasswordInvalidInputException(
                    if (it.name.value.isBlank()) "name is required" else "name is invalid",
                )
            }
        }

    private fun notFound() = Error("Password not found")

    /** The user behind the request, and whether they may delete what others shared. */
    private fun actor(): PasswordActor {
        val authentication =
            SecurityContextHolder.getContext().authentication
                ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED)
        return PasswordActor(
            userCode = authentication.name,
            admin = authentication.authorities.any { it.authority == PasswordAuthority.ADMIN.toName() },
        )
    }

    private fun GetPasswordAll.Queries.toPageable(): PageRequest = PageRequest.of(page ?: 0, size ?: 20, parseSort(sort?.split(",")))
}
