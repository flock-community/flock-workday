package community.flock.eco.workday.application.contract.domain.model

/**
 * Thrown when a contract form refers to a person that does not exist. It is an illegal state
 * exception, as it was before the contract had a domain of its own, so that it keeps ending
 * up as the same error response.
 */
class ContractPersonNotFoundException : IllegalStateException("Cannot find Person")
