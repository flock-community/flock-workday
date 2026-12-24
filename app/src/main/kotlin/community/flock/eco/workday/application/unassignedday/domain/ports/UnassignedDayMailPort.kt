package community.flock.eco.workday.application.unassignedday.domain.ports

import community.flock.eco.workday.application.unassignedday.domain.model.UnassignedDay

interface UnassignedDayMailPort {
    /** Tells the person of [unassignedDay] that they were updated. */
    fun sendUpdate(unassignedDay: UnassignedDay)

    /** Tells the administration that [unassignedDay] were added. */
    fun sendNotification(unassignedDay: UnassignedDay)
}
