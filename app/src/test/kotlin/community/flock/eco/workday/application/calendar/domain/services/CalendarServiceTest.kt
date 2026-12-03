package community.flock.eco.workday.application.calendar.domain.services

import community.flock.eco.workday.application.calendar.domain.model.Holiday
import community.flock.eco.workday.application.calendar.domain.ports.LeaveDayPort
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus.APPROVED
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus.DONE
import io.mockk.every
import io.mockk.mockk
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.util.UUID

class CalendarServiceTest {
    private val leaveDayPort = mockk<LeaveDayPort>()
    private val calendarService = CalendarService(leaveDayPort)

    @Test
    fun `Fetch holidays from repository and build calendar`() {
        val holidays =
            listOf(
                Holiday(
                    code = UUID.randomUUID().toString(),
                    from = LocalDate.of(2023, 3, 3),
                    to = LocalDate.of(2023, 3, 4),
                    personName = "Henk Henkszoon",
                ),
                Holiday(
                    code = UUID.randomUUID().toString(),
                    from = LocalDate.of(2023, 3, 7),
                    to = LocalDate.of(2023, 3, 10),
                    personName = "Henk Henkszoon",
                ),
            )

        every { leaveDayPort.findAllHolidays(listOf(APPROVED, DONE)) }
            .returns(holidays)

        val result = calendarService.getCalendar()

        assertThat(result.events).hasSize(2)
    }
}
