package community.flock.eco.workday.application.calendar.service

import community.flock.eco.workday.application.common.domain.Status.APPROVED
import community.flock.eco.workday.application.common.domain.Status.DONE
import community.flock.eco.workday.application.leaveday.adapters.outbound.database.model.LeaveDay
import community.flock.eco.workday.application.leaveday.adapters.outbound.database.model.LeaveDayType.HOLIDAY
import community.flock.eco.workday.application.leaveday.service.LeaveDayEntityFinder
import community.flock.eco.workday.application.person.adapters.outbound.database.model.aPerson
import io.mockk.every
import io.mockk.mockk
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.time.LocalDate

class CalendarServiceTest {
    private val leaveDayEntityFinder = mockk<LeaveDayEntityFinder>()
    private val calendarService = CalendarService(leaveDayEntityFinder)

    @Test
    fun `Fetch holidays from repository and build calendar`() {
        val holidays =
            listOf(
                LeaveDay(
                    description = "description-1",
                    hours = 8.0,
                    person = aPerson(),
                    type = HOLIDAY,
                    status = APPROVED,
                    from = LocalDate.of(2023, 3, 3),
                    to = LocalDate.of(2023, 3, 4),
                ),
                LeaveDay(
                    description = "description-2",
                    hours = 8.0,
                    person = aPerson(),
                    type = HOLIDAY,
                    status = DONE,
                    from = LocalDate.of(2023, 3, 7),
                    to = LocalDate.of(2023, 3, 10),
                ),
            )

        every { leaveDayEntityFinder.findAllByStatusInAndType(listOf(APPROVED, DONE), HOLIDAY) }
            .returns(holidays)

        val result = calendarService.getCalendar()

        assertThat(result.events).hasSize(2)
    }
}
