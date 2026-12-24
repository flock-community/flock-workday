package community.flock.eco.workday.application.common.domain.model

import java.security.MessageDigest
import java.util.UUID

/**
 * The mark on the calls the MCP server makes to the API of this application, by which the audit
 * trail knows them. A client cannot fake it: the value is new every time the application starts
 * and never leaves it, as a tool calls the instance it runs in itself.
 */
object McpCall {
    const val HEADER = "X-Workday-Mcp-Call"
    val mark: String = UUID.randomUUID().toString()

    fun isMarkedBy(header: String?): Boolean = header != null && MessageDigest.isEqual(header.toByteArray(), mark.toByteArray())
}
