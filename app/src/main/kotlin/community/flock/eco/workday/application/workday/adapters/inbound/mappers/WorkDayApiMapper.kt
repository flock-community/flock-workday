package community.flock.eco.workday.application.workday.adapters.inbound.mappers

import community.flock.eco.workday.application.assignment.adapters.inbound.mappers.produce
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.workday.domain.model.WorkDay
import community.flock.eco.workday.application.workday.domain.model.WorkDayForm
import community.flock.eco.workday.application.workday.domain.model.WorkDaySheetForm
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.api.model.WorkDay as WorkDayApi
import community.flock.eco.workday.api.model.WorkDayForm as WorkDayFormApi
import community.flock.eco.workday.api.model.WorkDayFormStatus as WorkDayFormStatusApi
import community.flock.eco.workday.api.model.WorkDaySheet as WorkDaySheetApi
import community.flock.eco.workday.api.model.WorkDayStatus as WorkDayStatusApi

/** The assignment is shown as the assignment endpoints show it, without its total hours and costs. */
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
