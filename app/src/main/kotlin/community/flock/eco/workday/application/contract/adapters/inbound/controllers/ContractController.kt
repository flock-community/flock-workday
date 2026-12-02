package community.flock.eco.workday.application.contract.adapters.inbound.controllers

import community.flock.eco.workday.api.endpoint.DeleteContract
import community.flock.eco.workday.api.endpoint.GetContractAll
import community.flock.eco.workday.api.endpoint.GetContractByCode
import community.flock.eco.workday.api.endpoint.PostContractExternal
import community.flock.eco.workday.api.endpoint.PostContractInternal
import community.flock.eco.workday.api.endpoint.PostContractManagement
import community.flock.eco.workday.api.endpoint.PostContractService
import community.flock.eco.workday.api.endpoint.PutContractExternal
import community.flock.eco.workday.api.endpoint.PutContractInternal
import community.flock.eco.workday.api.endpoint.PutContractManagement
import community.flock.eco.workday.api.endpoint.PutContractService
import community.flock.eco.workday.application.common.adapters.inbound.mappers.parseSort
import community.flock.eco.workday.application.common.adapters.inbound.mappers.toDomain
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.contract.adapters.inbound.mappers.consume
import community.flock.eco.workday.application.contract.adapters.inbound.mappers.produce
import community.flock.eco.workday.application.contract.adapters.inbound.mappers.produceContract
import community.flock.eco.workday.application.contract.authority.ContractAuthority
import community.flock.eco.workday.application.contract.domain.services.ContractService
import community.flock.eco.workday.application.user.domain.model.User
import community.flock.eco.workday.application.user.domain.services.UserService
import org.springframework.data.domain.PageRequest
import org.springframework.http.HttpStatus
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDate
import java.util.UUID

@RestController
class ContractController(
    private val userService: UserService,
    private val contractService: ContractService,
) : GetContractAll.Handler,
    GetContractByCode.Handler,
    DeleteContract.Handler,
    PostContractInternal.Handler,
    PutContractInternal.Handler,
    PostContractExternal.Handler,
    PutContractExternal.Handler,
    PostContractManagement.Handler,
    PutContractManagement.Handler,
    PostContractService.Handler,
    PutContractService.Handler {
    @PreAuthorize("hasAuthority('ContractAuthority.READ')")
    override suspend fun getContractAll(request: GetContractAll.Request): GetContractAll.Response<*> {
        val q = request.queries
        val pageable = q.toPageable()

        val to = q.to?.let(LocalDate::parse)
        val start = q.start?.let(LocalDate::parse)
        val end = q.end?.let(LocalDate::parse)
        val personId = q.personId?.let(UUID::fromString)

        val (contracts, total) =
            when {
                personId != null -> {
                    val user = requireAuthority(ContractAuthority.READ)
                    val page =
                        if (user.hasAuthority(ContractAuthority.ADMIN)) {
                            contractService.findAllByPersonUuid(personId, pageable)
                        } else {
                            contractService.findAllByPersonUserCode(user.code, pageable)
                        }
                    page.content to page.totalElements
                }
                to != null -> {
                    requireAuthority(ContractAuthority.ADMIN)
                    val page = contractService.findAllByToAfterOrToNull(to, pageable)
                    page.content to page.totalElements
                }
                start != null || end != null -> {
                    requireAuthority(ContractAuthority.ADMIN)
                    val list = contractService.findAllByToBetween(start, end).sortedByDescending { it.to }
                    list to list.size.toLong()
                }
                else -> {
                    requireAuthority(ContractAuthority.ADMIN)
                    val page = contractService.findAll(pageable)
                    page.content to page.totalElements
                }
            }

        return GetContractAll.Response200(
            body = contracts.map { it.produceContract() },
            xTotal = total.toInt(),
        )
    }

    @PreAuthorize("hasAuthority('ContractAuthority.READ')")
    override suspend fun getContractByCode(request: GetContractByCode.Request): GetContractByCode.Response<*> {
        requireAuthority(ContractAuthority.READ)
        val contract =
            contractService.findByCode(request.path.code)
                ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Contract not found")
        return GetContractByCode.Response200(contract.produceContract())
    }

    @PreAuthorize("hasAuthority('ContractAuthority.ADMIN')")
    override suspend fun deleteContract(request: DeleteContract.Request): DeleteContract.Response<*> {
        requireAuthority(ContractAuthority.ADMIN)
        contractService.deleteByCode(request.path.code)
        return DeleteContract.Response204
    }

    @PreAuthorize("hasAuthority('ContractAuthority.WRITE')")
    override suspend fun postContractInternal(request: PostContractInternal.Request): PostContractInternal.Response<*> {
        val user = requireAuthority(ContractAuthority.WRITE)
        val isAdmin = user.hasAuthority(ContractAuthority.ADMIN)
        val form = request.body.consume()
        val personId = if (isAdmin) form.personId else UUID.fromString(user.code)
        val created = contractService.create(form.copy(personId = personId))
        return PostContractInternal.Response200(created.produce())
    }

    @PreAuthorize("hasAuthority('ContractAuthority.WRITE')")
    override suspend fun putContractInternal(request: PutContractInternal.Request): PutContractInternal.Response<*> {
        requireAuthority(ContractAuthority.WRITE)
        val updated =
            contractService.update(request.path.code, request.body.consume())
                ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Contract not found")
        return PutContractInternal.Response200(updated.produce())
    }

    @PreAuthorize("hasAuthority('ContractAuthority.WRITE')")
    override suspend fun postContractExternal(request: PostContractExternal.Request): PostContractExternal.Response<*> {
        requireAuthority(ContractAuthority.WRITE)
        val created = contractService.create(request.body.consume())
        return PostContractExternal.Response200(created.produce())
    }

    @PreAuthorize("hasAuthority('ContractAuthority.WRITE')")
    override suspend fun putContractExternal(request: PutContractExternal.Request): PutContractExternal.Response<*> {
        requireAuthority(ContractAuthority.WRITE)
        val updated =
            contractService.update(request.path.code, request.body.consume())
                ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Contract not found")
        return PutContractExternal.Response200(updated.produce())
    }

    @PreAuthorize("hasAuthority('ContractAuthority.WRITE')")
    override suspend fun postContractManagement(request: PostContractManagement.Request): PostContractManagement.Response<*> {
        requireAuthority(ContractAuthority.WRITE)
        val created = contractService.create(request.body.consume())
        return PostContractManagement.Response200(created.produce())
    }

    @PreAuthorize("hasAuthority('ContractAuthority.WRITE')")
    override suspend fun putContractManagement(request: PutContractManagement.Request): PutContractManagement.Response<*> {
        requireAuthority(ContractAuthority.WRITE)
        val updated =
            contractService.update(request.path.code, request.body.consume())
                ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Contract not found")
        return PutContractManagement.Response200(updated.produce())
    }

    @PreAuthorize("hasAuthority('ContractAuthority.WRITE')")
    override suspend fun postContractService(request: PostContractService.Request): PostContractService.Response<*> {
        requireAuthority(ContractAuthority.WRITE)
        val created = contractService.create(request.body.consume())
        return PostContractService.Response200(created.produce())
    }

    @PreAuthorize("hasAuthority('ContractAuthority.WRITE')")
    override suspend fun putContractService(request: PutContractService.Request): PutContractService.Response<*> {
        requireAuthority(ContractAuthority.WRITE)
        val updated =
            contractService.update(request.path.code, request.body.consume())
                ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Contract not found")
        return PutContractService.Response200(updated.produce())
    }

    private fun requireAuthority(authority: ContractAuthority): User {
        val auth =
            SecurityContextHolder.getContext().authentication
                ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED)
        if (!auth.authorities.map { it.authority }.contains(authority.toName())) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN)
        }
        return userService.findByCode(auth.name)
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED)
    }

    private fun User.hasAuthority(authority: ContractAuthority): Boolean = authorities.contains(authority.toName())

    private fun GetContractAll.Queries.toPageable(): Pageable = PageRequest.of(page ?: 0, size ?: 20, parseSort(sort)).toDomain()
}
