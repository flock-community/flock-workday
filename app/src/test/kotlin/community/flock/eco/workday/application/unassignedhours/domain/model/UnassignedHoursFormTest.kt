package community.flock.eco.workday.application.unassignedhours.domain.model

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.LocalDate
import java.util.UUID

class UnassignedHoursFormTest {
    private val monday = LocalDate.of(2024, 6, 3)
    private val form =
        UnassignedHoursForm(
            from = monday,
            to = monday.plusDays(1),
            hours = 12.0,
            days = listOf(8.0, 4.0),
            personId = UUID.randomUUID(),
        )

    @Test
    fun `accepts days that cover the period and add up, and hours without days`() {
        form.validate()
        form.copy(days = null).validate()
    }

    @Test
    fun `refuses a period, hours or days that do not fit`() {
        listOf(
            form.copy(to = monday.minusDays(1), days = null),
            form.copy(hours = -1.0, days = null),
            form.copy(hours = 4.0, days = listOf(8.0, -4.0)),
            form.copy(days = listOf(12.0)),
            form.copy(hours = 16.0),
        ).forEach { assertThrows<IllegalStateException> { it.validate() } }
    }
}
