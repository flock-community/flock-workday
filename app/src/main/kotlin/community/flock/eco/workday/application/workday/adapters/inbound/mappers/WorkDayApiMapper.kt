package community.flock.eco.workday.application.workday.adapters.inbound.mappers

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.workday.domain.model.WorkDay
import community.flock.eco.workday.application.workday.domain.model.WorkDayAssignment
import community.flock.eco.workday.application.workday.domain.model.WorkDayClient
import community.flock.eco.workday.application.workday.domain.model.WorkDayForm
import community.flock.eco.workday.application.workday.domain.model.WorkDayPerson
import community.flock.eco.workday.application.workday.domain.model.WorkDayProject
import community.flock.eco.workday.application.workday.domain.model.WorkDaySheetForm
import community.flock.kmapper.mapper
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.api.model.Assignment as AssignmentApi
import community.flock.eco.workday.api.model.Client as ClientApi
import community.flock.eco.workday.api.model.Person as PersonApi
import community.flock.eco.workday.api.model.Project as ProjectApi
import community.flock.eco.workday.api.model.WorkDay as WorkDayApi
import community.flock.eco.workday.api.model.WorkDayForm as WorkDayFormApi
import community.flock.eco.workday.api.model.WorkDayFormStatus as WorkDayFormStatusApi
import community.flock.eco.workday.api.model.WorkDaySheet as WorkDaySheetApi
import community.flock.eco.workday.api.model.WorkDayStatus as WorkDayStatusApi

/** The assignment is shown as the assignment endpoints show it, without its total hours, costs and job. */
fun WorkDay.produce(): WorkDayApi =
    WorkDayApi(
        id = internalId,
        code = code,
        from = from.toString(),
        to = to.toString(),
        hours = hours,
        days = days,
        assignment = assignment.produce(),
        status = status.produce(),
        sheets = sheets.map { WorkDaySheetApi(name = it.name, file = it.file.toString()) },
        type = "WorkDay",
    )

/** As the assignment endpoints show an assignment, without its total hours, costs and job. */
private fun WorkDayAssignment.produce(): AssignmentApi =
    mapper {
        id = it.internalId
        from = it.from.toString()
        to = it.to?.toString()
        totalHours = null
        totalCosts = null
        client = it.client.produce()
        person = it.person.produce()
        project = it.project?.produce()
        job = null
    }

/** The person of an assignment, without address, user and photo. */
private fun WorkDayPerson.produce(): PersonApi =
    mapper {
        id = it.internalId
        uuid = it.uuid.toString()
        birthdate = it.birthdate?.toString()
        joinDate = it.joinDate?.toString()
        lastActiveAt = it.lastActiveAt?.toString()
        address = null
        user = null
        fullName = it.getFullName()
        photo = null
    }

private fun WorkDayClient.produce(): ClientApi = mapper { id = it.internalId }

private fun WorkDayProject.produce(): ProjectApi = mapper { id = it.internalId }

fun WorkDayFormApi.consume(): WorkDayForm =
    WorkDayForm(
        from = from?.let(LocalDate::parse) ?: error("from is required"),
        to = to?.let(LocalDate::parse) ?: error("to is required"),
        hours = hours ?: 0.0,
        days = days,
        status = status?.consume() ?: ApprovalStatus.REQUESTED,
        assignmentCode = assignmentCode ?: error("assignmentCode is required"),
        sheets =
            sheets?.map {
                WorkDaySheetForm(
                    name = it.name ?: "",
                    file = it.file?.let(UUID::fromString) ?: error("sheet file is required"),
                )
            } ?: emptyList(),
    )

private fun ApprovalStatus.produce(): WorkDayStatusApi =
    when (this) {
        ApprovalStatus.REQUESTED -> WorkDayStatusApi.REQUESTED
        ApprovalStatus.APPROVED -> WorkDayStatusApi.APPROVED
        ApprovalStatus.REJECTED -> WorkDayStatusApi.REJECTED
        ApprovalStatus.DONE -> WorkDayStatusApi.DONE
    }

private fun WorkDayFormStatusApi.consume(): ApprovalStatus =
    when (this) {
        WorkDayFormStatusApi.REQUESTED -> ApprovalStatus.REQUESTED
        WorkDayFormStatusApi.APPROVED -> ApprovalStatus.APPROVED
        WorkDayFormStatusApi.REJECTED -> ApprovalStatus.REJECTED
        WorkDayFormStatusApi.DONE -> ApprovalStatus.DONE
    }
