package community.flock.eco.workday.application.cv.adapters.outbound.database.mappers

import community.flock.eco.workday.application.cv.domain.model.CvLanguage
import community.flock.eco.workday.application.cv.domain.model.CvSnapshot
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

/** The JSON of a snapshot is what the rows in the database hold: its format may not move. */
class CvSnapshotJsonTest {
    private val snapshot =
        CvSnapshot(
            name = "Algemeen",
            language = CvLanguage.NL,
            place = "Hilversum",
            summary = "Engineer at heart.",
            experiences =
                listOf(
                    CvSnapshot.Experience(
                        id = "6f1c1d0e-9d3b-4c53-8f0a-0d2f3f1f7a11",
                        from = "2024-08",
                        role = "Software Engineer",
                        client = "ING",
                        employer = "Flock",
                        technologies = listOf("Kotlin", "HTML, CSS"),
                        logoId = "0b0e7f4e-5d0f-4c62-9a57-6a3d6c0a2b9c",
                    ),
                ),
            skills =
                listOf(
                    CvSnapshot.Skill(id = "a3c5b1a2-1111-4222-8333-444455556666", category = "Programming", name = "Kotlin", level = 5),
                ),
            languages = "Dutch",
        )

    private val json =
        """{"name":"Algemeen","language":"NL","place":"Hilversum","phone":null,"summary":"Engineer at heart.",""" +
            """"experiences":[{"id":"6f1c1d0e-9d3b-4c53-8f0a-0d2f3f1f7a11","from":"2024-08","to":null,""" +
            """"role":"Software Engineer","client":"ING","employer":"Flock","technologies":["Kotlin","HTML, CSS"],""" +
            """"description":null,"logoId":"0b0e7f4e-5d0f-4c62-9a57-6a3d6c0a2b9c"}],""" +
            """"skills":[{"id":"a3c5b1a2-1111-4222-8333-444455556666","category":"Programming","name":"Kotlin","level":5}],""" +
            """"education":null,"subjects":null,"languages":"Dutch"}"""

    @Test
    fun `a snapshot is written as the JSON the database holds`() {
        assertThat(CvSnapshotJson.write(snapshot)).isEqualTo(json)
    }

    @Test
    fun `a stored snapshot is read back as it was`() {
        assertThat(CvSnapshotJson.read(json)).isEqualTo(snapshot)
    }

    @Test
    fun `a snapshot stored before assignments and skills had ids is read`() {
        val old =
            """{"name":"Algemeen","language":"EN","place":null,"phone":"0612345678","summary":null,""" +
                """"experiences":[{"from":"2020-06","to":"2022-11","role":"Engineer","client":"DHL","employer":null,""" +
                """"technologies":["React"],"description":"Built the portal.","logoId":null}],""" +
                """"skills":[{"category":null,"name":"Git","level":null}],"education":"Master","subjects":null,"languages":null}"""

        assertThat(CvSnapshotJson.read(old)).isEqualTo(
            CvSnapshot(
                name = "Algemeen",
                language = CvLanguage.EN,
                phone = "0612345678",
                experiences =
                    listOf(
                        CvSnapshot.Experience(
                            id = null,
                            from = "2020-06",
                            to = "2022-11",
                            role = "Engineer",
                            client = "DHL",
                            technologies = listOf("React"),
                            description = "Built the portal.",
                        ),
                    ),
                skills = listOf(CvSnapshot.Skill(id = null, name = "Git")),
                education = "Master",
            ),
        )
    }

    @Test
    fun `a snapshot that leaves out what it does not have is read`() {
        val sparse = """{"name":"Kort","language":"NL","experiences":[{"from":"2024-08","role":"Engineer","client":"ING"}]}"""

        assertThat(CvSnapshotJson.read(sparse)).isEqualTo(
            CvSnapshot(
                name = "Kort",
                language = CvLanguage.NL,
                experiences = listOf(CvSnapshot.Experience(from = "2024-08", role = "Engineer", client = "ING")),
            ),
        )
    }
}
