package community.flock.eco.workday.application.common.adapters.inbound.controllers

import community.flock.eco.workday.application.person.domain.model.Person
import org.springframework.security.core.Authentication

/**
 * Checks if the current user (through the provided Authentication) is associated
 * with the given person
 *
 * @param person The person whose user code is being checked.
 * @return True if the person's user code matches the authentication name; otherwise, false.
 */
fun Authentication.isAssociatedWith(person: Person) = person.user?.code == this.name
