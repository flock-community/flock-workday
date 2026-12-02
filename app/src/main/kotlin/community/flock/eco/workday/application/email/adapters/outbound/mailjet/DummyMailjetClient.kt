package community.flock.eco.workday.application.email.adapters.outbound.mailjet

import com.mailjet.client.ClientOptions
import com.mailjet.client.MailjetClient
import com.mailjet.client.MailjetRequest
import com.mailjet.client.MailjetResponse
import org.slf4j.LoggerFactory
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus

// Answers every request with an empty 200, for the test and develop profiles
class DummyMailjetClient :
    MailjetClient(
        ClientOptions.builder().build(),
    ) {
    private val logger = LoggerFactory.getLogger(javaClass)

    override fun delete(request: MailjetRequest?): MailjetResponse =
        MailjetResponse(HttpStatus.OK.value(), "{}")
            .also { logRequest(request, HttpMethod.DELETE) }

    override fun get(request: MailjetRequest?): MailjetResponse =
        MailjetResponse(HttpStatus.OK.value(), "{}")
            .also { logRequest(request, HttpMethod.GET) }

    override fun post(request: MailjetRequest?): MailjetResponse =
        MailjetResponse(HttpStatus.OK.value(), "{}")
            .also { logRequest(request, HttpMethod.POST) }

    override fun put(request: MailjetRequest?): MailjetResponse =
        MailjetResponse(HttpStatus.OK.value(), "{}")
            .also { logRequest(request, HttpMethod.PUT) }

    fun logRequest(
        request: MailjetRequest?,
        method: HttpMethod,
    ) = logger.debug("Received {}, request = {}", method, request)
}
