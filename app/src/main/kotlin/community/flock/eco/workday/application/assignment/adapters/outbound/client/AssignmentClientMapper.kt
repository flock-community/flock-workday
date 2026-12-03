package community.flock.eco.workday.application.assignment.adapters.outbound.client

import community.flock.eco.workday.application.assignment.domain.model.AssignmentClient
import community.flock.eco.workday.application.client.domain.model.Client
import community.flock.kmapper.mapper

/** A client of the client slice as the assignment slice knows it. */
fun Client.toAssignmentClient(): AssignmentClient = mapper()
