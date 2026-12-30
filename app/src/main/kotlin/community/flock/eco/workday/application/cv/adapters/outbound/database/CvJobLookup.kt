package community.flock.eco.workday.application.cv.adapters.outbound.database

import community.flock.eco.workday.application.cv.domain.model.CvJob
import community.flock.eco.workday.application.cv.domain.ports.JobPort
import community.flock.eco.workday.application.cv.adapters.outbound.database.model.Cv as CvEntity

/**
 * Gives the job of a job id, from the job slice; like [CvPersonLookup] the [prefetched] ids are
 * loaded in one go. A job deleted meanwhile is none.
 */
internal class CvJobLookup(
    private val jobPort: JobPort,
    prefetched: Set<Long>,
) : (Long) -> CvJob? {
    private val jobs: MutableMap<Long, CvJob?> = load(prefetched).toMutableMap()

    override fun invoke(id: Long): CvJob? {
        if (id !in jobs) jobs[id] = load(setOf(id))[id]
        return jobs[id]
    }

    private fun load(ids: Set<Long>): Map<Long, CvJob?> =
        if (ids.isEmpty()) emptyMap() else jobPort.findAllByInternalIds(ids).associateBy { it.internalId }
}

/** The ids of the jobs of [this] CVs and of the CVs they are a copy of. */
internal fun Collection<CvEntity>.jobIds(): Set<Long> = flatMap { listOfNotNull(it.jobId, it.basedOn?.jobId) }.toSet()
