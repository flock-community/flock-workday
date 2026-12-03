package community.flock.eco.workday.application.calendar.adapters.inbound.mappers

import community.flock.eco.workday.application.calendar.domain.model.Holiday
import community.flock.eco.workday.application.calendar.domain.model.toCalendar
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus.APPROVED
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.time.LocalDate

class CalendarICalMapperTest {
    @Test
    fun `Serializes to string`() {
        val holidays =
            listOf(
                Holiday(
                    code = "f55ddf77-711d-47f0-a75f-677481c3452e",
                    from = LocalDate.of(2023, 3, 3),
                    to = LocalDate.of(2023, 3, 4),
                    personName = "Henk Henkszoon",
                ),
                Holiday(
                    code = "13dc180a-391b-49e2-99db-73cd33523dd9",
                    from = LocalDate.of(2023, 3, 7),
                    to = LocalDate.of(2023, 3, 10),
                    personName = "Henk Henkszoon",
                ),
            )

        val result = holidays.toCalendar().produce()

        val expected =
            """
            BEGIN:VCALENDAR
            VERSION:2.0
            PRODID:-//Michael Angstadt//biweekly 0.6.8//EN
            NAME:Flock. Holidays
            BEGIN:VTIMEZONE
            TZID:Europe/Amsterdam
            END:VTIMEZONE
            BEGIN:VEVENT
            DTSTAMP:20230728T135556Z
            UID:f55ddf77-711d-47f0-a75f-677481c3452e
            SUMMARY:Vakantie Henk Henkszoon (2 dagen)
            DTSTART;TZID=Europe/Amsterdam:20230303T000000
            DURATION:P2D
            END:VEVENT
            BEGIN:VEVENT
            DTSTAMP:20230728T135556Z
            UID:13dc180a-391b-49e2-99db-73cd33523dd9
            SUMMARY:Vakantie Henk Henkszoon (4 dagen)
            DTSTART;TZID=Europe/Amsterdam:20230307T000000
            DURATION:P4D
            END:VEVENT
            END:VCALENDAR

            """.trimIndent()

        val resultLinesToCheck = result.lines().filterNot { it.startsWith("DTSTAMP") }
        val expectedLinesToCheck = expected.lines().filterNot { it.startsWith("DTSTAMP") }

        assertThat(resultLinesToCheck).isEqualTo(expectedLinesToCheck)
    }
}
