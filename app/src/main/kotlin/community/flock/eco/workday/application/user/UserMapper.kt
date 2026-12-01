package community.flock.eco.workday.application.user

import community.flock.eco.workday.domain.user.User
import community.flock.eco.workday.domain.user.UserAccount
import community.flock.eco.workday.domain.user.UserAccountKey
import community.flock.eco.workday.domain.user.UserAccountOauth
import community.flock.eco.workday.domain.user.UserAccountPassword
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.user.User as UserEntity
import community.flock.eco.workday.application.user.UserAccount as UserAccountEntity
import community.flock.eco.workday.application.user.UserAccountKey as UserAccountKeyEntity
import community.flock.eco.workday.application.user.UserAccountOauth as UserAccountOauthEntity
import community.flock.eco.workday.application.user.UserAccountPassword as UserAccountPasswordEntity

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
