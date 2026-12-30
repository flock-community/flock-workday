package community.flock.eco.workday.application.job.adapters.inbound.mappers

import community.flock.eco.workday.application.job.domain.model.Job
import community.flock.eco.workday.application.job.domain.model.JobAssignment
import community.flock.eco.workday.application.job.domain.model.JobClient
import community.flock.eco.workday.application.job.domain.model.JobCv
import community.flock.kmapper.mapper
import community.flock.eco.workday.api.model.Client as ClientApi
import community.flock.eco.workday.api.model.Job as JobApi
import community.flock.eco.workday.api.model.JobAssignment as JobAssignmentApi
import community.flock.eco.workday.api.model.JobCv as JobCvApi

fun Job.produce(): JobApi =
    mapper {
        id = it.internalId
        startDate = it.startDate?.toString()
        endDate = it.endDate?.toString()
        deadline = it.deadline?.toString()
        client = it.client?.produce()
        assignment = it.assignment?.produce()
        cv = it.cv?.produce()
    }

private fun JobClient.produce(): ClientApi = mapper { id = it.internalId }

private fun JobAssignment.produce(): JobAssignmentApi =
    mapper {
        from = it.from.toString()
        to = it.to?.toString()
    }

private fun JobCv.produce(): JobCvApi = mapper()
