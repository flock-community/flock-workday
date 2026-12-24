package community.flock.eco.workday.application.cv.adapters.inbound.listeners

import community.flock.eco.workday.application.cv.domain.services.CvService
import community.flock.eco.workday.application.person.domain.model.DeletePersonEvent
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

/**
 * The CVs of a person go along with the person. The foreign key would delete them too, but then
 * nobody could tell the audit trail about it.
 */
@Component
class PersonListener(
    private val cvService: CvService,
) {
    @EventListener
    fun deleteCvs(event: DeletePersonEvent) = cvService.deleteAllByPerson(event.person.uuid)
}
