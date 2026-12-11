package community.flock.eco.workday.application.mocks

import community.flock.eco.workday.application.person.adapters.outbound.database.PersonRepository
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Address
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person
import community.flock.eco.workday.application.user.adapters.outbound.database.model.User
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Component
import java.time.Instant
import java.time.LocalDate
import java.time.Period

@Component
@ConditionalOnProperty(prefix = "flock.eco.workday", name = ["develop"])
class LoadPersonData(
    private val repository: PersonRepository,
    loadData: LoadData,
    userData: LoadUserData,
) {
    val data: MutableSet<Person> = mutableSetOf()

    // The code of the user of each person, by user id: a person holds the id of its user only
    private val userCodes: MutableMap<Long, String> = mutableMapOf()

    /**
     * add save() func to model Person
     * call the PersonRepository´s save function passing the Person
     */
    fun Person.save(): Person =
        repository
            .save(this)
            .also {
                data.add(it)
            }

    fun findPersonByUserEmail(email: String): Person =
        data
            .find { it.email == email }
            ?: error("Cannot find Client")

    fun findUserCodeByEmail(email: String): String =
        findPersonByUserEmail(email).userId?.let(userCodes::get)
            ?: error("Cannot find User")

    fun findPersonByUserCode(code: String): Person =
        data
            .find { person -> person.userId?.let(userCodes::get) == code }
            ?: error("Cannot find Person")

    /**
     * createPerson() func
     * generate a Person model from given input values
     *
     * @param firstname firstname of the person
     * @param lastname lastname of the person
     * @param position (optional) job description or position of the user
     * @param user (optional) User model the person is attached to
     */
    private fun createPerson(
        firstname: String,
        lastname: String,
        position: String = "",
        birthdate: LocalDate? = null,
        joinDate: LocalDate? = null,
        user: User,
        active: Boolean = true,
        shoeSize: String? = null,
        shirtSize: String? = null,
        address: Address? = null,
    ) = Person(
        firstname = firstname,
        lastname = lastname,
        email = user.email,
        position = position,
        number = null,
        birthdate = birthdate,
        joinDate = joinDate,
        userId = user.id.also { userCodes[it] = user.code },
        active = active,
        lastActiveAt = if (!active) Instant.now().minus(Period.ofDays(180)) else null,
        shoeSize = shoeSize,
        shirtSize = shirtSize,
        address = address,
    ).save()

    /**
     * Initialize the users by calling the createPerson() func
     * iterate over userData and create a person for every user in userData
     */
    init {
        loadData.load {
            val userMap = userData.data.associateBy { it.name }

            users.forEach {
                createPerson(
                    firstname = it.firstName,
                    lastname = it.lastName,
                    birthdate = it.birthdate,
                    joinDate = it.joinDate,
                    user =
                        userMap[it.firstName]
                            ?: throw IllegalStateException("User not found with name ${it.firstName}"),
                    active = it.active,
                    shoeSize = it.shoeSize,
                    shirtSize = it.shirtSize,
                    address = it.address,
                )
            }
        }
    }
}
