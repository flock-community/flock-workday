package community.flock.eco.workday.application.cv.adapters.outbound.database

import community.flock.eco.workday.WorkdayIntegrationTest
import community.flock.eco.workday.application.cv.adapters.outbound.database.mappers.CvSnapshotJson
import community.flock.eco.workday.application.cv.domain.model.CvForm
import community.flock.eco.workday.application.cv.domain.model.CvLanguage
import community.flock.eco.workday.application.cv.domain.services.CvService
import community.flock.eco.workday.helpers.CreateHelper
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.time.Instant
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import community.flock.eco.workday.application.cv.adapters.outbound.database.model.CvRevision as CvRevisionEntity

/** What the database holds of a CV, and how the domain service reads and writes it through the adapters. */
class CvPersistenceAdapterTest(
    @Autowired private val createHelper: CreateHelper,
    @Autowired private val cvService: CvService,
    @Autowired private val cvRepository: CvRepository,
    @Autowired private val cvRevisionRepository: CvRevisionRepository,
    @Autowired private val cvTransactionAdapter: CvTransactionAdapter,
) : WorkdayIntegrationTest() {
    @Test
    fun `a revision stored before item ids existed still loads and can be restored`() {
        val person = createHelper.createPersonEntity("Tommy", "Dog")
        val cv = createHelper.createCv(person, name = "Algemeen")
        val savedAt = Instant.now().minus(30, ChronoUnit.DAYS).truncatedTo(ChronoUnit.MILLIS)
        val old =
            """{"name":"Algemeen","language":"NL","place":"Hilversum","phone":null,"summary":"As it was.",""" +
                """"experiences":[{"from":"2020-06","to":"2022-11","role":"Engineer","client":"DHL","employer":"Flock",""" +
                """"technologies":["React","Kafka"],"description":"Built the portal.","logoId":null}],""" +
                """"skills":[{"category":"Tools","name":"Git","level":4}],"education":null,"subjects":null,"languages":"Dutch"}"""
        val revision =
            cvRevisionRepository.save(
                CvRevisionEntity(cv = cvRepository.findByCode(cv.code)!!, savedAt = savedAt, content = old),
            )

        assertThat(cvService.findRevisions(cv.code).map { it.id }).containsExactly(revision.id)

        val earlier = cvService.findRevision(cvService.findByCode(cv.code)!!, revision.id)!!
        assertThat(earlier.updatedAt).isEqualTo(savedAt)
        assertThat(earlier.summary).isEqualTo("As it was.")
        assertThat(earlier.place).isEqualTo("Hilversum")
        assertThat(earlier.languages).isEqualTo("Dutch")
        earlier.experiences.single().let {
            assertThat(it.from).isEqualTo(YearMonth.of(2020, 6))
            assertThat(it.to).isEqualTo(YearMonth.of(2022, 11))
            assertThat(it.client).isEqualTo("DHL")
            assertThat(it.technologies).containsExactly("React", "Kafka")
            assertThat(it.description).isEqualTo("Built the portal.")
        }
        earlier.skills.single().let {
            assertThat(it.category).isEqualTo("Tools")
            assertThat(it.name).isEqualTo("Git")
            assertThat(it.level).isEqualTo(4)
        }

        val restored = cvService.restore(cv.code, revision.id)!!
        assertThat(restored.summary).isEqualTo("As it was.")
        assertThat(restored.experiences.single().client).isEqualTo("DHL")
        // What the CV held until the restore became a revision, in the format of today
        val kept =
            cvRevisionRepository
                .findAll()
                .single { it.id != revision.id }
        assertThat(
            kept.content,
        ).startsWith("""{"name":"Algemeen","language":"NL","place":null,"phone":null,"summary":"Engineer at heart.",""")
        assertThat(kept.content).contains(
            """"experiences":[{"id":"${cv.experiences.single().itemId}","from":"2024-08","to":null,"role":"Software Engineer",""" +
                """"client":"ING","employer":"Flock","technologies":["Kotlin","React"],"description":null,"logoId":null}]""",
        )
        assertThat(kept.content).endsWith(""""skills":[],"education":null,"subjects":null,"languages":null}""")
        // The old row is left as it was stored
        assertThat(cvRevisionRepository.findById(revision.id).get().content).isEqualTo(old)
    }

    @Test
    fun `a copy keeps what it agreed with its base as the JSON of the base`() {
        val person = createHelper.createPersonEntity("Tommy", "Dog")
        val base = createHelper.createCv(person, name = "Algemeen")
        val copy = createHelper.createCv(person, name = "ING")

        val stored = cvRepository.findByCode(copy.code)!!
        assertThat(stored.basedOn?.code).isEqualTo(base.code)
        assertThat(stored.baseSnapshot).isEqualTo(CvSnapshotJson.write(base.snapshot()))
        assertThat(cvRepository.findByCode(base.code)!!.baseSnapshot).isNull()

        val read = cvService.findByCode(copy.code)!!
        assertThat(read.baseSnapshot).isEqualTo(base.snapshot())
        assertThat(read.basedOn?.internalId).isEqualTo(base.internalId)
        assertThat(cvService.syncStatus(read)!!.offers).isEmpty()
    }

    @Test
    fun `what a unit of work stored is undone when it fails`() {
        val person = createHelper.createPersonEntity("Tommy", "Dog")
        val form = CvForm(personId = person.uuid, name = "Algemeen", language = CvLanguage.NL)

        assertThatThrownBy {
            cvTransactionAdapter.inTransaction {
                cvService.create(form)
                throw IllegalStateException("after the CV was saved")
            }
        }.isInstanceOf(IllegalStateException::class.java)

        assertThat(cvRepository.findByPersonUuidAndNameIgnoreCase(person.uuid, "Algemeen")).isNull()
    }

    @Test
    fun `an update that is refused keeps no revision`() {
        val person = createHelper.createPersonEntity("Tommy", "Dog")
        val cv = createHelper.createCv(person, name = "Algemeen")
        createHelper.createCv(person, name = "ING")
        val form =
            CvForm(personId = person.uuid, name = "Algemeen", language = CvLanguage.EN, summary = "Changed.")

        // A base with copies keeps its language
        assertThatThrownBy { cvService.update(cv.code, form) }.hasMessageContaining("is the base of other CVs")

        assertThat(cvService.findRevisions(cv.code)).isEmpty()
        assertThat(cvService.findByCode(cv.code)!!.summary).isEqualTo("Engineer at heart.")
    }
}
