package community.flock.eco.workday.application.aigentic.adapters.outbound.database.model

import jakarta.persistence.Column
import jakarta.persistence.Embeddable
import java.io.Serializable

@Embeddable
data class ProcessedEmailId(
    @Column(name = "message_id")
    val value: String,
) : Serializable
