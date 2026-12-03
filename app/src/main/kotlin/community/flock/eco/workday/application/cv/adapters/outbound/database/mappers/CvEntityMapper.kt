package community.flock.eco.workday.application.cv.adapters.outbound.database.mappers

import community.flock.eco.workday.application.cv.adapters.outbound.database.model.CvClientExperienceRow
import community.flock.eco.workday.application.cv.adapters.outbound.database.model.CvRevisionContentRow
import community.flock.eco.workday.application.cv.adapters.outbound.database.model.CvRevisionSummaryRow
import community.flock.eco.workday.application.cv.adapters.outbound.person.toCvPerson
import community.flock.eco.workday.application.cv.domain.model.Cv
import community.flock.eco.workday.application.cv.domain.model.CvClientExperience
import community.flock.eco.workday.application.cv.domain.model.CvExperience
import community.flock.eco.workday.application.cv.domain.model.CvRevision
import community.flock.eco.workday.application.cv.domain.model.CvRevisionContent
import community.flock.eco.workday.application.cv.domain.model.CvRevisionSummary
import community.flock.eco.workday.application.cv.domain.model.CvSkill
import community.flock.eco.workday.application.person.adapters.outbound.database.mappers.toDomain
import community.flock.kmapper.mapper
import community.flock.eco.workday.application.cv.adapters.outbound.database.model.Cv as CvEntity
import community.flock.eco.workday.application.cv.adapters.outbound.database.model.CvExperience as CvExperienceEntity
import community.flock.eco.workday.application.cv.adapters.outbound.database.model.CvRevision as CvRevisionEntity
import community.flock.eco.workday.application.cv.adapters.outbound.database.model.CvSkill as CvSkillEntity
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person as PersonEntity

/** The base of a copy comes along; a base is a copy of nothing, so this ends there. */
fun CvEntity.toDomain(): Cv = toDomain(emptySet())

/**
 * [seen] are the ids of the CVs this one is mapped as the base of. While a CV is being
 * made the base, the base before it is already a copy of it and it is still a copy of
 * that base: the circle is cut where it closes.
 */
private fun CvEntity.toDomain(seen: Set<Long>): Cv =
    mapper {
        internalId = it.id
        person = it.person.toDomain().toCvPerson()
        // Copied: the lists of an entity are Hibernate's own
        experiences = it.experiences.map { experience -> experience.toDomain() }
        skills = it.skills.map { skill -> skill.toDomain() }
        basedOn = it.basedOn?.takeIf { base -> base.id !in seen && base.id != it.id }?.toDomain(seen + it.id)
        baseSnapshot = it.baseSnapshot?.let(CvSnapshotJson::read)
    }

/** The entity to save for [this] CV; [person] and [basedOn] are the entities it refers to. */
fun Cv.toEntity(
    person: PersonEntity,
    basedOn: CvEntity?,
): CvEntity =
    mapper {
        id = it.internalId
        this.person = person
        experiences = it.experiences.map { experience -> experience.toEntity() }
        skills = it.skills.map { skill -> skill.toEntity() }
        this.basedOn = basedOn
        baseSnapshot = it.baseSnapshot?.let(CvSnapshotJson::write)
    }

fun CvExperienceEntity.toDomain(): CvExperience =
    mapper {
        technologies = it.technologies.toList()
    }

fun CvExperience.toEntity(): CvExperienceEntity = mapper()

fun CvSkillEntity.toDomain(): CvSkill = mapper()

fun CvSkill.toEntity(): CvSkillEntity = mapper()

fun CvRevisionEntity.toDomain(): CvRevision =
    mapper {
        cv = it.cv.toDomain()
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

fun CvClientExperienceRow.toDomain(): CvClientExperience =
    mapper {
        experience = it.experience.toDomain()
    }
