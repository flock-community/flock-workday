package community.flock.eco.workday.application.event.domain.model

import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.application.common.domain.model.Event as DomainEvent

/**
 * A hack day someone missed because of holiday or sickness still costs them hack budget.
 * Per hack day date the absence counts up to the hours of the hack day itself.
 */
data class HackDayAbsence(
    val event: Event,
    val date: LocalDate,
    val personId: UUID,
    val holidayHours: BigDecimal,
    val sickHours: BigDecimal,
)

/** Why a hack day someone did not attend still counts against their hack budget. */
enum class HackDayAbsenceReason {
    HOLIDAY,
    SICK,
}

/** A holiday, sick day or hack day sign-up of this person in this period was created or changed. */
data class AbsenceChanged(
    val personId: UUID,
    val from: LocalDate,
    val to: LocalDate,
) : DomainEvent

fun Iterable<HackDayAbsence>.holidayHours(): BigDecimal = fold(BigDecimal.ZERO) { acc, it -> acc + it.holidayHours }

fun Iterable<HackDayAbsence>.sickHours(): BigDecimal = fold(BigDecimal.ZERO) { acc, it -> acc + it.sickHours }
