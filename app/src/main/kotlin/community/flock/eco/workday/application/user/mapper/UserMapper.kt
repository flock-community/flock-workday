package community.flock.eco.workday.application.user.mapper

import community.flock.eco.workday.application.user.domain.User
import community.flock.eco.workday.application.user.domain.UserAccount
import community.flock.eco.workday.application.user.domain.UserAccountKey
import community.flock.eco.workday.application.user.domain.UserAccountOauth
import community.flock.eco.workday.application.user.domain.UserAccountPassword
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.user.model.User as UserEntity
import community.flock.eco.workday.application.user.model.UserAccount as UserAccountEntity
import community.flock.eco.workday.application.user.model.UserAccountKey as UserAccountKeyEntity
import community.flock.eco.workday.application.user.model.UserAccountOauth as UserAccountOauthEntity
import community.flock.eco.workday.application.user.model.UserAccountPassword as UserAccountPasswordEntity

fun UserEntity.toDomain(): User =
    mapper {
        internalId = it.id
        accounts = it.accounts.map { account -> account.toDomain() }.toSet()
    }

fun UserAccountEntity.toDomain(): UserAccount =
    when (this) {
        is UserAccountPasswordEntity -> toPasswordDomain()
        is UserAccountOauthEntity -> toOauthDomain()
        is UserAccountKeyEntity -> toKeyDomain()
        else -> error("Cannot map UserAccount entity into a domain object ${this.id}")
    }

private fun UserAccountPasswordEntity.toPasswordDomain(): UserAccountPassword =
    mapper {
        internalId = it.id
        userCode = it.user.code
        // K-Mapper does not see properties the entity inherits, so those are mapped by hand.
        created = it.created
    }

private fun UserAccountOauthEntity.toOauthDomain(): UserAccountOauth =
    mapper {
        internalId = it.id
        userCode = it.user.code
        // K-Mapper does not see properties the entity inherits, so those are mapped by hand.
        created = it.created
    }

private fun UserAccountKeyEntity.toKeyDomain(): UserAccountKey =
    mapper {
        internalId = it.id
        userCode = it.user.code
        // K-Mapper does not see properties the entity inherits, so those are mapped by hand.
        created = it.created
    }
