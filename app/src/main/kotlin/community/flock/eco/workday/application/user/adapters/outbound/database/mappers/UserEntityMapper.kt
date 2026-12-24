package community.flock.eco.workday.application.user.adapters.outbound.database.mappers

import community.flock.eco.workday.application.user.domain.model.User
import community.flock.eco.workday.application.user.domain.model.UserAccount
import community.flock.eco.workday.application.user.domain.model.UserAccountKey
import community.flock.eco.workday.application.user.domain.model.UserAccountOauth
import community.flock.eco.workday.application.user.domain.model.UserAccountPassword
import community.flock.eco.workday.application.user.domain.model.UserForm
import community.flock.eco.workday.application.user.domain.model.UserGroup
import community.flock.eco.workday.application.user.domain.model.UserWithAccount
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.user.adapters.outbound.database.model.User as UserEntity
import community.flock.eco.workday.application.user.adapters.outbound.database.model.UserAccount as UserAccountEntity
import community.flock.eco.workday.application.user.adapters.outbound.database.model.UserAccountKey as UserAccountKeyEntity
import community.flock.eco.workday.application.user.adapters.outbound.database.model.UserAccountOauth as UserAccountOauthEntity
import community.flock.eco.workday.application.user.adapters.outbound.database.model.UserAccountPassword as UserAccountPasswordEntity
import community.flock.eco.workday.application.user.adapters.outbound.database.model.UserGroup as UserGroupEntity

fun UserEntity.toDomain(): User =
    mapper {
        internalId = it.id
        // A copy, which stays what it is when the entity changes
        authorities = it.authorities.toSet()
        accounts = it.accounts.map { account -> account.toDomain() }.toSet()
    }

fun UserAccountEntity.toDomain(): UserAccount =
    when (this) {
        is UserAccountPasswordEntity -> toDomain()
        is UserAccountOauthEntity -> toDomain()
        is UserAccountKeyEntity -> toDomain()
        else -> error("Cannot map UserAccount entity into a domain object ${this.id}")
    }

fun UserAccountPasswordEntity.toDomain(): UserAccountPassword =
    mapper {
        internalId = it.id
        userCode = it.user.code
    }

fun UserAccountOauthEntity.toDomain(): UserAccountOauth =
    mapper {
        internalId = it.id
        userCode = it.user.code
    }

fun UserAccountKeyEntity.toDomain(): UserAccountKey =
    mapper {
        internalId = it.id
        userCode = it.user.code
    }

fun UserAccountPasswordEntity.withUser(): UserWithAccount<UserAccountPassword> = UserWithAccount(user.toDomain(), toDomain())

fun UserAccountOauthEntity.withUser(): UserWithAccount<UserAccountOauth> = UserWithAccount(user.toDomain(), toDomain())

fun UserAccountKeyEntity.withUser(): UserWithAccount<UserAccountKey> = UserWithAccount(user.toDomain(), toDomain())

fun UserGroupEntity.toDomain(): UserGroup =
    mapper {
        internalId = it.id
        users = it.users.map { user -> user.toDomain() }.toMutableSet()
    }

fun UserForm.toEntity(): UserEntity =
    UserEntity(
        name = name,
        email = email,
        authorities = authorities.toMutableSet(),
    )

/** The entity to save for [existing] user with what [form] changes: name, email and authorities. */
fun UserForm.toEntity(existing: UserEntity): UserEntity =
    UserEntity(
        id = existing.id,
        code = existing.code,
        enabled = existing.enabled,
        accounts = existing.accounts,
        created = existing.created,
        name = name,
        email = email,
        authorities = authorities.toMutableSet(),
    )
