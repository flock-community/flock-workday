package community.flock.eco.workday.application.document.config

import community.flock.eco.workday.application.document.domain.ports.DocumentStoragePort
import community.flock.eco.workday.application.document.domain.services.DocumentService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class DocumentConfiguration {
    // The port and not an adapter: which storage adapter exists depends on flock.eco.workday.google.enabled
    @Bean
    fun documentService(documentStorage: DocumentStoragePort) = DocumentService(documentStorage = documentStorage)
}
