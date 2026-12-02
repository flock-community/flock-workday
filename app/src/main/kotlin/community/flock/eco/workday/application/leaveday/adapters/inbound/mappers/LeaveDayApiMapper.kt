package community.flock.eco.workday.application.leaveday.adapters.inbound.mappers

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDay
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayForm
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayType
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.api.model.LeaveDay as LeaveDayApi
import community.flock.eco.workday.api.model.LeaveDayForm as LeaveDayFormApi
import community.flock.eco.workday.api.model.LeaveDayFormStatus as LeaveDayFormStatusApi
import community.flock.eco.workday.api.model.LeaveDayFormType as LeaveDayFormTypeApi
import community.flock.eco.workday.api.model.LeaveDayStatus as LeaveDayStatusApi
import community.flock.eco.workday.api.model.LeaveDayType as LeaveDayTypeApi

fun LeaveDay.produce(): LeaveDayApi =
    LeaveDayApi(
        personId = person.uuid.toString(),
        id = internalId,
        code = code,
        from = from.toString(),
        to = to.toString(),
        hours = hours,
        days = days,
        description = description,
        type = type.produce(),
        status = status.produce(),
    )

fun LeaveDayFormApi.consume(): LeaveDayForm =
    LeaveDayForm(
        description = description ?: "",
        from = from?.let(LocalDate::parse) ?: error("from is required"),
        to = to?.let(LocalDate::parse) ?: error("to is required"),
        hours = hours ?: 0.0,
        days = days,
        status = status?.consume() ?: ApprovalStatus.REQUESTED,
        type = type?.consume() ?: LeaveDayType.HOLIDAY,
        personId = personId?.let(UUID::fromString) ?: UUID(0L, 0L),
    )

private fun LeaveDayType.produce(): LeaveDayTypeApi =
    when (this) {
        LeaveDayType.HOLIDAY -> LeaveDayTypeApi.HOLIDAY
        LeaveDayType.PLUSDAY -> LeaveDayTypeApi.PLUSDAY
        LeaveDayType.PAID_PARENTAL_LEAVE -> LeaveDayTypeApi.PAID_PARENTAL_LEAVE
        LeaveDayType.UNPAID_PARENTAL_LEAVE -> LeaveDayTypeApi.UNPAID_PARENTAL_LEAVE
        LeaveDayType.PAID_LEAVE -> LeaveDayTypeApi.PAID_LEAVE
    }

private fun LeaveDayFormTypeApi.consume(): LeaveDayType =
    when (this) {
        LeaveDayFormTypeApi.HOLIDAY -> LeaveDayType.HOLIDAY
        LeaveDayFormTypeApi.PLUSDAY -> LeaveDayType.PLUSDAY
        LeaveDayFormTypeApi.PAID_PARENTAL_LEAVE -> LeaveDayType.PAID_PARENTAL_LEAVE
        LeaveDayFormTypeApi.UNPAID_PARENTAL_LEAVE -> LeaveDayType.UNPAID_PARENTAL_LEAVE
        LeaveDayFormTypeApi.PAID_LEAVE -> LeaveDayType.PAID_LEAVE
    }

private fun ApprovalStatus.produce(): LeaveDayStatusApi =
    when (this) {
        ApprovalStatus.REQUESTED -> LeaveDayStatusApi.REQUESTED
        ApprovalStatus.APPROVED -> LeaveDayStatusApi.APPROVED
        ApprovalStatus.REJECTED -> LeaveDayStatusApi.REJECTED
        ApprovalStatus.DONE -> LeaveDayStatusApi.DONE
    }

private fun LeaveDayFormStatusApi.consume(): ApprovalStatus =
    when (this) {
        LeaveDayFormStatusApi.REQUESTED -> ApprovalStatus.REQUESTED
        LeaveDayFormStatusApi.APPROVED -> ApprovalStatus.APPROVED
        LeaveDayFormStatusApi.REJECTED -> ApprovalStatus.REJECTED
        LeaveDayFormStatusApi.DONE -> ApprovalStatus.DONE
    }
