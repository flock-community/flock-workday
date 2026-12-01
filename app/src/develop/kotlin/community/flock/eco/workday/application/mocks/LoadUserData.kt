package community.flock.eco.workday.application.mocks

import community.flock.eco.workday.application.assignment.authority.AssignmentAuthority
import community.flock.eco.workday.application.common.authority.Authority
import community.flock.eco.workday.application.cv.authority.CvAuthority
import community.flock.eco.workday.application.event.authority.EventAuthority
import community.flock.eco.workday.application.expense.authority.ExpenseAuthority
import community.flock.eco.workday.application.leaveday.authority.LeaveDayAuthority
import community.flock.eco.workday.application.sickday.authority.SickdayAuthority
import community.flock.eco.workday.application.user.form.UserAccountPasswordForm
import community.flock.eco.workday.application.user.model.User
import community.flock.eco.workday.application.user.service.UserAccountService
import community.flock.eco.workday.application.user.service.UserAuthorityService
import community.flock.eco.workday.application.workday.authority.WorkDayAuthority
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Component
import community.flock.eco.workday.application.mocks.User as MockUser

@Component
@ConditionalOnProperty(prefix = "flock.eco.workday", name = ["develop"])
class LoadUserData(
    private val userAccountService: UserAccountService,
    loadData: LoadData,
    userAuthorityService: UserAuthorityService,
) {
    private val log = LoggerFactory.getLogger(this::class.java)
    val data: MutableSet<User> = mutableSetOf()

    val workerRoles =
        setOf(
            LeaveDayAuthority.READ,
            LeaveDayAuthority.WRITE,
            SickdayAuthority.READ,
            SickdayAuthority.WRITE,
            WorkDayAuthority.READ,
            WorkDayAuthority.WRITE,
            WorkDayAuthority.TOTAL_HOURS,
            ExpenseAuthority.READ,
            ExpenseAuthority.WRITE,
            AssignmentAuthority.READ,
            EventAuthority.SUBSCRIBE,
            CvAuthority.READ,
            CvAuthority.WRITE,
        )

    private val allAuthorities = userAuthorityService.allAuthorities()
    private val workerAuthorities = userAuthorityService.allAuthorities().filter { workerRoles.contains(it) }

    init {
        loadData.load(false) { users.forEach { findOrCreate(it) } }
    }

    private final fun findOrCreate(user: MockUser): User {
        val email = "${user.firstName.lowercase()}@sesam.straat"
        return userAccountService
            .findUserAccountPasswordByUserEmail(email)
            ?.let {
                data.add(it.user)
                it.user
            }
            ?: UserAccountPasswordForm(
                name = user.firstName,
                email = email,
                password = user.firstName.lowercase(),
                authorities = user.authorities.map { it.toName() }.toSet(),
            ).save()
    }

    val MockUser.authorities: List<Authority>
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
            .also { data.add(it) }
}
