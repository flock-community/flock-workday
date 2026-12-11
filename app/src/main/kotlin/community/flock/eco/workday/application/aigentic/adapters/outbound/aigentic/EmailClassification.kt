package community.flock.eco.workday.application.aigentic.adapters.outbound.aigentic

import community.flock.aigentic.core.annotations.AigenticParameter
import community.flock.eco.workday.application.aigentic.domain.model.EmailCategory

@AigenticParameter
data class EmailClassification(
    val category: EmailCategory,
)
