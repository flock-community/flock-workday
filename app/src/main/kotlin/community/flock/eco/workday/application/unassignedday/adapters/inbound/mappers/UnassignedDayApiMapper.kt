package community.flock.eco.workday.application.unassignedday.adapters.inbound.mappers

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.unassignedday.domain.model.UnassignedDay
import community.flock.eco.workday.application.unassignedday.domain.model.UnassignedDayForm
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.api.model.UnassignedDay as UnassignedDayApi
import community.flock.eco.workday.api.model.UnassignedDayForm as UnassignedDayFormApi
import community.flock.eco.workday.api.model.UnassignedDayStatus as UnassignedDayStatusApi

fun UnassignedDay.produce(): UnassignedDayApi =
    UnassignedDayApi(
        id = internalId,
        code = code,
        personId = person.uuid.toString(),
        from = from.toString(),
        to = to.toString(),
        hours = hours,
        days = days,
        description = description,
        status = status.produce(),
    )

fun UnassignedDayFormApi.consume(): UnassignedDayForm =
    UnassignedDayForm(
        from = LocalDate.parse(from),
        to = LocalDate.parse(to),
        hours = hours,
        days = days,
        description = description,
        status = status?.consume() ?: ApprovalStatus.REQUESTED,
        personId = UUID.fromString(personId),
    )

private fun ApprovalStatus.produce(): UnassignedDayStatusApi =
    when (this) {
        ApprovalStatus.REQUESTED -> UnassignedDayStatusApi.REQUESTED
        ApprovalStatus.APPROVED -> UnassignedDayStatusApi.APPROVED
        ApprovalStatus.REJECTED -> UnassignedDayStatusApi.REJECTED
        ApprovalStatus.DONE -> UnassignedDayStatusApi.DONE
    }

private fun UnassignedDayStatusApi.consume(): ApprovalStatus =
    when (this) {
        UnassignedDayStatusApi.REQUESTED -> ApprovalStatus.REQUESTED
        UnassignedDayStatusApi.APPROVED -> ApprovalStatus.APPROVED
        UnassignedDayStatusApi.REJECTED -> ApprovalStatus.REJECTED
        UnassignedDayStatusApi.DONE -> ApprovalStatus.DONE
    }
