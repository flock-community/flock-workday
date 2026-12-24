package community.flock.eco.workday.application.mcp.domain.ports

import community.flock.eco.workday.application.mcp.domain.model.ApiOperation

interface ApiContractPort {
    /** Every endpoint in the contracts of the application. */
    fun findAllOperations(): List<ApiOperation>
}
