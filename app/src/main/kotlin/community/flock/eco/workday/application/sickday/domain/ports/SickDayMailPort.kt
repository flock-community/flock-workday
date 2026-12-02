package community.flock.eco.workday.application.sickday.domain.ports

import community.flock.eco.workday.application.sickday.domain.model.SickDay

interface SickDayMailPort {
    /** Tells the person of [sickDay] that it was updated. */
    fun sendUpdate(sickDay: SickDay)

    /** Tells the administration that [sickDay] was added. */
    fun sendNotification(sickDay: SickDay)
}
