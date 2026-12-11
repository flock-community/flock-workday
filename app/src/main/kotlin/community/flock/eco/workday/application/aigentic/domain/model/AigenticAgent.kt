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
        description = "Turns an assignment email into a job, with what the browser agent reads behind the links of the email",
        usesLogins = false,
    ),
    BROWSER(
        key = "browser",
        title = "Browser agent",
        description =
            "Opens a link for the other agents and reads it, logged in with the login granted to it for that website. " +
                "It stays on the website of the link and only looks: it does not offer, send or change anything",
        usesLogins = true,
    ),
}
