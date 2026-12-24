package community.flock.eco.workday.application.expense.adapters.outbound.audit

import community.flock.eco.workday.application.audit.domain.services.AuditService
import community.flock.eco.workday.application.expense.domain.model.CostExpense
import community.flock.eco.workday.application.expense.domain.model.Expense
import community.flock.eco.workday.application.expense.domain.model.TravelExpense
import community.flock.eco.workday.application.expense.domain.ports.AuditPort
import org.springframework.stereotype.Component

// The expense slice reports its changes to the domain service of the audit slice
@Component
class ExpenseAuditAdapter(
    private val auditService: AuditService,
) : AuditPort {
    override fun record(
        old: Expense<*>?,
        new: Expense<*>?,
    ) {
        val item = new ?: old ?: return
        auditService.record(type = item.auditType(), id = item.id.toString(), old = old, new = new)
    }

    private fun Expense<*>.auditType(): String =
        when (this) {
            is CostExpense -> "EXPENSE_COST"
            is TravelExpense -> "EXPENSE_TRAVEL"
        }
}
