package community.flock.eco.workday.application.cv.adapters.outbound.job

import community.flock.eco.workday.application.cv.domain.model.CvJob
import community.flock.eco.workday.application.job.domain.model.Job
import community.flock.kmapper.mapper

/** A job of the job slice as the cv slice knows it. */
fun Job.toCvJob(): CvJob = mapper()
