package community.flock.eco.workday.application.event.domain.model

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import java.time.LocalDate
import java.util.UUID

/** An internal contract as the event slice knows it: whether it gives [personUuid] hack time from [from] up to [to]. */
data class HackTimeContract(
    val personUuid: UUID,
    val from: LocalDate,
    val to: LocalDate?,
    val hackTimeBudget: Int,
)

/** Leave of [personUuid] as the event slice knows it; [holiday] tells holiday apart from other leave. */
data class EventLeaveDay(
    val personUuid: UUID,
    val holiday: Boolean,
    val status: ApprovalStatus,
    val from: LocalDate,
    val to: LocalDate,
    val hours: Double,
    val days: List<Double>?,
)

/** Sickness of [personUuid] as the event slice knows it; the person, period and status may be missing. */
data class EventSickDay(
    val personUuid: UUID?,
    val status: ApprovalStatus?,
    val from: LocalDate?,
    val to: LocalDate?,
    val hours: Double,
    val days: List<Double>?,
)
