package community.flock.eco.workday.application.config

import community.flock.eco.workday.application.common.domain.ports.ApplicationEventPublisherPort
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.ApplicationEventPublisher as SpringApplicationEventPublisher

@Configuration
class ApplicationEventPublisherConfiguration {
    @Bean
    fun applicationEventPublisher(eventPublisher: SpringApplicationEventPublisher) =
        ApplicationEventPublisherPort { eventPublisher.publishEvent(it) }
}
