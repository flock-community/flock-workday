package community.flock.eco.workday.application.cv.config

import community.flock.eco.workday.application.cv.adapters.outbound.database.CvPersistenceAdapter
import community.flock.eco.workday.application.cv.adapters.outbound.database.CvRevisionPersistenceAdapter
import community.flock.eco.workday.application.cv.adapters.outbound.database.CvTransactionAdapter
import community.flock.eco.workday.application.cv.adapters.outbound.images.CvImageAdapter
import community.flock.eco.workday.application.cv.adapters.outbound.pdf.CvPdfAdapter
import community.flock.eco.workday.application.cv.adapters.outbound.word.CvWordAdapter
import community.flock.eco.workday.application.cv.domain.services.CvDocumentService
import community.flock.eco.workday.application.cv.domain.services.CvService
import community.flock.eco.workday.application.logo.adapters.outbound.database.LogoPersistenceAdapter
import community.flock.eco.workday.application.person.adapters.outbound.database.PersonPersistenceAdapter
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class CvConfiguration {
    @Bean
    fun cvService(
        cvPersistenceAdapter: CvPersistenceAdapter,
        cvRevisionPersistenceAdapter: CvRevisionPersistenceAdapter,
        personPersistenceAdapter: PersonPersistenceAdapter,
        logoPersistenceAdapter: LogoPersistenceAdapter,
        cvTransactionAdapter: CvTransactionAdapter,
    ) = CvService(
        cvPersistenceAdapter,
        cvRevisionPersistenceAdapter,
        personPersistenceAdapter,
        logoPersistenceAdapter,
        cvTransactionAdapter,
    )

    @Bean
    fun cvDocumentService(
        logoPersistenceAdapter: LogoPersistenceAdapter,
        personPersistenceAdapter: PersonPersistenceAdapter,
        cvImageAdapter: CvImageAdapter,
        cvPdfAdapter: CvPdfAdapter,
        cvWordAdapter: CvWordAdapter,
    ) = CvDocumentService(logoPersistenceAdapter, personPersistenceAdapter, cvImageAdapter, cvPdfAdapter, cvWordAdapter)
}
