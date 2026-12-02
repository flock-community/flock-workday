package community.flock.eco.workday.application.user.adapters.inbound.controllers

import community.flock.eco.workday.api.endpoint.DeleteUserGroup
import community.flock.eco.workday.api.endpoint.GetUserGroupAll
import community.flock.eco.workday.api.endpoint.GetUserGroupByCode
import community.flock.eco.workday.api.endpoint.PostUserGroup
import community.flock.eco.workday.api.endpoint.PutUserGroup
import community.flock.eco.workday.application.common.adapters.inbound.mappers.toDomain
import community.flock.eco.workday.application.user.adapters.inbound.mappers.consume
import community.flock.eco.workday.application.user.adapters.inbound.mappers.produce
import community.flock.eco.workday.application.user.domain.services.UserGroupService
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.RestController

@RestController
class UserGroupApiController(
    private val userGroupService: UserGroupService,
) : GetUserGroupAll.Handler,
    GetUserGroupByCode.Handler,
    PostUserGroup.Handler,
    PutUserGroup.Handler,
    DeleteUserGroup.Handler {
    @PreAuthorize("hasAuthority('UserAuthority.READ')")
    override suspend fun getUserGroupAll(request: GetUserGroupAll.Request): GetUserGroupAll.Response<*> {
        val search = request.queries.search ?: ""
        val pageable =
            PageRequest.of(
                request.queries.page ?: 0,
                request.queries.size ?: 20,
                request.queries.sort?.toSort() ?: Sort.unsorted(),
            )
        val page = userGroupService.searchByName(search, pageable.toDomain())
        return GetUserGroupAll.Response200(
            body = page.content.map { it.produce() },
            xTotal = page.totalElements.toInt(),
        )
    }

    @PreAuthorize("hasAuthority('UserAuthority.READ')")
    override suspend fun getUserGroupByCode(request: GetUserGroupByCode.Request): GetUserGroupByCode.Response<*> {
        val group =
            userGroupService.findByCode(request.path.code)
                ?: error("UserGroup with code ${request.path.code} not found")
        return GetUserGroupByCode.Response200(group.produce())
    }

    @PreAuthorize("hasAuthority('UserAuthority.WRITE')")
    override suspend fun postUserGroup(request: PostUserGroup.Request): PostUserGroup.Response<*> {
        val group = userGroupService.create(request.body.consume())
        return PostUserGroup.Response200(group.produce())
    }

    @PreAuthorize("hasAuthority('UserAuthority.WRITE')")
    override suspend fun putUserGroup(request: PutUserGroup.Request): PutUserGroup.Response<*> {
        val group =
            userGroupService.update(request.path.code, request.body.consume())
                ?: error("UserGroup with code ${request.path.code} not found")
        return PutUserGroup.Response200(group.produce())
    }

    @PreAuthorize("hasAuthority('UserAuthority.WRITE')")
    override suspend fun deleteUserGroup(request: DeleteUserGroup.Request): DeleteUserGroup.Response<*> {
        userGroupService.delete(request.path.code)
        return DeleteUserGroup.Response200
    }

    private fun String.toSort(): Sort =
        split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .let { parts ->
                when {
                    parts.isEmpty() -> Sort.unsorted()
                    parts.size == 1 -> Sort.by(parts[0])
                    parts.last().equals("asc", ignoreCase = true) ->
                        Sort.by(Sort.Direction.ASC, *parts.dropLast(1).toTypedArray())
                    parts.last().equals("desc", ignoreCase = true) ->
                        Sort.by(Sort.Direction.DESC, *parts.dropLast(1).toTypedArray())
                    else -> Sort.by(*parts.toTypedArray())
                }
            }
}
