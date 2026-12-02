package community.flock.eco.workday.application.contract.adapters.outbound.database

import community.flock.eco.workday.WorkdayIntegrationTest
import community.flock.eco.workday.helpers.DataHelper
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ContractPersistenceAdapterTest(
    @Autowired private val contractPersistenceAdapter: ContractPersistenceAdapter,
    @Autowired private val dataHelper: DataHelper,
) : WorkdayIntegrationTest() {
    @Test
    fun `find all active assignments`() {
        val from = LocalDate.of(2020, 1, 1)
        val to = LocalDate.of(2021, 12, 31)

        val data = dataHelper.createContractExternalData()
        val res = contractPersistenceAdapter.findAllActive(from, to).map { it.code }

        assertEquals(6, res.size)
        assertTrue(res.contains(data["in1"]?.code))
        assertTrue(res.contains(data["in2"]?.code))
        assertTrue(res.contains(data["in3"]?.code))
        assertTrue(res.contains(data["in4"]?.code))
        assertTrue(res.contains(data["in5"]?.code))
        assertTrue(res.contains(data["in6"]?.code))
        assertFalse(res.contains(data["out1"]?.code))
        assertFalse(res.contains(data["out2"]?.code))
        assertFalse(res.contains(data["out3"]?.code))
    }
}
