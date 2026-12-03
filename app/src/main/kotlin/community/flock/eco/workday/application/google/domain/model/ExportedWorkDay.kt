package community.flock.eco.workday.application.google.domain.model

import java.time.LocalDate

/**
 * A work day as the export to a sheet uses it: the hours of [days] from [from] up to and including [to],
 * worked by [personFullName] on an assignment for a client, which ran from [assignmentFrom] up to and
 * including [assignmentTo] (open-ended when null).
 */
data class ExportedWorkDay(
    val code: String,
    val from: LocalDate,
    val to: LocalDate,
    val days: List<Double>?,
    val personFullName: String,
    val personLastname: String,
    /** The code of the user of the person, if they have one. */
    val personUserCode: String?,
    val clientName: String,
    val clientCode: String,
    val role: String?,
    val assignmentFrom: LocalDate,
    val assignmentTo: LocalDate?,
) {
    /** Whether the work day is of the person who is the user with [userCode]. */
    fun isOfUser(userCode: String): Boolean = personUserCode == userCode
}
