package community.flock.eco.workday.application.job.domain.model

import java.time.Instant
import java.time.LocalDate

data class JobForm(
    val title: String,
    val description: String,
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    val rate: Double? = null,
    val clientCode: String? = null,
    val reference: String? = null,
    val deadline: Instant? = null,
    val assignmentCode: String? = null,
    val cvCode: String? = null,
)
