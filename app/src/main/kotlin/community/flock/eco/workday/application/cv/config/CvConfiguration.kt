package community.flock.eco.workday.application.cv.config

import community.flock.eco.workday.application.cv.adapters.outbound.database.CvPersistenceAdapter
import community.flock.eco.workday.application.cv.adapters.outbound.database.CvRevisionPersistenceAdapter
import community.flock.eco.workday.application.cv.adapters.outbound.database.CvTransactionAdapter
import community.flock.eco.workday.application.cv.adapters.outbound.images.CvImageAdapter
import community.flock.eco.workday.application.cv.adapters.outbound.pdf.CvPdfAdapter
import community.flock.eco.workday.application.cv.adapters.outbound.word.CvWordAdapter
import community.flock.eco.workday.application.cv.domain.services.CvDocumentService
import community.flock.eco.workday.application.cv.domain.services.CvService
import community.flock.eco.workday.application.logo.domain.services.LogoService
import community.flock.eco.workday.application.person.domain.services.PersonService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class CvConfiguration {
    @Bean
    fun cvService(
        cvPersistenceAdapter: CvPersistenceAdapter,
        cvRevisionPersistenceAdapter: CvRevisionPersistenceAdapter,
        personService: PersonService,
        logoService: LogoService,
        cvTransactionAdapter: CvTransactionAdapter,
    ) = CvService(
        cvPersistenceAdapter,
        cvRevisionPersistenceAdapter,
        personService,
        logoService,
        cvTransactionAdapter,
    )

    @Bean
    fun cvDocumentService(
        logoService: LogoService,
        personService: PersonService,
        cvImageAdapter: CvImageAdapter,
        cvPdfAdapter: CvPdfAdapter,
        cvWordAdapter: CvWordAdapter,
    ) = CvDocumentService(logoService, personService, cvImageAdapter, cvPdfAdapter, cvWordAdapter)
}
