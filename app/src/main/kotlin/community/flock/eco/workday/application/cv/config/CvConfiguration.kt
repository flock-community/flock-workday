package community.flock.eco.workday.application.cv.config

import community.flock.eco.workday.application.cv.adapters.outbound.audit.CvAuditAdapter
import community.flock.eco.workday.application.cv.adapters.outbound.database.CvPersistenceAdapter
import community.flock.eco.workday.application.cv.adapters.outbound.database.CvRevisionPersistenceAdapter
import community.flock.eco.workday.application.cv.adapters.outbound.database.CvTransactionAdapter
import community.flock.eco.workday.application.cv.adapters.outbound.images.CvImageAdapter
import community.flock.eco.workday.application.cv.adapters.outbound.job.CvJobAdapter
import community.flock.eco.workday.application.cv.adapters.outbound.logo.CvLogoAdapter
import community.flock.eco.workday.application.cv.adapters.outbound.pdf.CvPdfAdapter
import community.flock.eco.workday.application.cv.adapters.outbound.person.CvPersonAdapter
import community.flock.eco.workday.application.cv.adapters.outbound.word.CvWordAdapter
import community.flock.eco.workday.application.cv.domain.services.CvDocumentService
import community.flock.eco.workday.application.cv.domain.services.CvService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class CvConfiguration {
    @Bean
    fun cvService(
        cvPersistenceAdapter: CvPersistenceAdapter,
        cvRevisionPersistenceAdapter: CvRevisionPersistenceAdapter,
        cvPersonAdapter: CvPersonAdapter,
        cvLogoAdapter: CvLogoAdapter,
        cvJobAdapter: CvJobAdapter,
        cvTransactionAdapter: CvTransactionAdapter,
        cvAuditAdapter: CvAuditAdapter,
    ) = CvService(
        cvPersistenceAdapter,
        cvRevisionPersistenceAdapter,
        cvPersonAdapter,
        cvLogoAdapter,
        cvJobAdapter,
        cvTransactionAdapter,
        cvAuditAdapter,
    )

    @Bean
    fun cvDocumentService(
        cvLogoAdapter: CvLogoAdapter,
        cvPersonAdapter: CvPersonAdapter,
        cvImageAdapter: CvImageAdapter,
        cvPdfAdapter: CvPdfAdapter,
        cvWordAdapter: CvWordAdapter,
    ) = CvDocumentService(cvLogoAdapter, cvPersonAdapter, cvImageAdapter, cvPdfAdapter, cvWordAdapter)
}
