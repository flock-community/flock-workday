package community.flock.eco.workday.application.cv.adapters.inbound.mappers

import community.flock.eco.workday.application.cv.domain.model.Cv
import community.flock.eco.workday.application.cv.domain.model.CvClientExperience
import community.flock.eco.workday.application.cv.domain.model.CvExperience
import community.flock.eco.workday.application.cv.domain.model.CvExperienceForm
import community.flock.eco.workday.application.cv.domain.model.CvForm
import community.flock.eco.workday.application.cv.domain.model.CvInvalidInputException
import community.flock.eco.workday.application.cv.domain.model.CvLanguage
import community.flock.eco.workday.application.cv.domain.model.CvPerson
import community.flock.eco.workday.application.cv.domain.model.CvRevisionSummary
import community.flock.eco.workday.application.cv.domain.model.CvSkillForm
import community.flock.eco.workday.application.cv.domain.model.CvSyncAction
import community.flock.eco.workday.application.cv.domain.services.CvSyncService
import community.flock.wirespec.kotlin.Wirespec
import java.time.YearMonth
import java.util.UUID
import community.flock.eco.workday.api.model.Cv as CvApi
import community.flock.eco.workday.api.model.CvClientExperience as CvClientExperienceApi
import community.flock.eco.workday.api.model.CvExperience as CvExperienceApi
import community.flock.eco.workday.api.model.CvExperienceForm as CvExperienceFormApi
import community.flock.eco.workday.api.model.CvForm as CvFormApi
import community.flock.eco.workday.api.model.CvJob as CvJobApi
import community.flock.eco.workday.api.model.CvLanguage as CvLanguageApi
import community.flock.eco.workday.api.model.CvRevision as CvRevisionApi
import community.flock.eco.workday.api.model.CvSkill as CvSkillApi
import community.flock.eco.workday.api.model.CvSync as CvSyncApi
import community.flock.eco.workday.api.model.CvSyncAction as CvSyncActionApi
import community.flock.eco.workday.api.model.CvSyncItem as CvSyncItemApi
import community.flock.eco.workday.api.model.CvSyncKind as CvSyncKindApi
import community.flock.eco.workday.api.model.Person as PersonApi

// Written out instead of mapped with K-Mapper: nearly every field changes its type on the way
// (ids, months and instants become strings, and back), so a generic mapping would say little.

/** The CV with its person; [photo] is the photo of that person as a data URL. */
fun Cv.produce(photo: String?) =
    CvApi(
        id = internalId,
        code = code,
        name = name,
        language = language.produce(),
        place = place,
        phone = phone,
        summary = summary,
        experiences = experiences.map { it.produce() },
        skills = skills.map { CvSkillApi(id = it.itemId.toString(), category = it.category, name = it.name, level = it.level) },
        education = education,
        subjects = subjects,
        languages = languages,
        updatedAt = updatedAt.toString(),
        person = person.produce(photo),
        base = base,
        basedOn = basedOn?.code,
        basedOnUpdatedAt = basedOnUpdatedAt?.toString(),
        job = job?.let { CvJobApi(code = it.code, title = it.title) },
    )

fun CvExperience.produce() =
    CvExperienceApi(
        id = itemId.toString(),
        from = from.toString(),
        to = to?.toString(),
        role = role,
        client = client,
        employer = employer,
        technologies = technologies,
        description = description,
        logoId = logoId?.toString(),
    )

fun CvClientExperience.produce() =
    CvClientExperienceApi(
        personId = personUuid.toString(),
        personName = "$firstname $lastname",
        cv = cvCode,
        language = language.produce(),
        experience = experience.produce(),
    )

fun CvSyncService.Status.produce(base: String) =
    CvSyncApi(base = base, offers = offers.map { it.produce() }, tailored = tailored.map { it.produce() })

private fun CvSyncService.Item.produce() =
    CvSyncItemApi(
        address = address,
        label = label,
        kind = CvSyncKindApi.valueOf(kind.name),
        base = base,
        copy = copy,
        outdated = outdated,
    )

fun CvSyncActionApi.consume() = CvSyncAction.valueOf(name)

fun CvRevisionSummary.produce() = CvRevisionApi(id = id.toString(), savedAt = savedAt.toString())

private fun CvLanguage.produce() =
    when (this) {
        CvLanguage.NL -> CvLanguageApi.NL
        CvLanguage.EN -> CvLanguageApi.EN
    }

private fun CvLanguageApi.consume() =
    when (this) {
        CvLanguageApi.NL -> CvLanguage.NL
        CvLanguageApi.EN -> CvLanguage.EN
    }

/**
 * The CV shows name, e-mail and date of birth of the person, so those are included. The
 * address and the user of the person are left out on purpose, unlike the person API.
 */
private fun CvPerson.produce(photo: String?) =
    PersonApi(
        id = internalId,
        uuid = uuid.toString(),
        firstname = firstname,
        lastname = lastname,
        email = email,
        position = position,
        number = number,
        birthdate = birthdate?.toString(),
        joinDate = joinDate?.toString(),
        active = active,
        lastActiveAt = lastActiveAt?.toString(),
        reminders = reminders,
        receiveEmail = receiveEmail,
        shoeSize = shoeSize,
        shirtSize = shirtSize,
        googleDriveId = googleDriveId,
        address = null,
        user = null,
        fullName = "$firstname $lastname",
        photo = photo,
    )

/**
 * The contract (cvs.ws) states which fields are required and what their values look
 * like; the refined types are checked here. [personId] is the person the CV is of,
 * which the controller decides.
 */
fun CvFormApi.consume(personId: UUID): CvForm =
    CvForm(
        personId = personId,
        name = name.validated("name").value.trim(),
        language = language.consume(),
        place = place,
        phone = phone,
        summary = summary,
        experiences = experiences.orEmpty().mapIndexed { index, it -> it.consume("experiences[$index]") },
        skills =
            skills.orEmpty().mapIndexed { index, it ->
                CvSkillForm(
                    id =
                        it.id
                            ?.validated("skills[$index].id")
                            ?.value
                            ?.let(UUID::fromString),
                    category = it.category,
                    name = it.name.validated("skills[$index].name").value,
                    level = it.level,
                )
            },
        education = education,
        subjects = subjects,
        languages = languages,
        basedOn = basedOn?.trim()?.ifEmpty { null },
        jobCode = jobCode?.trim()?.ifEmpty { null },
    )

private fun CvExperienceFormApi.consume(field: String) =
    CvExperienceForm(
        id = id?.validated("$field.id")?.value?.let(UUID::fromString),
        from = YearMonth.parse(from.validated("$field.from").value),
        to = to?.validated("$field.to")?.value?.let(YearMonth::parse),
        role = role.validated("$field.role").value.trim(),
        client = client.validated("$field.client").value.trim(),
        employer = employer,
        technologies = technologies.orEmpty(),
        description = description,
        logoId = logoId?.validated("$field.logoId")?.value?.let(UUID::fromString),
    )

/** Applies the refined type's pattern from the contract; a violation is a 400 with the field name. */
fun <T : Wirespec.Refined<String>> T.validated(field: String): T =
    when {
        validate() -> this
        value.isBlank() -> throw CvInvalidInputException("$field is required")
        else -> throw CvInvalidInputException("$field is invalid")
    }
