package community.flock.eco.workday.application.job.adapters.inbound.controllers

import community.flock.eco.workday.api.endpoint.DeleteJob
import community.flock.eco.workday.api.endpoint.GetJobAll
import community.flock.eco.workday.api.endpoint.GetJobByCode
import community.flock.eco.workday.api.endpoint.PostJob
import community.flock.eco.workday.api.endpoint.PutJob
import community.flock.eco.workday.api.model.Error
import community.flock.eco.workday.application.common.adapters.inbound.controllers.WirespecRequestBodyAdvice
import community.flock.eco.workday.application.common.adapters.inbound.mappers.parseSort
import community.flock.eco.workday.application.common.adapters.inbound.mappers.toDomain
import community.flock.eco.workday.application.job.adapters.inbound.mappers.produce
import community.flock.eco.workday.application.job.domain.model.JobForm
import community.flock.eco.workday.application.job.domain.model.JobInvalidInputException
import community.flock.eco.workday.application.job.domain.services.JobService
import community.flock.wirespec.kotlin.Wirespec
import org.springframework.data.domain.PageRequest
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.RestController
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import community.flock.eco.workday.api.model.JobForm as JobFormApi

@RestController
class JobController(
    private val jobService: JobService,
) : GetJobAll.Handler,
    GetJobByCode.Handler,
    PostJob.Handler,
    PutJob.Handler,
    DeleteJob.Handler {
    @PreAuthorize("hasAuthority('JobAuthority.READ')")
    override suspend fun getJobAll(request: GetJobAll.Request): GetJobAll.Response<*> {
        val q = request.queries
        val page = jobService.findAll(PageRequest.of(q.page ?: 0, q.size ?: 20, parseSort(q.sort?.split(","))).toDomain())
        return GetJobAll.Response200(
            body = page.content.map { it.produce() },
            xTotal = page.totalElements.toInt(),
        )
    }

    @PreAuthorize("hasAuthority('JobAuthority.READ')")
    override suspend fun getJobByCode(request: GetJobByCode.Request): GetJobByCode.Response<*> =
        jobService
            .findByCode(request.path.code)
            ?.let { GetJobByCode.Response200(it.produce()) }
            ?: GetJobByCode.Response404(Error("Job not found"))

    @PreAuthorize("hasAuthority('JobAuthority.WRITE')")
    override suspend fun postJob(request: PostJob.Request): PostJob.Response<*> =
        try {
            PostJob.Response200(jobService.create(request.body.internalize()).produce())
        } catch (e: JobInvalidInputException) {
            PostJob.Response400(Error(e.message))
        }

    @PreAuthorize("hasAuthority('JobAuthority.WRITE')")
    override suspend fun putJob(request: PutJob.Request): PutJob.Response<*> =
        try {
            jobService
                .update(request.path.code, request.body.internalize())
                ?.let { PutJob.Response200(it.produce()) }
                ?: PutJob.Response404(Error("Job not found"))
        } catch (e: JobInvalidInputException) {
            PutJob.Response400(Error(e.message))
        }

    @PreAuthorize("hasAuthority('JobAuthority.ADMIN')")
    override suspend fun deleteJob(request: DeleteJob.Request): DeleteJob.Response<*> {
        jobService.deleteByCode(request.path.code)
        return DeleteJob.Response204
    }

    /**
     * The contract (jobs.ws) states which fields are required and what their values
     * look like; a body that misses a required field never gets here (see
     * [WirespecRequestBodyAdvice]), the refined types are checked here.
     */
    private fun JobFormApi.internalize(): JobForm =
        JobForm(
            title = title.validated("title").value.trim(),
            description = description.validated("description").value.trim(),
            startDate = startDate?.validated("startDate")?.toLocalDate("startDate"),
            endDate = endDate?.validated("endDate")?.toLocalDate("endDate"),
            rate = rate,
            clientCode = clientCode?.takeIf { it.isNotBlank() },
            // Optional: a blank reference is no reference
            reference =
                reference
                    ?.takeIf { it.value.isNotBlank() }
                    ?.validated("reference")
                    ?.value
                    ?.trim(),
            deadline = deadline?.validated("deadline")?.toInstant("deadline"),
            assignmentCode = assignmentCode?.takeIf { it.isNotBlank() },
            cvCode = cvCode?.takeIf { it.isNotBlank() },
        )

    /** The pattern fixes the shape, the calendar decides whether 2024-13-45 exists. */
    private fun Wirespec.Refined<String>.toLocalDate(field: String): LocalDate =
        runCatching { LocalDate.parse(value) }.getOrElse { throw JobInvalidInputException("$field is not a valid date") }

    /** The pattern fixes the shape (with an offset, so the moment is exact), the calendar decides whether it exists. */
    private fun Wirespec.Refined<String>.toInstant(field: String): Instant =
        runCatching { OffsetDateTime.parse(value).toInstant() }
            .getOrElse { throw JobInvalidInputException("$field is not a valid date and time") }

    /** Applies the refined type's pattern from the contract; a violation is a 400 with the field name. */
    private fun <T : Wirespec.Refined<String>> T.validated(field: String): T =
        when {
            validate() -> this
            value.isBlank() -> throw JobInvalidInputException("$field is required")
            else -> throw JobInvalidInputException("$field is invalid")
        }
}
