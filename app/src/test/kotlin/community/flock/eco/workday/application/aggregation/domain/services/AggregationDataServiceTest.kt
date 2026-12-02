package community.flock.eco.workday.application.aggregation.domain.services

import community.flock.eco.workday.WorkdayIntegrationTest
import community.flock.eco.workday.application.assignment.adapters.outbound.database.AssignmentRepository
import community.flock.eco.workday.application.contract.adapters.outbound.database.ContractRepository
import community.flock.eco.workday.application.event.adapters.outbound.database.EventDayRepository
import community.flock.eco.workday.application.event.domain.model.EventType
import community.flock.eco.workday.application.leaveday.adapters.outbound.database.LeaveDayRepository
import community.flock.eco.workday.application.sickday.adapters.outbound.database.SickdayRepository
import community.flock.eco.workday.application.workday.adapters.outbound.database.WorkDayRepository
import community.flock.eco.workday.helpers.CreateHelper
import jakarta.persistence.EntityManagerFactory
import org.hibernate.SessionFactory
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// Not in a transaction: every query of the service gets a session of its own, as in a request
class AggregationDataServiceTest(
    @Autowired val dataService: AggregationDataService,
    @Autowired val createHelper: CreateHelper,
    @Autowired val entityManagerFactory: EntityManagerFactory,
    @Autowired val sickdayRepository: SickdayRepository,
    @Autowired val leaveDayRepository: LeaveDayRepository,
    @Autowired val workDayRepository: WorkDayRepository,
    @Autowired val eventDayRepository: EventDayRepository,
    @Autowired val assignmentRepository: AssignmentRepository,
    @Autowired val contractRepository: ContractRepository,
) : WorkdayIntegrationTest() {
    private val from = LocalDate.of(2021, 1, 1)
    private val to = LocalDate.of(2021, 12, 31)
    private val monday = LocalDate.of(2021, 3, 1)

    private fun createPeople(count: Int) {
        val client = createHelper.createClient()
        val people =
            (1..count).map {
                createHelper.createPersonEntity().also { person ->
                    createHelper.createContractInternal(person, from, null)
                    createHelper.createContractExternal(person, from, to)
                    val assignment = createHelper.createAssignment(client, person, from, to)
                    createHelper.createWorkDay(assignment, monday, monday.plusDays(4))
                    createHelper.createWorkDay(assignment, monday.plusDays(7), monday.plusDays(11))
                    createHelper.createHoliDay(person, monday.plusDays(14), monday.plusDays(18))
                    createHelper.createSickDay(person, monday.plusDays(21), monday.plusDays(25))
                }
            }
        createHelper.createEvent(
            monday.plusDays(28),
            monday.plusDays(28),
            persons = people.map { it.uuid },
            type = EventType.FLOCK_HACK_DAY,
        )
        createHelper.createEvent(monday.plusDays(29), monday.plusDays(29), persons = people.map { it.uuid })
    }

    private fun countStatements(block: () -> Unit): Long {
        val statistics = entityManagerFactory.unwrap(SessionFactory::class.java).statistics
        statistics.isStatisticsEnabled = true
        statistics.clear()
        block()
        return statistics.prepareStatementCount.also { statistics.isStatisticsEnabled = false }
    }

    @Test
    fun `loading the data of a period takes no query per row`() {
        createPeople(2)
        val forTwo = countStatements { dataService.findAllData(from, to) }
        createPeople(5)
        val forSeven = countStatements { dataService.findAllData(from, to) }

        assertEquals(forTwo, forSeven)
    }

    @Test
    fun `loading the data takes the queries of reading the rows and none for the mapping`() {
        createPeople(3)

        val asEntities =
            countStatements {
                sickdayRepository.findAllActive(from, to)
                leaveDayRepository.findAllActive(from, to)
                workDayRepository.findAllActive(from, to)
                eventDayRepository.findAllActive(from, to)
                assignmentRepository.findAllActive(from, to)
                contractRepository.findAllActive(from, to)
            }
        val data = dataService.findAllData(from, to)
        val asDomain = countStatements { dataService.findAllData(from, to) }

        assertTrue(asEntities >= 6)
        assertEquals(asEntities, asDomain)
        assertEquals(
            listOf(
                3,
                3,
                6,
                6,
                3,
                6,
            ),
            listOf(data.sickDay, data.leaveDay, data.workDay, data.eventDay, data.assignment, data.contract).map {
                it.size
            },
        )
    }

    @Test
    fun `an attendance comes with its event and an event is the same for all its attendances`() {
        createPeople(2)

        val attendances = dataService.findAllData(from, to).eventDay

        assertEquals(2, attendances.map { it.event.code }.distinct().size)
        attendances.groupBy { it.event.code }.values.forEach { ofEvent ->
            assertEquals(2, ofEvent.size)
            assertTrue(ofEvent.all { it.event === ofEvent.first().event })
            assertTrue(ofEvent.all { attendance -> attendance.event.eventDays.any { it.code == attendance.eventDay.code } })
        }
    }
}
