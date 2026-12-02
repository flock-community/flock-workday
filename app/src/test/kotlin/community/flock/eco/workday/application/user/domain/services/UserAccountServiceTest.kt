package community.flock.eco.workday.application.user.domain.services

import community.flock.eco.workday.application.user.adapters.outbound.database.UserAccountPasswordRepository
import community.flock.eco.workday.application.user.domain.model.UserAccounNewPasswordMatchesOldPasswordException
import community.flock.eco.workday.application.user.domain.model.UserAccountExistsException
import community.flock.eco.workday.application.user.domain.model.UserAccountNotFoundForUserCode
import community.flock.eco.workday.application.user.domain.model.UserAccountNotFoundWrongOldPasswordException
import community.flock.eco.workday.application.user.domain.model.UserAccountOauthForm
import community.flock.eco.workday.application.user.domain.model.UserAccountOauthProvider
import community.flock.eco.workday.application.user.domain.model.UserAccountPasswordForm
import community.flock.eco.workday.application.user.domain.model.UserForm
import community.flock.eco.workday.config.UserTestConfig
import jakarta.transaction.Transactional
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase
import org.springframework.boot.test.autoconfigure.orm.jpa.AutoConfigureDataJpa
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.test.context.ActiveProfiles

@ActiveProfiles("test")
@SpringBootTest(classes = [UserTestConfig::class])
@AutoConfigureTestDatabase
@AutoConfigureDataJpa
@Transactional
class UserAccountServiceTest(
    @Autowired val userService: UserService,
    @Autowired val userAccountService: UserAccountService,
    @Autowired val userAccountPasswordRepository: UserAccountPasswordRepository,
    @Autowired val passwordEncoder: PasswordEncoder,
) {
    private val passwordForm =
        UserAccountPasswordForm(
            name = "Willem Veelenturf",
            email = "willem.veelenturf@gmail.com",
            password = "123456",
        )

    @Test
    fun `register user with password`() {
        val account = userAccountService.createUserAccountPassword(passwordForm)

        Assertions.assertNotNull(account.account.internalId)
        Assertions.assertNotNull(account.user.internalId)
        Assertions.assertNotNull(account.user.code)

        Assertions.assertTrue(passwordEncoder.matches(passwordForm.password, account.account.secret))

        Assertions.assertEquals(1, userService.findAll().count())
    }

    @Test
    fun `register user with password twice`() {
        userAccountService.createUserAccountPassword(passwordForm.copy())
//        assertFailsWith<UserAccountExistsException> {
//            userAccountService.createUserAccountPassword(passwordForm.copy())
//        }
    }

    @Test
    fun `test register oauth user`() {
        val form =
            UserAccountOauthForm(
                name = passwordForm.name,
                email = passwordForm.email,
                provider = UserAccountOauthProvider.GOOGLE,
                reference = "123123123",
            )
        val account = userAccountService.createUserAccountOauth(form)

        Assertions.assertNotNull(account.account.internalId)
        Assertions.assertNotNull(account.user.internalId)
        Assertions.assertNotNull(account.user.code)

        Assertions.assertEquals(form.reference, account.account.reference)
    }

    @Test
    fun `generate reset code for user that doesn't exist`() {
        Assertions.assertThrows(UserAccountNotFoundForUserCode::class.java) {
            userAccountService.generateResetCodeForUserCode("doesn't exist")
        }
    }

    @Test
    fun `reset password with wrong reset code`() {
        Assertions.assertNull(userAccountService.resetPasswordWithResetCode("wrong!", "password"))
    }

    @Test
    fun `generate and reset password with reset code`() {
        val userAccount = userAccountService.createUserAccountPassword(passwordForm.copy())
        Assertions.assertNull(userAccount.account.resetCode)
        userAccountService.generateResetCodeForUserCode(userAccount.user.code)
        val resetCode = userAccountService.findUserAccountPasswordByUserEmail(passwordForm.email)?.account?.resetCode
        Assertions.assertNotNull(resetCode)
        userAccountService.resetPasswordWithResetCode(resetCode!!, "password")
        val account = userAccountService.findUserAccountPasswordByUserEmail(passwordForm.email)!!
        Assertions.assertNull(account.account.resetCode)
        Assertions.assertTrue(passwordEncoder.matches("password", account.account.secret))
    }

    @Test
    fun `generate new password with old password`() {
        val userAccount = userAccountService.createUserAccountPassword(passwordForm.copy())
        val newPassword = "password"
        Assertions.assertNotNull(userAccount.account.secret)

        userAccountService.resetPasswordWithNew(userAccount.user.code, passwordForm.password, newPassword)
        val account = userAccountService.findUserAccountPasswordByUserEmail(passwordForm.email)!!
        Assertions.assertNotNull(account.account.secret)
        Assertions.assertTrue(passwordEncoder.matches(newPassword, account.account.secret))
    }

    @Test
    fun `generate new password with old password non matching old password should throw an exception`() {
        val userAccount = userAccountService.createUserAccountPassword(passwordForm.copy())
        val newPassword = "password"
        Assertions.assertNotNull(userAccount.account.secret)

        Assertions.assertThrows(UserAccountNotFoundWrongOldPasswordException::class.java) {
            userAccountService.resetPasswordWithNew(userAccount.user.code, "randompassword", newPassword)
        }

        val account = userAccountService.findUserAccountPasswordByUserEmail(passwordForm.email)!!
        Assertions.assertNotNull(account.account.secret)
        Assertions.assertFalse(passwordEncoder.matches(newPassword, account.account.secret))
    }

    @Test
    fun `generate new password with old password should not be the same as oldpassword`() {
        val userAccount = userAccountService.createUserAccountPassword(passwordForm.copy())
        val newPassword = passwordForm.password

        Assertions.assertNotNull(userAccount.account.secret)

        Assertions.assertThrows(UserAccounNewPasswordMatchesOldPasswordException::class.java) {
            userAccountService.resetPasswordWithNew(userAccount.user.code, passwordForm.password, newPassword)
            val account = userAccountService.findUserAccountPasswordByUserEmail(passwordForm.email)!!
            Assertions.assertNotNull(account.account.secret)
            Assertions.assertTrue(passwordEncoder.matches(newPassword, account.account.secret))
        }
    }

    @Test
    fun `request reset via email`() {
        Assertions.assertNull(userAccountService.createUserAccountPassword(passwordForm.copy()).account.resetCode)
        userAccountService.generateResetCodeForUserEmail(passwordForm.email)
        Assertions.assertNotNull(userAccountService.findUserAccountPasswordByUserEmail(passwordForm.email)?.account?.resetCode)
    }

    @Test
    fun `create user account password without password`() {
        val user =
            userService.create(
                UserForm(
                    name = "Pino",
                    email = "pino@sesamstreet.xx",
                ),
            )
        userAccountService.createUserAccountPasswordWithoutPassword(user.code)

        val account = userAccountService.findUserAccountPasswordByUserEmail(user.email)

        Assertions.assertNotNull(account)
    }

    @Test
    fun `create user account password without password create twice`() {
        val user =
            userService.create(
                UserForm(
                    name = "Pino",
                    email = "pino@sesamstreet.xx",
                ),
            )
        userAccountService.createUserAccountPasswordWithoutPassword(user.code)
        Assertions.assertThrows(UserAccountExistsException::class.java) {
            userAccountService.createUserAccountPasswordWithoutPassword(user.code)
        }
    }

    @Test
    fun `delete user with account password`() {
        val account = userAccountService.createUserAccountPassword(passwordForm.copy())

        userService.delete(account.user.code)

        Assertions.assertNull(userService.findByCode(account.user.code))
        Assertions.assertEquals(0, userAccountPasswordRepository.findAll().count())
    }

    @Test
    fun `create account key for user with label`() {
        var label = "1 2 3 my key"
        val account = userAccountService.createUserAccountPassword(passwordForm.copy())
        val generatedKey = userAccountService.generateKeyForUserCode(account.user.code, label)
        val foundAccountKey = userAccountService.findUserAccountKeyByKey(generatedKey?.plainKey!!)
        Assertions.assertEquals(label, foundAccountKey?.account?.label)
    }
}
