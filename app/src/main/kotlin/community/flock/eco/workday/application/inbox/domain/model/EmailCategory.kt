package community.flock.eco.workday.application.inbox.domain.model

enum class EmailCategory(
    val label: String?,
) {
    ASSIGNMENT("Assignment"),
    RECRUITMENT("Recruitment"),
    HOURS("Hours"),
    CONTRACTS("Contracts"),
    OTHER(null),
}
