package community.flock.eco.workday.application.person.adapters.inbound.controllers

import community.flock.eco.workday.api.endpoint.DeletePerson
import community.flock.eco.workday.api.endpoint.GetPersonAll
import community.flock.eco.workday.api.endpoint.GetPersonByUuid
import community.flock.eco.workday.api.endpoint.GetPersonMe
import community.flock.eco.workday.api.endpoint.GetPersonPeriodicReviewsDue
import community.flock.eco.workday.api.endpoint.GetPersonPeriodicReviewsInternal
import community.flock.eco.workday.api.endpoint.GetPersonSpecialDates
import community.flock.eco.workday.api.endpoint.PostPerson
import community.flock.eco.workday.api.endpoint.PutPerson
import community.flock.eco.workday.application.common.adapters.inbound.mappers.toDomain
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.event.domain.model.PeriodicReviewDue
import community.flock.eco.workday.application.event.domain.services.PeriodicReviewService
import community.flock.eco.workday.application.person.adapters.inbound.mappers.produce
import community.flock.eco.workday.application.person.authority.PersonAuthority
import community.flock.eco.workday.application.person.domain.model.Address
import community.flock.eco.workday.application.person.domain.model.Person
import community.flock.eco.workday.application.person.domain.model.PersonForm
import community.flock.eco.workday.application.person.domain.model.PersonPhotoInvalidException
import community.flock.eco.workday.application.person.domain.model.PhotoChange
import community.flock.eco.workday.application.person.domain.model.decodeImage
import community.flock.eco.workday.application.person.domain.services.PersonService
import community.flock.eco.workday.application.user.domain.model.User
import community.flock.eco.workday.application.user.domain.services.UserService
import community.flock.kmapper.mapper
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.http.HttpStatus
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDate
import java.util.UUID
import community.flock.eco.workday.api.model.Address as AddressApi
import community.flock.eco.workday.api.model.PeriodicReviewDue as PeriodicReviewDueApi
import community.flock.eco.workday.api.model.Person as PersonApi
import community.flock.eco.workday.api.model.PersonForm as PersonFormApi

@RestController
class PersonController(
    private val service: PersonService,
    private val userService: UserService,
    private val periodicReviewService: PeriodicReviewService,
) : GetPersonAll.Handler,
    GetPersonByUuid.Handler,
    GetPersonMe.Handler,
    GetPersonSpecialDates.Handler,
    GetPersonPeriodicReviewsDue.Handler,
    GetPersonPeriodicReviewsInternal.Handler,
    PostPerson.Handler,
    PutPerson.Handler,
    DeletePerson.Handler {
    @PreAuthorize("isAuthenticated()")
    override suspend fun getPersonMe(request: GetPersonMe.Request): GetPersonMe.Response<*> {
        val user = currentUser() ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED)
        val person =
            service.findByUserCode(user.code)
                ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "No person found for current user")
        return GetPersonMe.Response200(person.externalize())
    }

    @PreAuthorize("hasAuthority('PersonAuthority.ADMIN')")
    override suspend fun getPersonAll(request: GetPersonAll.Request): GetPersonAll.Response<*> {
        requireAuthority(PersonAuthority.ADMIN)
        val q = request.queries
        val pageable = q.toPageable().toDomain()

        val page: Page<Person> =
            when {
                q.search != null -> service.findAllByFullName(pageable, q.search)
                q.active != null -> service.findAllByActive(pageable, q.active)
                else -> service.findAll(pageable)
            }
        val photos = service.findPhotos(page.content)
        return GetPersonAll.Response200(
            body = page.content.map { it.produce(photos[it.internalId]) },
            xTotal = page.totalElements.toInt(),
        )
    }

    @PreAuthorize("hasAuthority('PersonAuthority.READ')")
    override suspend fun getPersonByUuid(request: GetPersonByUuid.Request): GetPersonByUuid.Response<*> {
        val user = requireAuthority(PersonAuthority.READ)
        val uuid = UUID.fromString(request.path.uuid)
        val person =
            when {
                user.isAdmin() -> service.findByUuid(uuid)
                else -> service.findByUserCode(user.code)
            } ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "No Item found with this PersonUui")
        return GetPersonByUuid.Response200(person.externalize())
    }

    @PreAuthorize("hasAuthority('PersonAuthority.READ')")
    override suspend fun getPersonSpecialDates(request: GetPersonSpecialDates.Request): GetPersonSpecialDates.Response<*> {
        requireAuthority(PersonAuthority.READ)
        val start = LocalDate.parse(request.queries.start)
        val end = LocalDate.parse(request.queries.end)
        val events = service.findAllPersonEvents(start, end)
        val photos = service.findPhotos(events.map { it.person })
        return GetPersonSpecialDates.Response200(events.map { it.produce(photos[it.person.internalId]) })
    }

    @PreAuthorize("hasAuthority('PersonAuthority.READ')")
    override suspend fun getPersonPeriodicReviewsDue(
        request: GetPersonPeriodicReviewsDue.Request,
    ): GetPersonPeriodicReviewsDue.Response<*> {
        requireAuthority(PersonAuthority.READ)
        val before = LocalDate.parse(request.queries.before)
        val due = periodicReviewService.findAllDue(before)
        return GetPersonPeriodicReviewsDue.Response200(due.map { it.externalize() })
    }

    @PreAuthorize("hasAuthority('PersonAuthority.READ')")
    override suspend fun getPersonPeriodicReviewsInternal(
        request: GetPersonPeriodicReviewsInternal.Request,
    ): GetPersonPeriodicReviewsInternal.Response<*> {
        requireAuthority(PersonAuthority.READ)
        val internal = periodicReviewService.findAllInternal(LocalDate.now())
        return GetPersonPeriodicReviewsInternal.Response200(internal.map { it.externalize() })
    }

    @PreAuthorize("hasAuthority('PersonAuthority.WRITE')")
    override suspend fun postPerson(request: PostPerson.Request): PostPerson.Response<*> {
        val user = requireAuthority(PersonAuthority.WRITE)
        val form = request.body.internalize()
        val userCode = if (user.isAdmin()) form.userCode else user.code
        val created = checkingPhoto { service.create(form.copy(userCode = userCode)) }
        return PostPerson.Response200(created.externalize())
    }

    /**
     * Admins save the whole form of anybody. Who may read and write persons without being an
     * admin edits only their own personal details: the fields only an admin sets are kept.
     */
    @PreAuthorize(
        "hasAuthority('PersonAuthority.ADMIN') or (hasAuthority('PersonAuthority.READ') and hasAuthority('PersonAuthority.WRITE'))",
    )
    override suspend fun putPerson(request: PutPerson.Request): PutPerson.Response<*> {
        val user = currentUser() ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED)
        val form = request.body.internalize()
        val uuid = UUID.fromString(request.path.uuid)
        val allowed =
            when {
                user.isAdmin() -> form
                else ->
                    service.findByUuid(uuid)?.let { person ->
                        if (!person.isUser(user.code)) throw ResponseStatusException(HttpStatus.FORBIDDEN)
                        form.personalDetailsOf(person)
                    }
            }
        val updated =
            allowed?.let { checkingPhoto { service.update(uuid, it) } }
                ?: throw ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot perform PUT on given item. PersonUui cannot be found. Use POST Method",
                )
        return PutPerson.Response200(updated.externalize())
    }

    @PreAuthorize("hasAuthority('PersonAuthority.ADMIN')")
    override suspend fun deletePerson(request: DeletePerson.Request): DeletePerson.Response<*> {
        requireAuthority(PersonAuthority.ADMIN)
        service.deleteByUuid(UUID.fromString(request.path.uuid))
        return DeletePerson.Response204
    }

    private fun currentUser(): User? =
        SecurityContextHolder
            .getContext()
            .authentication
            ?.name
            ?.let(userService::findByCode)

    private fun requireAuthority(authority: PersonAuthority): User {
        val auth =
            SecurityContextHolder.getContext().authentication
                ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED)
        if (!auth.authorities.map { it.authority }.contains(authority.toName())) {
            throw ResponseStatusException(HttpStatus.FORBIDDEN)
        }
        return userService.findByCode(auth.name)
            ?: throw ResponseStatusException(HttpStatus.UNAUTHORIZED)
    }

    private fun User.isAdmin(): Boolean = authorities.contains(PersonAuthority.ADMIN.toName())

    private fun GetPersonAll.Queries.toPageable(): PageRequest {
        val sort = sort?.takeIf { it.isNotBlank() }?.let(::parseSort) ?: Sort.unsorted()
        return PageRequest.of(page ?: 0, size ?: 20, sort)
    }

    private fun parseSort(spec: String): Sort =
        spec
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .let { parts ->
                when {
                    parts.isEmpty() -> Sort.unsorted()
                    parts.size == 1 -> Sort.by(parts[0])
                    parts.last().equals("asc", ignoreCase = true) ->
                        Sort.by(Sort.Direction.ASC, *parts.dropLast(1).toTypedArray())
                    parts.last().equals("desc", ignoreCase = true) ->
                        Sort.by(Sort.Direction.DESC, *parts.dropLast(1).toTypedArray())
                    else -> Sort.by(*parts.toTypedArray())
                }
            }

    private fun Person.externalize(): PersonApi = produce(service.findPhoto(this))

    /** A photo the service rejects is a mistake in the request. */
    private fun <T> checkingPhoto(block: () -> T): T =
        try {
            block()
        } catch (e: PersonPhotoInvalidException) {
            throw badRequest(e.message)
        }

    private fun PeriodicReviewDue.externalize(): PeriodicReviewDueApi =
        PeriodicReviewDueApi(
            personUuid = personUuid.toString(),
            personName = personName,
            lastReview = lastReview?.toString(),
            dueDate = dueDate?.toString(),
        )

    private fun PersonFormApi.internalize(): PersonForm =
        mapper {
            firstname = it.firstname ?: ""
            lastname = it.lastname ?: ""
            email = it.email ?: ""
            position = it.position ?: ""
            birthdate = it.birthdate?.let(LocalDate::parse)
            joinDate = it.joinDate?.let(LocalDate::parse)
            active = it.active ?: true
            reminders = it.reminders ?: false
            receiveEmail = it.receiveEmail ?: true
            address = it.address?.internalize()
            photo = it.photo.toPhotoChange()
        }

    /**
     * The photo belongs to the person: left out it stays as it is, an empty string removes
     * it, else it is base64, optionally a data URL (`data:image/png;base64,...`).
     */
    private fun String?.toPhotoChange(): PhotoChange =
        when {
            this == null -> PhotoChange.Keep
            isBlank() -> PhotoChange.Remove
            else ->
                runCatching { PhotoChange.Replace(decodeImage(this)) }
                    .getOrElse { throw badRequest("photo is not valid base64") }
        }

    /**
     * An address is optional as a whole: all-blank fields mean "no address" (null).
     * Anything else must be a complete, valid Dutch address, otherwise the request
     * is rejected with a 400 so that half-filled addresses never reach the database.
     */
    private fun AddressApi.internalize(): Address? {
        val street = street?.trim().orEmpty()
        val houseNumber = houseNumber?.trim().orEmpty()
        val houseNumberAddition = houseNumberAddition?.trim()?.ifBlank { null }
        val postalCode = postalCode?.trim().orEmpty()
        val city = city?.trim().orEmpty()

        if (listOf(street, houseNumber, houseNumberAddition.orEmpty(), postalCode, city).all { it.isBlank() }) {
            return null
        }

        val missing =
            listOfNotNull(
                "street".takeIf { street.isBlank() },
                "houseNumber".takeIf { houseNumber.isBlank() },
                "postalCode".takeIf { postalCode.isBlank() },
                "city".takeIf { city.isBlank() },
            )
        if (missing.isNotEmpty()) {
            throw badRequest("Address is incomplete, missing: ${missing.joinToString()}")
        }
        if (street.length > MAX_ADDRESS_LINE_LENGTH || city.length > MAX_ADDRESS_LINE_LENGTH) {
            throw badRequest("Street and city may be at most $MAX_ADDRESS_LINE_LENGTH characters")
        }
        if ((houseNumberAddition?.length ?: 0) > MAX_HOUSE_NUMBER_ADDITION_LENGTH) {
            throw badRequest("House number addition may be at most $MAX_HOUSE_NUMBER_ADDITION_LENGTH characters")
        }

        return Address(
            street = street,
            houseNumber =
                Address.normalizeHouseNumber(houseNumber)
                    ?: throw badRequest(
                        "House number must be a number between 1 and 99999; put letters or suffixes in houseNumberAddition",
                    ),
            houseNumberAddition = houseNumberAddition,
            postalCode =
                Address.normalizePostalCode(postalCode)
                    ?: throw badRequest("Postal code must be a Dutch postal code such as 1234 AB"),
            city = city,
        )
    }

    /**
     * Only the personal details of this form, the rest kept as [person] has it: who someone is
     * and works as (number, position, join date, active, login user, Drive folder) is up to an admin.
     */
    private fun PersonForm.personalDetailsOf(person: Person): PersonForm =
        copy(
            number = person.number,
            position = person.position,
            joinDate = person.joinDate,
            active = person.active,
            userCode = person.user?.code,
            googleDriveId = person.googleDriveId,
        )

    private fun badRequest(reason: String) = ResponseStatusException(HttpStatus.BAD_REQUEST, reason)

    companion object {
        private const val MAX_ADDRESS_LINE_LENGTH = 255
        private const val MAX_HOUSE_NUMBER_ADDITION_LENGTH = 20
    }
}
