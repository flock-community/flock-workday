package community.flock.eco.workday.application.google.domain.model

/** A file in Google Drive: [link] opens it in the browser. */
data class DriveFile(
    val id: String,
    val link: String,
    val ownerEmails: List<String>,
)
