package community.flock.eco.workday.application.config.properties

import org.springframework.boot.context.properties.ConfigurationProperties

/**
 * The MCP server. [publicUrl] is the URL of the application as its users see it, such as
 * `https://workday.flock.community`; when it is blank the URL of the request is used, which is
 * not right behind a proxy that changes the host. [scopes] are the OAuth scopes a client asks
 * for when it logs in: the email is needed to find the user, `offline_access` to stay logged in.
 */
@ConfigurationProperties(prefix = "flock.eco.workday.mcp")
data class McpProperties(
    val publicUrl: String = "",
    val scopes: List<String> = listOf("openid", "email", "profile", "offline_access"),
)
