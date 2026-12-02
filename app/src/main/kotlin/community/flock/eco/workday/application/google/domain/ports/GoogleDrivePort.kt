package community.flock.eco.workday.application.google.domain.ports

import community.flock.eco.workday.application.google.domain.model.DriveFile

interface GoogleDrivePort {
    /** Copies the file [fileId] to a new file named [title]. */
    fun copyFile(
        fileId: String,
        title: String,
    ): DriveFile

    /** Makes [email] the owner of the file. */
    fun transferOwnership(
        fileId: String,
        email: String,
    )

    /** Lets [email] edit the file. */
    fun shareFile(
        fileId: String,
        email: String,
    )
}
