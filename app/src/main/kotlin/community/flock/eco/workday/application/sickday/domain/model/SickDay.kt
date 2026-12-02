package community.flock.eco.workday.application.sickday.domain.model

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.person.domain.model.Person
import java.time.LocalDate

/**
 * Sickness of [person] from [from] up to and including [to], for [hours] hours in total. [days]
 * holds the hours of each day of that period; when it is null the hours are spread evenly.
 *
 * Every sick day the service saves has a person, a period and a status. They are nullable because
 * the database does not require them, and a sick day that lacks one is still listed.
 */
data class SickDay(
    val internalId: Long,
    val code: String,
    val from: LocalDate?,
    val to: LocalDate?,
    val hours: Double,
    val days: List<Double>?,
    val description: String?,
    val status: ApprovalStatus?,
    val person: Person?,
)
