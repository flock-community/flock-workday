package community.flock.eco.workday.application.client.domain.services

import community.flock.eco.workday.WorkdayIntegrationTest
import community.flock.eco.workday.application.client.domain.model.ClientForm
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import kotlin.test.assertEquals

class ClientServiceTest(
    @Autowired val clientService: ClientService,
) : WorkdayIntegrationTest() {
    @Test
    fun `a client keeps its code when it is updated`() {
        val client = clientService.create(ClientForm(name = "Before"))

        val updated = clientService.update(client.code, ClientForm(name = "After"))

        assertEquals(client.copy(name = "After"), updated)
        assertEquals(updated, clientService.findByCode(client.code))
    }
}
