package community.flock.eco.workday.application.user.adapters.outbound.database

import community.flock.eco.workday.application.common.adapters.outbound.database.toNullable
import community.flock.eco.workday.application.user.adapters.outbound.database.model.User
import community.flock.eco.workday.config.UserTestConfig
import jakarta.transaction.Transactional
import org.junit.jupiter.api.Assertions.assertEquals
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
class UserRepositoryTest(
    @Autowired private val userRepository: UserRepository,
) {
    @Test
    fun `save user via repository`() {
        userRepository.save(
            User(
                name = "User Name",
                email = "user@gmail.com",
            ),
        )

        val res =
            userRepository
                .findByEmail("user@gmail.com")
                .toNullable()

        assertEquals("User Name", res!!.name)
    }
}
