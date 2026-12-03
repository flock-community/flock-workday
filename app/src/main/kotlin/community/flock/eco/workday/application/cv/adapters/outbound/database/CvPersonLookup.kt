package community.flock.eco.workday.application.cv.adapters.outbound.database

import community.flock.eco.workday.application.cv.domain.model.CvPerson
import community.flock.eco.workday.application.cv.domain.ports.PersonPort
import community.flock.eco.workday.application.cv.adapters.outbound.database.model.Cv as CvEntity

/**
 * Gives the person of a person id, from the person slice. The [prefetched] ids are loaded in
 * one go; any other one, which can only be the person of a deeper base, when it is asked for.
 */
internal class CvPersonLookup(
    private val personPort: PersonPort,
    prefetched: Set<Long>,
) : (Long) -> CvPerson {
    private val persons = personPort.findAllByInternalIds(prefetched).associateBy { it.internalId }.toMutableMap()

    override fun invoke(id: Long): CvPerson =
        persons.getOrPut(id) {
            personPort.findAllByInternalIds(setOf(id)).singleOrNull() ?: error("Person $id of a CV not found")
        }
}

/** The ids of the persons of [this] CVs and of the CVs they are a copy of. */
internal fun Collection<CvEntity>.personIds(): Set<Long> = flatMap { listOfNotNull(it.personId, it.basedOn?.personId) }.toSet()
