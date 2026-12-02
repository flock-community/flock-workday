package community.flock.eco.workday.application.event.adapters.inbound.listeners

import community.flock.eco.workday.application.event.domain.model.AbsenceChanged
import community.flock.eco.workday.application.event.domain.services.HackDayAbsenceService
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayEvent
import community.flock.eco.workday.application.sickday.domain.model.SickDayEvent
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

/** Cuts the hack day sign-ups of someone whose holiday, sick day or sign-up was created or changed. */
@Component
class HackDayAbsenceListener(
    private val hackDayAbsenceService: HackDayAbsenceService,
) {
    @EventListener
    fun cutHackSignUps(event: LeaveDayEvent) =
        with(event.leaveDay) {
            cutHackSignUps(AbsenceChanged(person.uuid, from, to))
        }

    @EventListener
    fun cutHackSignUps(event: SickDayEvent) {
        // A sick day that was just saved has a person and a period
        val sickDay = event.sickDay
        cutHackSignUps(AbsenceChanged(sickDay.person?.uuid ?: return, sickDay.from ?: return, sickDay.to ?: return))
    }

    @EventListener
    fun cutHackSignUps(change: AbsenceChanged) = hackDayAbsenceService.cutHackSignUps(change)
}
