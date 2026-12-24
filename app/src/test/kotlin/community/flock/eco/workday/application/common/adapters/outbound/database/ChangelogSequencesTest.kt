package community.flock.eco.workday.application.common.adapters.outbound.database

import community.flock.eco.workday.WorkdayIntegrationTest
import jakarta.persistence.EntityManagerFactory
import liquibase.integration.spring.SpringLiquibase
import org.hibernate.engine.spi.SessionFactoryImplementor
import org.hibernate.id.enhanced.SequenceStyleGenerator
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.core.io.DefaultResourceLoader
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.datasource.DriverManagerDataSource

/**
 * The other tests run on the schema Hibernate makes itself, sequences included, so they don't
 * notice a sequence that the changelogs, and with them the real database, lack.
 */
class ChangelogSequencesTest(
    @Autowired private val entityManagerFactory: EntityManagerFactory,
) : WorkdayIntegrationTest() {
    private val dataSource =
        DriverManagerDataSource(
            "jdbc:h2:mem:changelog-sequences;DB_CLOSE_DELAY=-1;MODE=PostgreSQL;CASE_INSENSITIVE_IDENTIFIERS=TRUE",
            "sa",
            "",
        )

    @Test
    fun `the changelogs make every sequence Hibernate takes ids from`() {
        val expected = sequencesOfHibernate()
        assertTrue("user_group_seq" in expected)

        assertEquals(emptySet<String>(), expected - sequencesOfChangelogs())
    }

    private fun sequencesOfHibernate(): Set<String> {
        val metamodel = entityManagerFactory.unwrap(SessionFactoryImplementor::class.java).mappingMetamodel
        return buildSet {
            metamodel.forEachEntityDescriptor { descriptor ->
                (descriptor.generator as? SequenceStyleGenerator)
                    ?.let {
                        add(
                            it.databaseStructure.physicalName.objectName.text
                                .lowercase(),
                        )
                    }
            }
        }
    }

    private fun sequencesOfChangelogs(): Set<String> {
        SpringLiquibase()
            .also {
                it.dataSource = dataSource
                it.changeLog = "classpath:/db/changelog/db.changelog-master.yaml"
                it.resourceLoader = DefaultResourceLoader()
            }.afterPropertiesSet()
        return JdbcTemplate(dataSource)
            .queryForList("SELECT sequence_name FROM information_schema.sequences", String::class.java)
            .map { it.lowercase() }
            .toSet()
    }
}
