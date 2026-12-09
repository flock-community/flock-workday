package community.flock.eco.workday.application.inbox.adapters.outbound.aigentic

import community.flock.aigentic.core.annotations.AigenticParameter
import community.flock.eco.workday.application.inbox.domain.model.EmailCategory

@AigenticParameter
data class EmailClassification(
    val category: EmailCategory,
)
