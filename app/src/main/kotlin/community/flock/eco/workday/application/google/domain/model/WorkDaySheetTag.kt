package community.flock.eco.workday.application.google.domain.model

/** The tags in the sheet template that an export replaces. */
enum class WorkDaySheetTag(
    val value: String,
) {
    WEEK_TABLE("#{weekTable}"),
    FROM_DATE("#{fromDate}"),
    TO_DATE("#{toDate}"),
    MONTH("#{month}"),
    ASSIGNMENT_DEVELOPER_FULL_NAME("#{personFullName}"),
    ASSIGNMENT_CLIENT_NAME("#{assignmentClientName}"),
    ASSIGNMENT_CLIENT_CODE("#{assignmentClientId}"),
    ASSIGNMENT_DEVELOPER_ROLE("#{assignmentDeveloperRole}"),
    ASSIGNMENT_CONTRACT_DATE_FROM("#{assignmentDateFrom}"),
    ASSIGNMENT_CONTRACT_DATE_TO("#{assignmentDateTo}"),
    EXPORT_DATE("#{exportDate}"),
}
