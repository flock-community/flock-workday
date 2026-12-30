package community.flock.eco.workday.application.assignment.domain.model

import java.time.LocalDate
import java.util.UUID

data class AssignmentForm(
    val personId: UUID,
    val clientCode: String,
    val projectCode: String? = null,
    val hourlyRate: Double,
    val hoursPerWeek: Int,
    val role: String?,
    val from: LocalDate,
    val to: LocalDate?,
    val jobCode: String? = null,
)
