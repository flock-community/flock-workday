package community.flock.eco.workday.application.sickday.adapters.inbound.mappers

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.sickday.domain.model.SickDay
import community.flock.eco.workday.application.sickday.domain.model.SickDayForm
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.api.model.SickDay as SickDayApi
import community.flock.eco.workday.api.model.SickDayForm as SickDayFormApi
import community.flock.eco.workday.api.model.SickDayFormStatus as SickDayFormStatusApi
import community.flock.eco.workday.api.model.SickDayStatus as SickDayStatusApi

fun SickDay.produce(): SickDayApi =
    SickDayApi(
        personId = person?.uuid?.toString(),
        id = internalId,
        code = code,
        from = from?.toString(),
        to = to?.toString(),
        hours = hours,
        days = days,
        description = description,
        status = status?.produce(),
        type = "SickDay",
    )

fun SickDayFormApi.consume(): SickDayForm =
    SickDayForm(
        from = from?.let(LocalDate::parse) ?: error("from is required"),
        to = to?.let(LocalDate::parse) ?: error("to is required"),
        hours = hours ?: 0.0,
        days = days ?: emptyList(),
        status = status?.consume() ?: ApprovalStatus.REQUESTED,
        description = description,
        personId = personId?.let(UUID::fromString) ?: UUID(0L, 0L),
    )

private fun ApprovalStatus.produce(): SickDayStatusApi =
    when (this) {
        ApprovalStatus.REQUESTED -> SickDayStatusApi.REQUESTED
        ApprovalStatus.APPROVED -> SickDayStatusApi.APPROVED
        ApprovalStatus.REJECTED -> SickDayStatusApi.REJECTED
        ApprovalStatus.DONE -> SickDayStatusApi.DONE
    }

private fun SickDayFormStatusApi.consume(): ApprovalStatus =
    when (this) {
        SickDayFormStatusApi.REQUESTED -> ApprovalStatus.REQUESTED
        SickDayFormStatusApi.APPROVED -> ApprovalStatus.APPROVED
        SickDayFormStatusApi.REJECTED -> ApprovalStatus.REJECTED
        SickDayFormStatusApi.DONE -> ApprovalStatus.DONE
    }
