package community.flock.eco.workday.application.aigentic.domain.model

enum class EmailCategory(
    val label: String?,
) {
    JOB("Job"),
    RECRUITMENT("Recruitment"),
    HOURS("Hours"),
    CONTRACTS("Contracts"),
    OTHER(null),
}
