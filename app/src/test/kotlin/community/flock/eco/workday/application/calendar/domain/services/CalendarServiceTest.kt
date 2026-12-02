package community.flock.eco.workday.application.calendar.domain.services

import community.flock.eco.workday.application.common.domain.model.ApprovalStatus.APPROVED
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus.DONE
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDay
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayType.HOLIDAY
import community.flock.eco.workday.application.leaveday.domain.ports.LeaveDayPersistencePort
import community.flock.eco.workday.application.person.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.person.adapters.outbound.database.model.aPerson
import io.mockk.every
import io.mockk.mockk
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.util.UUID

class CalendarServiceTest {
    private val leaveDayRepository = mockk<LeaveDayPersistencePort>()
    private val calendarService = CalendarService(leaveDayRepository)

    @Test
    fun `Fetch holidays from repository and build calendar`() {
        val holidays =
            listOf(
                LeaveDay(
                    internalId = 0,
                    code = UUID.randomUUID().toString(),
                    description = "description-1",
                    hours = 8.0,
                    days = null,
                    person = aPerson().toDomain(),
                    type = HOLIDAY,
                    status = APPROVED,
                    from = LocalDate.of(2023, 3, 3),
                    to = LocalDate.of(2023, 3, 4),
                ),
                LeaveDay(
                    internalId = 0,
                    code = UUID.randomUUID().toString(),
                    description = "description-2",
                    hours = 8.0,
                    days = null,
                    person = aPerson().toDomain(),
                    type = HOLIDAY,
                    status = DONE,
                    from = LocalDate.of(2023, 3, 7),
                    to = LocalDate.of(2023, 3, 10),
                ),
            )

        every { leaveDayRepository.findAllByStatusInAndType(listOf(APPROVED, DONE), HOLIDAY) }
            .returns(holidays)

        val result = calendarService.getCalendar()

        assertThat(result.events).hasSize(2)
    }
}
