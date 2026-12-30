package community.flock.eco.workday.application.cv.domain.model

import java.time.Instant
import java.time.YearMonth
import java.util.UUID

/** The language a CV is written in. */
enum class CvLanguage {
    NL,
    EN,
}

/**
 * The curriculum vitae of a person, as Flock sends it to clients: a few personal
 * details, a profile text ([summary]), the working experience, a skills matrix and
 * the [education], [subjects] of expertise and spoken [languages] as free text.
 * Name, e-mail and date of birth are not copied onto the CV; they come from the [person].
 *
 * A person can have several CVs, each a version with its own [name] (say "2025 NL" or
 * "Frontend EN"); every save keeps the content before it as a [CvRevision].
 *
 * Per language one CV of a person is the [base], kept up to date; the others are copies
 * of it, made for a client or a role. A copy knows the base it was [basedOn] and when that
 * base had been saved when the copy was made ([basedOnUpdatedAt]; unknown for a CV that
 * became a copy because another CV was made the base). A person with several CVs in a
 * language from before bases existed has none until one is picked.
 */
data class Cv(
    val internalId: Long = 0,
    val code: String = UUID.randomUUID().toString(),
    val person: CvPerson,
    val name: String,
    val language: CvLanguage,
    val place: String? = null,
    val phone: String? = null,
    val summary: String? = null,
    val experiences: List<CvExperience> = emptyList(),
    val skills: List<CvSkill> = emptyList(),
    val education: String? = null,
    val subjects: String? = null,
    val languages: String? = null,
    val updatedAt: Instant = Instant.now(),
    val base: Boolean = false,
    val basedOn: Cv? = null,
    val basedOnUpdatedAt: Instant? = null,
    /**
     * For a copy: the base as this copy last agreed with it, field by field. A field
     * that still equals it follows the base; one that differs is tailored.
     */
    val baseSnapshot: CvSnapshot? = null,
    /** The job this CV is offered for, if any. It is no content: a revision or a copy does not take it along. */
    val job: CvJob? = null,
) {
    /** The content of this CV, as a revision keeps it and as a copy is compared with its base. */
    fun snapshot() =
        CvSnapshot(
            name = name,
            language = language,
            place = place,
            phone = phone,
            summary = summary,
            experiences =
                experiences.map {
                    CvSnapshot.Experience(
                        id = it.itemId.toString(),
                        from = it.from.toString(),
                        to = it.to?.toString(),
                        role = it.role,
                        client = it.client,
                        employer = it.employer,
                        technologies = it.technologies,
                        description = it.description,
                        logoId = it.logoId?.toString(),
                    )
                },
            skills = skills.map { CvSnapshot.Skill(id = it.itemId.toString(), category = it.category, name = it.name, level = it.level) },
            education = education,
            subjects = subjects,
            languages = languages,
        )

    // A CV is personal data: it is named in a log without its content
    override fun toString(): String = "Cv(id=$internalId, code=$code, person=${person.uuid}, name='$name', language=$language)"

    companion object {
        /** Room for a few paragraphs of profile or assignment text. */
        const val CV_TEXT_LENGTH = 10000

        const val CV_NAME_LENGTH = 100

        /** Room for a list of degrees, subjects or languages. */
        const val CV_SECTION_LENGTH = 2000
    }
}

/**
 * One assignment or job on a CV: from [from] up to and including [to] (no [to] means
 * it is the current one), working as [role] for [client], optionally via an
 * [employer] such as Flock. Its [itemId] stays the same when the CV is saved, and a
 * copy shares it with the assignment of the base it came from.
 */
data class CvExperience(
    val from: YearMonth,
    val to: YearMonth? = null,
    val role: String,
    val client: String,
    val employer: String? = null,
    val technologies: List<String> = emptyList(),
    val description: String? = null,
    /** The logo to show with the assignment; a deleted logo leaves none. */
    val logoId: UUID? = null,
    val itemId: UUID = UUID.randomUUID(),
)

/**
 * A skill in the skills matrix of a CV, grouped by [category] (Programming, Tools, ...)
 * and rated from 1 to 5 stars; no [level] means it is listed without a rating. Its
 * [itemId] works like that of [CvExperience].
 */
data class CvSkill(
    val category: String? = null,
    val name: String,
    val level: Int? = null,
    val itemId: UUID = UUID.randomUUID(),
)
