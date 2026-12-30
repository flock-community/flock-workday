package community.flock.eco.workday.helpers

import community.flock.eco.workday.application.assignment.adapters.outbound.database.AssignmentRepository
import community.flock.eco.workday.application.assignment.adapters.outbound.database.model.Assignment
import community.flock.eco.workday.application.assignment.domain.model.AssignmentForm
import community.flock.eco.workday.application.assignment.domain.services.AssignmentService
import community.flock.eco.workday.application.client.domain.model.Client
import community.flock.eco.workday.application.client.domain.model.ClientForm
import community.flock.eco.workday.application.client.domain.services.ClientService
import community.flock.eco.workday.application.common.authority.Authority
import community.flock.eco.workday.application.contract.adapters.outbound.database.ContractRepository
import community.flock.eco.workday.application.contract.adapters.outbound.database.model.ContractExternal
import community.flock.eco.workday.application.contract.adapters.outbound.database.model.ContractInternal
import community.flock.eco.workday.application.contract.domain.model.ExternalContractForm
import community.flock.eco.workday.application.contract.domain.model.InternalContractForm
import community.flock.eco.workday.application.contract.domain.services.ContractService
import community.flock.eco.workday.application.cv.domain.model.Cv
import community.flock.eco.workday.application.cv.domain.model.CvExperienceForm
import community.flock.eco.workday.application.cv.domain.model.CvForm
import community.flock.eco.workday.application.cv.domain.model.CvLanguage
import community.flock.eco.workday.application.cv.domain.services.CvService
import community.flock.eco.workday.application.event.domain.model.EventForm
import community.flock.eco.workday.application.event.domain.model.EventType
import community.flock.eco.workday.application.event.domain.services.EventService
import community.flock.eco.workday.application.job.domain.model.Job
import community.flock.eco.workday.application.job.domain.model.JobForm
import community.flock.eco.workday.application.job.domain.services.JobService
import community.flock.eco.workday.application.laptop.domain.model.Laptop
import community.flock.eco.workday.application.laptop.domain.model.LaptopForm
import community.flock.eco.workday.application.laptop.domain.services.LaptopService
import community.flock.eco.workday.application.leaveday.adapters.outbound.database.LeaveDayRepository
import community.flock.eco.workday.application.leaveday.domain.model.LeaveDayForm
import community.flock.eco.workday.application.leaveday.domain.services.LeaveDayService
import community.flock.eco.workday.application.person.adapters.outbound.database.PersonRepository
import community.flock.eco.workday.application.person.adapters.outbound.database.model.Person
import community.flock.eco.workday.application.person.domain.model.PersonForm
import community.flock.eco.workday.application.person.domain.services.PersonService
import community.flock.eco.workday.application.sickday.adapters.outbound.database.SickdayRepository
import community.flock.eco.workday.application.sickday.domain.model.SickDayForm
import community.flock.eco.workday.application.sickday.domain.services.SickDayService
import community.flock.eco.workday.application.unassignedday.domain.model.UnassignedDayForm
import community.flock.eco.workday.application.unassignedday.domain.services.UnassignedDayService
import community.flock.eco.workday.application.user.adapters.outbound.database.UserRepository
import community.flock.eco.workday.application.user.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.user.adapters.outbound.database.model.User
import community.flock.eco.workday.application.user.domain.model.UserForm
import community.flock.eco.workday.application.user.domain.services.UserService
import community.flock.eco.workday.application.workday.adapters.outbound.database.WorkDayRepository
import community.flock.eco.workday.application.workday.domain.model.WorkDayForm
import community.flock.eco.workday.application.workday.domain.services.WorkDayService
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Component
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit
import java.util.UUID

@Component
class CreateHelper(
    private val assignmentService: AssignmentService,
    private val assignmentRepository: AssignmentRepository,
    private val contractService: ContractService,
    private val contractRepository: ContractRepository,
    private val clientService: ClientService,
    private val personService: PersonService,
    private val personRepository: PersonRepository,
    private val userService: UserService,
    private val userRepository: UserRepository,
    private val sickDayService: SickDayService,
    private val sickdayRepository: SickdayRepository,
    private val unassignedDayService: UnassignedDayService,
    private val leaveDayService: LeaveDayService,
    private val leaveDayRepository: LeaveDayRepository,
    private val workDayService: WorkDayService,
    private val workDayRepository: WorkDayRepository,
    private val eventService: EventService,
    private val laptopService: LaptopService,
    private val jobService: JobService,
    private val cvService: CvService,
) {
    fun createUser(authorities: Set<Authority>) = createUserEntity(authorities).toDomain()

    fun createUserEntity(authorities: Set<Authority>) = createUserEntity(UUID.randomUUID().toString(), authorities)

    fun createUser(
        name: String,
        authorities: Set<Authority>,
    ) = createUserEntity(name, authorities).toDomain()

    fun createUserEntity(
        name: String,
        authorities: Set<Authority>,
    ) = UserForm(
        name = name,
        email = "$name@workday.io",
        authorities = authorities.map { it.toName() }.toSet(),
    ).run {
        userService.create(this)
    }.let { userRepository.findByCode(it.code).orElseThrow() }

    fun createClient() = createClient(UUID.randomUUID().toString())

    fun createClient(name: String) =
        ClientForm(
            name = name,
        ).run {
            clientService.create(this)
        }

    fun createPerson() = createPerson(UUID.randomUUID().toString(), UUID.randomUUID().toString())

    fun createLaptop(
        name: String = "MacBook Pro ${UUID.randomUUID()}",
        serialNumber: String = UUID.randomUUID().toString(),
        contractSigned: Boolean = false,
        purchaseDate: LocalDate? = null,
        person: Person? = null,
    ): Laptop =
        LaptopForm(
            name = name,
            serialNumber = serialNumber,
            contractSigned = contractSigned,
            purchaseDate = purchaseDate,
            personId = person?.uuid,
        ).run {
            laptopService.create(this)
        }

    fun createJob(
        title: String = "Kotlin developer ${UUID.randomUUID()}",
        description: String = "Build a backend in Kotlin",
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        rate: Double? = null,
        clientCode: String? = null,
        assignmentCode: String? = null,
        cvCode: String? = null,
    ): Job =
        jobService.create(
            JobForm(title, description, startDate, endDate, rate, clientCode, assignmentCode = assignmentCode, cvCode = cvCode),
        )

    fun createCv(
        person: Person,
        language: CvLanguage = CvLanguage.NL,
        name: String = "CV $language",
        summary: String? = "Engineer at heart.",
        experiences: List<CvExperienceForm> =
            listOf(
                CvExperienceForm(
                    from = YearMonth.of(2024, 8),
                    role = "Software Engineer",
                    client = "ING",
                    employer = "Flock",
                    technologies = listOf("Kotlin", "React"),
                ),
            ),
    ): Cv =
        CvForm(
            personId = person.uuid,
            name = name,
            language = language,
            summary = summary,
            experiences = experiences,
        ).run {
            cvService.create(this)
        }

    fun createPersonEntity() = createPersonEntity(UUID.randomUUID().toString(), UUID.randomUUID().toString())

    /** The uuid of the person with internal id [personId], for rows that keep the internal id only. */
    fun personUuid(personId: Long?): UUID = personRepository.findById(personId!!).orElseThrow().uuid

    fun createPerson(
        firstname: String,
        lastname: String,
        userCode: String = "",
    ) = PersonForm(
        email = "$firstname@$lastname",
        firstname = firstname,
        lastname = lastname,
        position = "Software engineer",
        userCode = userCode,
        number = null,
        active = true,
    ).run {
        personService.create(this)
    }

    fun createPersonEntity(
        firstname: String,
        lastname: String,
        userCode: String = "",
    ) = // Tests build their data on the person's JPA entity.
        personRepository.findByUuid(createPerson(firstname, lastname, userCode).uuid).orElseThrow()

    fun createAssignment(
        client: Client,
        person: Person,
        from: LocalDate,
        to: LocalDate?,
        hoursPerWeek: Int? = null,
    ) = AssignmentForm(
        clientCode = client.code,
        personId = person.uuid,
        hourlyRate = 80.0,
        hoursPerWeek = hoursPerWeek ?: 36,
        role = "Senior software engineer",
        from = from,
        to = to,
    ).run {
        // Tests build their data on the assignment's JPA entity.
        assignmentRepository.findByCode(assignmentService.create(this).code).orElseThrow()
    }

    fun createContractInternal(
        person: Person,
        from: LocalDate,
        to: LocalDate?,
        monthlySalary: Double = 4000.0,
        hoursPerWeek: Int = 40,
        billable: Boolean = true,
        holidayHours: Int = 192,
        hackTimeBudget: Int = 160,
        trainingTimeBudget: Int = 0,
        trainingMoneyBudget: BigDecimal = BigDecimal.ZERO,
    ) = InternalContractForm(
        personId = person.uuid,
        monthlySalary = monthlySalary,
        hoursPerWeek = hoursPerWeek,
        from = from,
        to = to,
        billable = billable,
        holidayHours = holidayHours,
        hackTimeBudget = hackTimeBudget,
        trainingTimeBudget = trainingTimeBudget,
        trainingMoneyBudget = trainingMoneyBudget,
    ).run {
        // Tests build their data on the contract's JPA entity.
        contractRepository.findByCode(contractService.create(this).code).orElseThrow() as ContractInternal
    }

    fun createContractExternal(
        person: Person,
        from: LocalDate,
        to: LocalDate?,
    ) = ExternalContractForm(
        personId = person.uuid,
        hourlyRate = 75.0,
        hoursPerWeek = 40,
        from = from,
        to = to,
        billable = true,
    ).run {
        contractRepository.findByCode(contractService.create(this).code).orElseThrow() as ContractExternal
    }

    fun createSickDay(
        person: Person,
        from: LocalDate,
        to: LocalDate,
    ) = SickDayForm(
        from = from,
        to = to,
        personId = person.uuid,
        hours = 40.0,
        days = mutableListOf(8.0, 8.0, 8.0, 8.0, 8.0),
    ).run {
        // Tests build their data on the sick day's JPA entity.
        sickdayRepository.findByCode(sickDayService.create(this).code).orElseThrow()
    }

    fun createUnassignedDay(
        person: Person,
        from: LocalDate,
        to: LocalDate,
    ) = (0L..ChronoUnit.DAYS.between(from, to)).map { 8.0 }.let { days ->
        unassignedDayService.create(
            UnassignedDayForm(from = from, to = to, hours = days.sum(), days = days, personId = person.uuid),
        )
    }

    fun createWorkDay(
        assignment: Assignment,
        from: LocalDate,
        to: LocalDate,
        hours: Double? = 40.0,
        days: List<Double>? = null,
    ) = WorkDayForm(
        from = from,
        to = to,
        assignmentCode = assignment.code,
        hours = hours ?: ((ChronoUnit.DAYS.between(from, to) + 1) * 8.0),
        days = days?.toMutableList() ?: (0L..ChronoUnit.DAYS.between(from, to)).map { 8.0 }.toMutableList(),
        sheets = listOf(),
    ).run {
        // Tests build their data on the work day's JPA entity.
        workDayRepository.findByCode(workDayService.create(this).code).orElseThrow()
    }

    fun createWorkDayWithoutDays(
        assignment: Assignment,
        from: LocalDate,
        to: LocalDate,
        hours: Double? = 40.0,
        days: List<Double>? = null,
    ) = WorkDayForm(
        from = from,
        to = to,
        assignmentCode = assignment.code,
        hours = hours ?: ((ChronoUnit.DAYS.between(from, to) + 1) * 8.0),
        days = days?.toMutableList(),
        sheets = listOf(),
    ).run {
        // Tests build their data on the work day's JPA entity.
        workDayRepository.findByCode(workDayService.create(this).code).orElseThrow()
    }

    fun createHoliDay(
        person: Person,
        from: LocalDate,
        to: LocalDate,
    ) = LeaveDayForm(
        description = "description",
        from = from,
        to = to,
        personId = person.uuid,
        hours = 40.0,
        days = mutableListOf(8.0, 8.0, 8.0, 8.0, 8.0),
    ).run {
        // Tests build their data on the leave day's JPA entity.
        leaveDayRepository.findByCode(leaveDayService.create(this).code).orElseThrow()
    }

    fun createEvent(
        from: LocalDate,
        to: LocalDate,
        hours: Double? = null,
        days: List<Double>? = null,
        persons: List<UUID>,
        costs: Double = 538.38,
        type: EventType = EventType.GENERAL_EVENT,
    ) = EventForm(
        description = "Very description",
        from = from,
        to = to,
        hours = hours ?: ((ChronoUnit.DAYS.between(from, to) + 1) * 8.0),
        days = days?.toMutableList() ?: (0L..ChronoUnit.DAYS.between(from, to)).map { 8.0 }.toMutableList(),
        personIds = persons,
        costs = costs,
        type = type,
    ).run {
        eventService.create(this)
    }

    class UserSecurity(
        val user: community.flock.eco.workday.application.user.domain.model.User,
    ) : UserDetails {
        override fun getAuthorities() = user.authorities.map { SimpleGrantedAuthority(it) }

        override fun isEnabled() = user.enabled

        override fun getUsername() = user.code

        override fun getPassword() = null

        override fun isCredentialsNonExpired() = true

        override fun isAccountNonExpired() = true

        override fun isAccountNonLocked() = true
    }
}
