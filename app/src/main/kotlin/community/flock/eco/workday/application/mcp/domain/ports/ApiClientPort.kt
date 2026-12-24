package community.flock.eco.workday.application.mcp.domain.ports

import community.flock.eco.workday.application.mcp.domain.model.ApiCall
import community.flock.eco.workday.application.mcp.domain.model.ApiResult

interface ApiClientPort {
    fun execute(call: ApiCall): ApiResult
}
