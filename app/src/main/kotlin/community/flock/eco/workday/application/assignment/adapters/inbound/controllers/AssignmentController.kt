package community.flock.eco.workday.application.assignment.adapters.inbound.controllers

import community.flock.eco.workday.api.endpoint.DeleteAssignment
import community.flock.eco.workday.api.endpoint.GetAssignmentAll
import community.flock.eco.workday.api.endpoint.GetAssignmentByCode
import community.flock.eco.workday.api.endpoint.PostAssignment
import community.flock.eco.workday.api.endpoint.PutAssignment
import community.flock.eco.workday.application.assignment.adapters.inbound.mappers.consume
import community.flock.eco.workday.application.assignment.adapters.inbound.mappers.produce
import community.flock.eco.workday.application.assignment.authority.AssignmentAuthority
import community.flock.eco.workday.application.assignment.domain.model.Assignment
import community.flock.eco.workday.application.assignment.domain.model.AssignmentPaging
import community.flock.eco.workday.application.assignment.domain.services.AssignmentService
import community.flock.eco.workday.application.common.adapters.inbound.mappers.parseSort
import community.flock.eco.workday.application.common.domain.model.Direction
import community.flock.eco.workday.application.common.domain.model.Sort
import community.flock.eco.workday.application.user.domain.model.User
import community.flock.eco.workday.application.user.domain.services.UserService
import community.flock.eco.workday.application.workday.domain.services.WorkDayService
import org.springframework.http.HttpStatus
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.api.model.Assignment as AssignmentApi
import org.springframework.data.domain.Sort as SpringSort

@RestController
class AssignmentController(
    private val userService: UserService,
    private val assignmentService: AssignmentService,
    private val workDayService: WorkDayService,
) : GetAssignmentAll.Handler,
    GetAssignmentByCode.Handler,
    PostAssignment.Handler,
    PutAssignment.Handler,
    DeleteAssignment.Handler {
    @PreAuthorize("hasAuthority('AssignmentAuthority.READ')")
    override suspend fun getAssignmentAll(request: GetAssignmentAll.Request): GetAssignmentAll.Response<*> {
        val user = requireAuthority(AssignmentAuthority.READ)
        val q = request.queries
        val paging = q.toPaging()

        val to = q.to?.let(LocalDate::parse)
        val personId = q.personId?.let(UUID::fromString)
        val isAdmin = user.hasAuthority(AssignmentAuthority.ADMIN)

        val page =
            when {
                to != null -> assignmentService.findAllByToAfterOrToNull(to, paging)
                isAdmin && personId != null -> assignmentService.findAllByPersonUuid(personId, paging)
                isAdmin && q.projectCode != null -> assignmentService.findByProjectCode(q.projectCode, paging)
                else -> assignmentService.findAllByPersonUserCode(user.code, paging)
            }

        return GetAssignmentAll.Response200(
            body =
                page.content
                    .map { it.applyHourlyRate(isAdmin) }
                    .map { it.externalize(includeHours = to == null) },
            xTotal = page.totalElements.toInt(),
        )
    }

    @PreAuthorize("hasAuthority('AssignmentAuthority.READ')")
    override suspend fun getAssignmentByCode(request: GetAssignmentByCode.Request): GetAssignmentByCode.Response<*> {
        val user = requireAuthority(AssignmentAuthority.READ)
        val assignment =
            assignmentService.findByCode(request.path.code)
                ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Assignment not found")
        val canEdit = user.hasAuthority(AssignmentAuthority.WRITE)
        val visible = if (canEdit) assignment else assignment.copy(hourlyRate = 0.0)
        return GetAssignmentByCode.Response200(visible.externalize(includeHours = false))
    }

    @PreAuthorize("hasAuthority('AssignmentAuthority.WRITE')")
    override suspend fun postAssignment(request: PostAssignment.Request): PostAssignment.Response<*> {
        val user = requireAuthority(AssignmentAuthority.WRITE)
        val isAdmin = user.hasAuthority(AssignmentAuthority.ADMIN)
        val form = request.body.consume()
        val personId = if (isAdmin) form.personId else UUID.fromString(user.code)
        val created = assignmentService.create(form.copy(personId = personId))
        return PostAssignment.Response200(created.externalize(includeHours = false))
    }

    @PreAuthorize("hasAuthority('AssignmentAuthority.WRITE')")
    override suspend fun putAssignment(request: PutAssignment.Request): PutAssignment.Response<*> {
        requireAuthority(AssignmentAuthority.WRITE)
        val updated =
            assignmentService.update(request.path.code, request.body.consume())
                ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "Assignment not found")
        return PutAssignment.Response200(updated.externalize(includeHours = false))
    }

    @PreAuthorize("hasAuthority('AssignmentAuthority.ADMIN')")
    override suspend fun deleteAssignment(request: DeleteAssignment.Request): DeleteAssignment.Response<*> {
        requireAuthority(AssignmentAuthority.ADMIN)
        assignmentService.deleteByCode(request.path.code)
        return DeleteAssignment.Response204
    }

    private fun requireAuthority(authority: AssignmentAuthority): User {
        val auth =
            SecurityContextHolder.getContext().authentication
                ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED)
        if (!auth.authorities.map { it.authority }.contains(authority.toName())) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN)
        }
        return userService.findByCode(auth.name)
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED)
    }

    private fun User.hasAuthority(authority: AssignmentAuthority): Boolean = authorities.contains(authority.toName())

    private fun Assignment.applyHourlyRate(isAdmin: Boolean): Assignment = if (isAdmin) this else copy(hourlyRate = 0.0)

    private fun Assignment.externalize(includeHours: Boolean): AssignmentApi =
        produce(totalHours = if (includeHours) workDayService.getTotalHoursByAssignmentId(internalId) else null)

    // Without paging parameters the caller wants every assignment (e.g. the assignment selector),
    // so don't silently cut the list off at a default page size.
    private fun GetAssignmentAll.Queries.toPaging(): AssignmentPaging =
        if (page == null && size == null) {
            AssignmentPaging.Unpaged(parseSort(sort).toDomain())
        } else {
            AssignmentPaging.Paged(page ?: 0, size ?: 20, parseSort(sort).toDomain())
        }

    private fun SpringSort.toDomain(): List<Sort> =
        toList().map {
            Sort(
                property = it.property,
                direction = if (it.isAscending) Direction.ASC else Direction.DESC,
            )
        }
}
