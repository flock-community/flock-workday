package community.flock.eco.workday.application.expense.adapters.outbound.database.model

import jakarta.persistence.Embeddable
import java.util.UUID

/** A file of a cost expense, such as a receipt: its name and the id it is stored under. */
@Embeddable
class CostExpenseFile(
    val name: String,
    val file: UUID,
)
