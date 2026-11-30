package community.flock.eco.workday.application.mocks

import community.flock.eco.workday.application.assignment.AssignmentAuthority
import community.flock.eco.workday.application.common.Authority
import community.flock.eco.workday.application.cv.CvAuthority
import community.flock.eco.workday.application.event.EventAuthority
import community.flock.eco.workday.application.expense.ExpenseAuthority
import community.flock.eco.workday.application.leaveday.LeaveDayAuthority
import community.flock.eco.workday.application.sickday.SickdayAuthority
import community.flock.eco.workday.application.user.User
import community.flock.eco.workday.application.user.UserAccountPasswordForm
import community.flock.eco.workday.application.user.UserAccountService
import community.flock.eco.workday.application.user.UserAuthorityService
import community.flock.eco.workday.application.workday.WorkDayAuthority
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
