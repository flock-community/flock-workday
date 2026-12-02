package community.flock.eco.workday.application.user.domain.services

import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.user.domain.model.UserGroup
import community.flock.eco.workday.application.user.domain.model.UserGroupForm
import community.flock.eco.workday.application.user.domain.ports.UserGroupPersistencePort

class UserGroupService(
    private val userGroupRepository: UserGroupPersistencePort,
) {
    fun searchByName(
        name: String,
        pageable: Pageable,
    ): Page<UserGroup> = userGroupRepository.findAllByName(name, pageable)

    fun findByCode(code: String): UserGroup? = userGroupRepository.findByCode(code)

    fun create(form: UserGroupForm): UserGroup =
        userGroupRepository.create(
            name = form.name ?: "",
            userCodes = form.users ?: setOf(),
        )

    fun update(
        code: String,
        form: UserGroupForm,
    ): UserGroup? =
        findByCode(code)
            ?.let { userGroup ->
                userGroupRepository.updateIfExists(
                    code = code,
                    name = form.name ?: userGroup.name,
                    userCodes = form.users,
                )
            }

    fun delete(code: String) = userGroupRepository.deleteByCode(code)
}
