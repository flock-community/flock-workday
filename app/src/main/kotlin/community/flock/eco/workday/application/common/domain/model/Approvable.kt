package community.flock.eco.workday.application.common.domain.model

interface Approvable<T : ApprovalStatus> {
    val status: T
}
