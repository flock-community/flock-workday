package community.flock.eco.workday.application.assignment.domain.services

import community.flock.eco.workday.WorkdayIntegrationTest
import community.flock.eco.workday.application.assignment.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.assignment.domain.model.AssignmentPaging
import community.flock.eco.workday.helpers.DataHelper
import jakarta.transaction.Transactional
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@Transactional
class AssignmentServiceTest(
    @Autowired val assignmentService: AssignmentService,
    @Autowired val dataHelper: DataHelper,
) : WorkdayIntegrationTest() {
    @Test
    fun `when passing a date, find assigments with to date after`() {
        val to = LocalDate.of(2021, 12, 31)

        val data = dataHelper.createAssignmentData().mapValues { assignmentService.findByCode(it.value.code)!! }

        val res = assignmentService.findAllByToAfterOrToNull(to, AssignmentPaging.Paged(page = 0, size = 10))

        assertEquals(5, res.content.size)
        assertTrue(res.content.contains(data["in3"]))
        assertTrue(res.content.contains(data["in4"]))
        assertTrue(res.content.contains(data["in5"]))
        assertTrue(res.content.contains(data["in6"]))
        assertTrue(res.content.contains(data["out3"]))
        assertFalse(res.content.contains(data["in1"]))
        assertFalse(res.content.contains(data["in2"]))
        assertFalse(res.content.contains(data["out1"]))
        assertFalse(res.content.contains(data["out2"]))
    }
}
