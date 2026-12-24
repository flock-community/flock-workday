package community.flock.eco.workday.application.user.domain.services

import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.common.domain.ports.TransactionPort
import community.flock.eco.workday.application.user.domain.model.UserGroup
import community.flock.eco.workday.application.user.domain.model.UserGroupForm
import community.flock.eco.workday.application.user.domain.ports.AuditPort
import community.flock.eco.workday.application.user.domain.ports.UserGroupPersistencePort

class UserGroupService(
    private val userGroupRepository: UserGroupPersistencePort,
    private val audit: AuditPort,
    private val transaction: TransactionPort,
) {
    fun searchByName(
        name: String,
        pageable: Pageable,
    ): Page<UserGroup> = userGroupRepository.findAllByName(name, pageable)

    fun findByCode(code: String): UserGroup? = userGroupRepository.findByCode(code)

    fun create(form: UserGroupForm): UserGroup =
        transaction.inTransaction {
            userGroupRepository
                .create(
                    name = form.name ?: "",
                    userCodes = form.users ?: setOf(),
                ).also { audit.recordGroup(old = null, new = it) }
        }

    fun update(
        code: String,
        form: UserGroupForm,
    ): UserGroup? =
        transaction.inTransaction {
            userGroupRepository.findByCodeForUpdate(code)?.let { existing ->
                userGroupRepository
                    .updateIfExists(
                        code = code,
                        name = form.name ?: existing.name,
                        userCodes = form.users,
                    ).also { audit.recordGroup(old = existing, new = it) }
            }
        }

    fun delete(code: String) {
        transaction.inTransaction {
            userGroupRepository.findByCodeForUpdate(code)?.let { existing ->
                userGroupRepository.deleteByCode(code)
                audit.recordGroup(old = existing, new = null)
            }
        }
    }
}
