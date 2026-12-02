package community.flock.eco.workday.application.workday.domain.ports

import community.flock.eco.workday.application.workday.domain.model.WorkDay

interface WorkDayMailPort {
    /** Tells the person of [workDay] that it was updated. */
    fun sendUpdate(workDay: WorkDay)

    /** Tells the administration about [workDay], when it is requested. */
    fun sendNotification(workDay: WorkDay)
}
