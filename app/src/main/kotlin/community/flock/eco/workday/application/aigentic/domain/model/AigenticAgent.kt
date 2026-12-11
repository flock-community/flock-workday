package community.flock.eco.workday.application.aigentic.domain.model

/** The agents of the aigentic slice. [key] names an agent outside the code, such as in the audit trail of a password it used. */
enum class AigenticAgent(
    val key: String,
) {
    /** Sorts the email in the inbox into assignments, recruitment, hours, contracts and other mail, and labels it in Gmail. */
    INBOX_CLASSIFIER("inbox-classifier"),

    /** Turns an assignment email into a job, with what the browser agent reads behind the links of the email. */
    ASSIGNMENT("assignment"),

    /** Opens a link for the other agents and reads it, logged in with the password of that website. */
    BROWSER("browser"),
}
