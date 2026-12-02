package community.flock.eco.workday.application.calendar.domain.model

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus.APPROVED
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDay
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayType
import community.flock.eco.workday.application.person.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.person.adapters.outbound.database.model.aPerson
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.util.UUID

class CalendarTest {
    @Test
    fun `Empty calendar`() {
        val calendar = Calendar(emptyList())

        assertThat(calendar.events).isEmpty()
    }

    @Test
    fun `Build calendar from holiDays`() {
        val holidays =
            listOf(
                LeaveDay(
                    internalId = 0,
                    days = null,
                    code = UUID.randomUUID().toString(),
                    description = "description-1",
                    hours = 8.0,
                    person = aPerson().toDomain(),
                    type = LeaveDayType.HOLIDAY,
                    status = APPROVED,
                    from = LocalDate.of(2023, 3, 3),
                    to = LocalDate.of(2023, 3, 4),
                ),
                LeaveDay(
                    internalId = 0,
                    days = null,
                    code = UUID.randomUUID().toString(),
                    description = "description-2",
                    hours = 8.0,
                    person = aPerson().toDomain(),
                    type = LeaveDayType.HOLIDAY,
                    status = APPROVED,
                    from = LocalDate.of(2023, 3, 7),
                    to = LocalDate.of(2023, 3, 10),
                ),
            )

        val result = holidays.toCalendar()

        val resultEvents = result.events

        assertThat(resultEvents).hasSize(2)
        assertThat(resultEvents[0]).usingRecursiveComparison().ignoringFields("uid").isEqualTo(
            CalendarEvent(
                uid = "any",
                summary = "Vakantie Henk Henkszoon (2 dagen)",
                startDate = LocalDate.of(2023, 3, 3),
                durationInDays = 2,
            ),
        )

        assertThat(resultEvents[1]).usingRecursiveComparison().ignoringFields("uid").isEqualTo(
            CalendarEvent(
                uid = "any",
                summary = "Vakantie Henk Henkszoon (4 dagen)",
                startDate = LocalDate.of(2023, 3, 7),
                durationInDays = 4,
            ),
        )
    }
}
