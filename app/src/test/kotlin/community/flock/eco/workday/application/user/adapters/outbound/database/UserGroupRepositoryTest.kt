package community.flock.eco.workday.application.user.adapters.outbound.database

import community.flock.eco.workday.application.user.adapters.outbound.database.model.UserGroup
import community.flock.eco.workday.config.UserTestConfig
import jakarta.transaction.Transactional
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase
import org.springframework.boot.test.autoconfigure.orm.jpa.AutoConfigureDataJpa
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.data.domain.Pageable
import org.springframework.test.context.ActiveProfiles

@ActiveProfiles("test")
@SpringBootTest(classes = [UserTestConfig::class])
@AutoConfigureTestDatabase
@AutoConfigureDataJpa
@Transactional
class UserGroupRepositoryTest(
    @Autowired private val usergroupRepository: UserGroupRepository,
) {
    @Test
    fun `save userGroup via repository`() {
        val userGroup =
            UserGroup(
                name = "group name",
            )

        usergroupRepository.save(userGroup)

        val res1 = usergroupRepository.findAllByNameIgnoreCaseContaining("GROUP NAME", Pageable.unpaged())
        assertEquals(1, res1.totalElements)
        assertEquals("group name", res1.content[0].name)
    }
}
