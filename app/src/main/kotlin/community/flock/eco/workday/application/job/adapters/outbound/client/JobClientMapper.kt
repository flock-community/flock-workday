package community.flock.eco.workday.application.job.adapters.outbound.client

import community.flock.eco.workday.application.client.domain.model.Client
import community.flock.eco.workday.application.job.domain.model.JobClient
import community.flock.kmapper.mapper

/** A client of the client slice as the job slice knows it. */
fun Client.toJobClient(): JobClient = mapper()
