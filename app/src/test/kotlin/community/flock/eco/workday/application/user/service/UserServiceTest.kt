package community.flock.eco.workday.application.user.service

import community.flock.eco.workday.application.user.form.UserForm
import community.flock.eco.workday.application.user.form.UserGroupForm
import community.flock.eco.workday.application.user.model.User
import community.flock.eco.workday.application.user.repository.UserGroupRepository
import community.flock.eco.workday.config.UserTestConfig
import jakarta.transaction.Transactional
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase
import org.springframework.boot.test.autoconfigure.orm.jpa.AutoConfigureDataJpa
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles

@ActiveProfiles("test")
@SpringBootTest(classes = [UserTestConfig::class])
@AutoConfigureTestDatabase
@AutoConfigureDataJpa
@Transactional
class UserServiceTest {
    @Autowired
    private lateinit var userService: UserService

    @Autowired
    private lateinit var userGroupService: UserGroupService

    @Autowired
    private lateinit var userGroupRepository: UserGroupRepository

    @Test
    fun `create new user`() {
        val form =
            UserForm(
                name = "User 1",
                email = "user-1@gmail.com",
            )
        val user = userService.create(form)
        assertNotNull(user)
    }

    @Test
    fun `remove user`() {
        val form =
            UserForm(
                name = "User 2",
                email = "user-1@gmail.com",
            )
        val user = userService.create(form)
        assertNotNull(user)

        userService.delete(user.code)

        assertEquals(0, userService.findAll().count())
    }

    @Test
    fun `remove user in group`() {
        val form =
            UserForm(
                name = "User 3",
                email = "user-3@gmail.com",
            )
        val user = userService.create(form)
        assertNotNull(user.id)

        val group = userGroupService.create(UserGroupForm("Test", setOf(user.code)))
        assertNotNull(group.id)

        userService.delete(user.code)

        assertEquals(0, userService.findAll().count())
        assertEquals(1, userGroupRepository.findAll().count())
    }
}
