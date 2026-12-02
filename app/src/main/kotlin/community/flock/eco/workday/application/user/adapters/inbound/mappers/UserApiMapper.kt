package community.flock.eco.workday.application.user.adapters.inbound.mappers

import community.flock.eco.workday.application.user.domain.model.User
import community.flock.eco.workday.application.user.domain.model.UserAccount
import community.flock.eco.workday.application.user.domain.model.UserAccountKey
import community.flock.eco.workday.application.user.domain.model.UserAccountOauth
import community.flock.eco.workday.application.user.domain.model.UserAccountPassword
import community.flock.eco.workday.application.user.domain.model.UserForm
import community.flock.eco.workday.application.user.domain.model.UserGroup
import community.flock.eco.workday.application.user.domain.model.UserGroupForm
import community.flock.eco.workday.api.model.User as UserApi
import community.flock.eco.workday.api.model.UserAccount as UserAccountApi
import community.flock.eco.workday.api.model.UserForm as UserFormApi
import community.flock.eco.workday.api.model.UserGroup as UserGroupApi
import community.flock.eco.workday.api.model.UserGroupForm as UserGroupFormApi

fun User.produce(): UserApi =
    UserApi(
        id = code,
        name = name,
        email = email,
        authorities = authorities.toList(),
        accounts = accounts.map { it.produce() },
        created = created.toString(),
    )

// The secret and the reset code of a password account, and the hash of a key, stay inside
fun UserAccount.produce(): UserAccountApi =
    when (this) {
        is UserAccountPassword ->
            UserAccountApi(
                id = internalId.toString(),
                type = "PASSWORD",
                created = created.toString(),
                label = null,
                provider = null,
            )
        is UserAccountOauth ->
            UserAccountApi(
                id = internalId.toString(),
                type = "OAUTH",
                created = created.toString(),
                label = null,
                provider = provider.name,
            )
        is UserAccountKey ->
            UserAccountApi(
                id = internalId.toString(),
                type = "KEY",
                created = created.toString(),
                label = label,
                provider = null,
            )
    }

fun UserGroup.produce(): UserGroupApi =
    UserGroupApi(
        id = code,
        name = name,
        users = users.map { it.code },
    )

fun UserFormApi.consume(): UserForm =
    UserForm(
        name = name,
        email = email,
        authorities = authorities?.toSet() ?: emptySet(),
    )

fun UserGroupFormApi.consume(): UserGroupForm =
    UserGroupForm(
        name = name,
        users = users?.toSet() ?: emptySet(),
    )
