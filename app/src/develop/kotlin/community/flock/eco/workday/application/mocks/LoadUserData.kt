package community.flock.eco.workday.application.mocks

import community.flock.eco.workday.application.assignment.authority.AssignmentAuthority
import community.flock.eco.workday.application.common.authority.Authority
import community.flock.eco.workday.application.cv.authority.CvAuthority
import community.flock.eco.workday.application.event.authority.EventAuthority
import community.flock.eco.workday.application.expense.authority.ExpenseAuthority
import community.flock.eco.workday.application.leaveday.authority.LeaveDayAuthority
import community.flock.eco.workday.application.password.authority.PasswordAuthority
import community.flock.eco.workday.application.sickday.authority.SickdayAuthority
import community.flock.eco.workday.application.unassignedday.authority.UnassignedDayAuthority
import community.flock.eco.workday.application.user.adapters.outbound.database.UserRepository
import community.flock.eco.workday.application.user.adapters.outbound.database.model.User
import community.flock.eco.workday.application.user.domain.model.UserAccountPasswordForm
import community.flock.eco.workday.application.user.domain.services.UserAccountService
import community.flock.eco.workday.application.user.domain.services.UserAuthorityService
import community.flock.eco.workday.application.workday.authority.WorkDayAuthority
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Component
import community.flock.eco.workday.application.mocks.User as MockUser

@Component
@ConditionalOnProperty(prefix = "flock.eco.workday", name = ["develop"])
class LoadUserData(
    private val userAccountService: UserAccountService,
    private val userRepository: UserRepository,
    loadData: LoadData,
    userAuthorityService: UserAuthorityService,
) {
    private val log = LoggerFactory.getLogger(this::class.java)
    val data: MutableSet<User> = mutableSetOf()

    val workerRoles: Set<Authority> =
        setOf(
            LeaveDayAuthority.READ,
            LeaveDayAuthority.WRITE,
            SickdayAuthority.READ,
            SickdayAuthority.WRITE,
            // Off by default for real users; on here to try the approval
            UnassignedDayAuthority.READ,
            UnassignedDayAuthority.WRITE,
            WorkDayAuthority.READ,
            WorkDayAuthority.WRITE,
            WorkDayAuthority.TOTAL_HOURS,
            ExpenseAuthority.READ,
            ExpenseAuthority.WRITE,
            AssignmentAuthority.READ,
            EventAuthority.SUBSCRIBE,
            CvAuthority.READ,
            CvAuthority.WRITE,
            PasswordAuthority.READ,
            PasswordAuthority.WRITE,
        )

    private val allAuthorities = userAuthorityService.allAuthorities()
    private val workerAuthorities = workerRoles.map { it.toName() }.let { names -> allAuthorities.filter { names.contains(it) } }

    init {
        loadData.load(false) { users.forEach { findOrCreate(it) } }
    }

    private final fun findOrCreate(user: MockUser): User {
        val email = "${user.firstName.lowercase()}@sesam.straat"
        return userAccountService
            .findUserAccountPasswordByUserEmail(email)
            ?.let { it.user.entity() }
            ?.also { data.add(it) }
            ?: UserAccountPasswordForm(
                name = user.firstName,
                email = email,
                password = user.firstName.lowercase(),
                authorities = user.authorities.toSet(),
            ).save()
    }

    val MockUser.authorities: List<String>
        get() {
            return when (role) {
                Role.ADMIN -> allAuthorities
                Role.USER -> workerAuthorities
            }
        }

    private fun UserAccountPasswordForm.save(): User =
        userAccountService
            .createUserAccountPassword(this)
            .user
            .entity()
            .also { data.add(it) }

    // The people of the mock data are saved as entities, with the entity of their user
    private fun community.flock.eco.workday.application.user.domain.model.User.entity(): User =
        userRepository.findByCode(code).orElseThrow()
}
