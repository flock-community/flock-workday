package community.flock.eco.workday.application.contract.adapters.outbound.person

import community.flock.eco.workday.application.contract.domain.model.ContractPerson
import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.kmapper.mapper

/** A person of the person slice as the contract slice knows it. */
fun Person.toContractPerson(): ContractPerson =
    mapper {
        userCode = it.user?.code
    }
