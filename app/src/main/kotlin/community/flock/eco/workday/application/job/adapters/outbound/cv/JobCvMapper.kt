package community.flock.eco.workday.application.job.adapters.outbound.cv

import community.flock.eco.workday.application.cv.domain.model.Cv
import community.flock.eco.workday.application.job.domain.model.JobCv
import community.flock.kmapper.mapper

/** A CV of the cv slice as the job slice knows it. */
fun Cv.toJobCv(): JobCv =
    mapper {
        personName = it.person.getFullName()
    }
