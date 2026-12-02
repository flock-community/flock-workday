package community.flock.eco.workday.application.leaveday.domain.ports

import community.flock.eco.workday.application.leaveday.domain.model.LeaveDay

interface LeaveDayMailPort {
    /** Tells the person of [leaveDay] that it was updated. */
    fun sendUpdate(leaveDay: LeaveDay)

    /** Tells the administration that [leaveDay] was added. */
    fun sendNotification(leaveDay: LeaveDay)
}
