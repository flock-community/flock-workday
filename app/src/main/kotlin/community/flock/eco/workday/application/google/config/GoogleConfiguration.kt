package community.flock.eco.workday.application.google.config

import com.google.api.gax.core.CredentialsProvider
import community.flock.eco.workday.application.google.adapters.outbound.google.GoogleDriveAdapter
import community.flock.eco.workday.application.google.adapters.outbound.google.GoogleSheetsAdapter
import community.flock.eco.workday.application.google.domain.services.WorkDayExportService
import community.flock.eco.workday.application.user.adapters.outbound.database.UserPersistenceAdapter
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

// GoogleExportController has the same condition
@Configuration
@ConditionalOnProperty(
    prefix = "flock.eco.workday.google",
    name = ["enabled"],
    havingValue = "true",
    matchIfMissing = true,
)
class GoogleConfiguration {
    @Bean
    fun googleDriveAdapter(credentialsProvider: CredentialsProvider): GoogleDriveAdapter = GoogleDriveAdapter(credentialsProvider)

    @Bean
    fun googleSheetsAdapter(credentialsProvider: CredentialsProvider): GoogleSheetsAdapter = GoogleSheetsAdapter(credentialsProvider)

    @Bean
    fun workDayExportService(
        googleDriveAdapter: GoogleDriveAdapter,
        googleSheetsAdapter: GoogleSheetsAdapter,
        userPersistenceAdapter: UserPersistenceAdapter,
        @Value("\${google.drive.sheets.workday.templateId}") templateId: String,
    ): WorkDayExportService =
        WorkDayExportService(
            drive = googleDriveAdapter,
            sheets = googleSheetsAdapter,
            userRepository = userPersistenceAdapter,
            templateId = templateId,
        )
}
