package community.flock.eco.workday.application.aigentic.adapters.inbound.controllers

import community.flock.eco.workday.api.endpoint.SyncInbox
import community.flock.eco.workday.api.model.InboxSyncResult
import community.flock.eco.workday.application.aigentic.domain.services.InboxService
import community.flock.eco.workday.application.config.properties.InboxProperties
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.web.bind.annotation.RestController
import java.security.MessageDigest

@RestController
@ConditionalOnProperty(prefix = "flock.eco.workday.inbox", name = ["enabled"], havingValue = "true")
class InboxSyncController(
    private val inboxService: InboxService<*>,
    private val properties: InboxProperties,
) : SyncInbox.Handler {
    override suspend fun syncInbox(request: SyncInbox.Request): SyncInbox.Response<*> =
        if (isValidToken(request.headers.xInboxToken)) {
            SyncInbox.Response200(InboxSyncResult(handled = inboxService.sync()))
        } else {
            SyncInbox.Response401
        }

    private fun isValidToken(token: String): Boolean =
        properties.syncToken.isNotBlank() &&
            MessageDigest.isEqual(token.toByteArray(), properties.syncToken.toByteArray())
}
