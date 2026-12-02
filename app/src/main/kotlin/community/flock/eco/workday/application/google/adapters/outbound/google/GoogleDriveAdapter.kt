package community.flock.eco.workday.application.google.adapters.outbound.google

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.google.api.gax.core.CredentialsProvider
import com.google.api.services.drive.Drive
import com.google.api.services.drive.model.File
import com.google.api.services.drive.model.Permission
import com.google.auth.http.HttpCredentialsAdapter
import community.flock.eco.workday.application.google.domain.model.DriveFile
import community.flock.eco.workday.application.google.domain.ports.GoogleDrivePort

// Created by GoogleConfiguration, and only when the Google integration is enabled
class GoogleDriveAdapter(
    credentialsProvider: CredentialsProvider,
) : GoogleDrivePort {
    companion object {
        private const val FIELDS = "id, name, owners(permissionId, displayName, emailAddress), webViewLink"
    }

    private val drive: Drive =
        Drive
            .Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                GsonFactory.getDefaultInstance(),
                HttpCredentialsAdapter(credentialsProvider.credentials),
            ).setApplicationName("Workday")
            .build()

    override fun copyFile(
        fileId: String,
        title: String,
    ): DriveFile =
        drive
            .files()
            .copy(
                fileId,
                File().apply {
                    name = title
                    parents = listOf("root")
                },
            ).setSupportsTeamDrives(true)
            .setFields(FIELDS)
            .execute()
            .let { DriveFile(id = it.id, link = it.webViewLink, ownerEmails = it.owners.map { owner -> owner.emailAddress }) }

    override fun transferOwnership(
        fileId: String,
        email: String,
    ) {
        Permission()
            .apply {
                type = "user"
                role = "owner"
                emailAddress = email
            }.let {
                drive
                    .permissions()
                    .create(fileId, it)
                    .setSupportsAllDrives(true)
                    .setTransferOwnership(true)
                    .execute()
            }
    }

    override fun shareFile(
        fileId: String,
        email: String,
    ) {
        Permission()
            .apply {
                type = "user"
                role = "writer"
                emailAddress = email
            }.let {
                drive
                    .permissions()
                    .create(fileId, it)
                    .setSupportsAllDrives(true)
                    .execute()
            }
    }
}
