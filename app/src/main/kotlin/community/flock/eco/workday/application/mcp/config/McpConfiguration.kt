package community.flock.eco.workday.application.mcp.config

import community.flock.eco.workday.application.mcp.adapters.outbound.http.LocalApiClientAdapter
import community.flock.eco.workday.application.mcp.adapters.outbound.openapi.OpenApiContractAdapter
import community.flock.eco.workday.application.mcp.domain.services.ApiToolService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class McpConfiguration {
    @Bean
    fun apiToolService(
        openApiContractAdapter: OpenApiContractAdapter,
        localApiClientAdapter: LocalApiClientAdapter,
    ) = ApiToolService(contractPort = openApiContractAdapter, clientPort = localApiClientAdapter)
}
