package community.flock.eco.workday.application.aigentic.domain.model

/**
 * The agents of the aigentic slice. [key] names an agent outside the code: in the password
 * manager, where the owner of a login grants it to the agents that may use it ([usesLogins]),
 * and in the audit trail of that login.
 */
enum class AigenticAgent(
    val key: String,
    val title: String,
    val description: String,
    val usesLogins: Boolean,
) {
    INBOX_CLASSIFIER(
        key = "inbox-classifier",
        title = "Inbox classifier",
        description = "Sorts the email in the inbox into assignments, recruitment, hours, contracts and other mail, and labels it in Gmail",
        usesLogins = false,
    ),
    ASSIGNMENT(
        key = "assignment",
        title = "Assignment agent",
        description = "Turns an assignment email into a job, with what it reads on the websites the email links to",
        usesLogins = false,
    ),
    STEDIN_VMS(
        key = "stedin-vms",
        title = "Stedin VMS agent",
        description = "Logs into the Stedin VMS (stedin-vms.my.site.com) to read the details of a Stedin request",
        usesLogins = true,
    ),
}
