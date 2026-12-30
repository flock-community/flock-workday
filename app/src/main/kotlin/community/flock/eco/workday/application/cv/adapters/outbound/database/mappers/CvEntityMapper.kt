package community.flock.eco.workday.application.cv.adapters.outbound.database.mappers

import community.flock.eco.workday.application.cv.adapters.outbound.database.model.CvClientExperienceRow
import community.flock.eco.workday.application.cv.adapters.outbound.database.model.CvRevisionContentRow
import community.flock.eco.workday.application.cv.adapters.outbound.database.model.CvRevisionSummaryRow
import community.flock.eco.workday.application.cv.domain.model.Cv
import community.flock.eco.workday.application.cv.domain.model.CvClientExperience
import community.flock.eco.workday.application.cv.domain.model.CvExperience
import community.flock.eco.workday.application.cv.domain.model.CvJob
import community.flock.eco.workday.application.cv.domain.model.CvPerson
import community.flock.eco.workday.application.cv.domain.model.CvRevision
import community.flock.eco.workday.application.cv.domain.model.CvRevisionContent
import community.flock.eco.workday.application.cv.domain.model.CvRevisionSummary
import community.flock.eco.workday.application.cv.domain.model.CvSkill
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.cv.adapters.outbound.database.model.Cv as CvEntity
import community.flock.eco.workday.application.cv.adapters.outbound.database.model.CvExperience as CvExperienceEntity
import community.flock.eco.workday.application.cv.adapters.outbound.database.model.CvRevision as CvRevisionEntity
import community.flock.eco.workday.application.cv.adapters.outbound.database.model.CvSkill as CvSkillEntity

/**
 * The base of a copy comes along; a base is a copy of nothing, so this ends there. [personOf]
 * gives the person of a person id, which the adapter loads from the person slice, and [jobOf]
 * the job of a job id, from the job slice.
 */
fun CvEntity.toDomain(
    personOf: (Long) -> CvPerson,
    jobOf: (Long) -> CvJob?,
): Cv = toDomain(personOf, jobOf, emptySet())

/**
 * [seen] are the ids of the CVs this one is mapped as the base of. While a CV is being
 * made the base, the base before it is already a copy of it and it is still a copy of
 * that base: the circle is cut where it closes.
 */
private fun CvEntity.toDomain(
    personOf: (Long) -> CvPerson,
    jobOf: (Long) -> CvJob?,
    seen: Set<Long>,
): Cv =
    mapper {
        internalId = it.id
        person = personOf(it.personId)
        // Copied: the lists of an entity are Hibernate's own
        experiences = it.experiences.map { experience -> experience.toDomain() }
        skills = it.skills.map { skill -> skill.toDomain() }
        basedOn = it.basedOn?.takeIf { base -> base.id !in seen && base.id != it.id }?.toDomain(personOf, jobOf, seen + it.id)
        baseSnapshot = it.baseSnapshot?.let(CvSnapshotJson::read)
        job = it.jobId?.let(jobOf)
    }

/** The entity to save for [this] CV; [basedOn] is the entity of the CV it is a copy of. */
fun Cv.toEntity(basedOn: CvEntity?): CvEntity =
    mapper {
        id = it.internalId
        personId = it.person.internalId
        experiences = it.experiences.map { experience -> experience.toEntity() }
        skills = it.skills.map { skill -> skill.toEntity() }
        this.basedOn = basedOn
        baseSnapshot = it.baseSnapshot?.let(CvSnapshotJson::write)
        jobId = it.job?.internalId
    }

fun CvExperienceEntity.toDomain(): CvExperience =
    mapper {
        technologies = it.technologies.toList()
    }

fun CvExperience.toEntity(): CvExperienceEntity = mapper()

fun CvSkillEntity.toDomain(): CvSkill = mapper()

fun CvSkill.toEntity(): CvSkillEntity = mapper()

fun CvRevisionEntity.toDomain(
    personOf: (Long) -> CvPerson,
    jobOf: (Long) -> CvJob?,
): CvRevision =
    mapper {
        cv = it.cv.toDomain(personOf, jobOf)
        content = CvSnapshotJson.read(it.content)
    }

/** The entity to save for [this] revision; [cv] is the entity of the CV it belongs to. */
fun CvRevision.toEntity(cv: CvEntity): CvRevisionEntity =
    mapper {
        this.cv = cv
        content = CvSnapshotJson.write(it.content)
    }

fun CvRevisionSummaryRow.toDomain() = CvRevisionSummary(id = id, savedAt = savedAt)

fun CvRevisionContentRow.toDomain() = CvRevisionContent(savedAt = savedAt, content = CvSnapshotJson.read(content))

/** The domain row of [this] row; [person] is the person its person id refers to. */
fun CvClientExperienceRow.toDomain(person: CvPerson): CvClientExperience =
    mapper {
        personUuid = person.uuid
        firstname = person.firstname
        lastname = person.lastname
        experience = it.experience.toDomain()
    }
