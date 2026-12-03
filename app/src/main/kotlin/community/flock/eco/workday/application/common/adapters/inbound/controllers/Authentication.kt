package community.flock.eco.workday.application.common.adapters.inbound.controllers

import org.springframework.security.core.Authentication

/**
 * Checks if the current user (through the provided Authentication) is the user with [userCode],
 * the code of the user of a person, or null when the person has no user.
 *
 * @return True if [userCode] matches the authentication name; otherwise, false.
 */
fun Authentication.isAssociatedWith(userCode: String?) = userCode == this.name
