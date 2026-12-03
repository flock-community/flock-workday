package community.flock.eco.workday.application.google.domain.model

import org.junit.jupiter.api.Test
import java.time.LocalDate
import kotlin.test.DefaultAsserter.assertEquals

class WorkWeekTest {
    private val startDate = LocalDate.of(2023, 3, 1)
    private val endDate = LocalDate.of(2023, 3, 15)
    private val days = listOf(8.0, 8.0, 8.0, 0.0, 0.0, 8.0, 8.0, 8.0, 8.0, 8.0, 0.0, 0.0, 8.0, 8.0, 8.0)
    private val workday =
        ExportedWorkDay(
            code = "test",
            from = startDate,
            to = endDate,
            days = days,
            personFullName = "Henk Henkszoon",
            personLastname = "Henkszoon",
            personUserCode = null,
            clientName = "Client",
            clientCode = "client",
            role = null,
            assignmentFrom = startDate,
            assignmentTo = null,
        )

    @Test
    fun createWorkdayAndCheckData() {
        val weeks = workday.toWorkWeeks()
        val values = weeks.values.toList()
        assertEquals("amount of weeks", 3, weeks.size)
        assertEquals("total amount of days", 15, days.size)
        assertEquals("amount of days in 1st week", 5, values[0].size)
        assertEquals("amount of days in 2nd week", 7, values[1].size)
        assertEquals("amount of days in 3th week", 3, values[2].size)
    }
}
