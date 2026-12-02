package community.flock.eco.workday.application.google.domain.services

import community.flock.eco.workday.application.assignment.adapters.outbound.database.mappers.toDomain
import community.flock.eco.workday.application.assignment.adapters.outbound.database.model.anAssignment
import community.flock.eco.workday.application.common.domain.model.ApprovalStatus
import community.flock.eco.workday.application.google.domain.model.DriveFile
import community.flock.eco.workday.application.google.domain.ports.GoogleDrivePort
import community.flock.eco.workday.application.google.domain.ports.GoogleSheetsPort
import community.flock.eco.workday.application.user.domain.model.User
import community.flock.eco.workday.application.user.domain.model.UserAccount
import community.flock.eco.workday.application.user.domain.ports.UserPersistencePort
import community.flock.eco.workday.application.workday.domain.model.WorkDay
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WorkDayExportServiceTest {
    private val calls = mutableListOf<String>()
    private val replaced = mutableMapOf<String, String>()
    private val tables = mutableMapOf<String, List<List<Any?>>>()

    private val drive =
        object : GoogleDrivePort {
            override fun copyFile(
                fileId: String,
                title: String,
            ): DriveFile {
                calls.add("copy $fileId")
                assertTrue(title.endsWith(" Workday ${workDay.assignment.person.lastname} MARCH"), title)
                return DriveFile(id = "copy", link = "https://drive/copy", ownerEmails = listOf("service@flock.community"))
            }

            override fun transferOwnership(
                fileId: String,
                email: String,
            ) {
                calls.add("owner $fileId $email")
            }

            override fun shareFile(
                fileId: String,
                email: String,
            ) {
                calls.add("share $fileId $email")
            }
        }
    private val sheets =
        object : GoogleSheetsPort {
            override fun findAndReplaceCellByTag(
                sheetId: String,
                tag: String,
                newValue: String,
            ) {
                assertEquals("copy", sheetId)
                replaced[tag] = newValue
            }

            override fun findCellAndInsertRowByTag(
                id: String,
                tag: String,
                values: List<List<Any?>>,
            ) {
                assertEquals("copy", id)
                tables[tag] = values
            }
        }
    private val userRepository: UserPersistencePort = mockk()

    private val service = WorkDayExportService(drive, sheets, userRepository, "template")

    // Wednesday 1 March 2023 up to and including Sunday 5 March
    private val workDay =
        WorkDay(
            internalId = 1,
            code = "work-day",
            from = LocalDate.of(2023, 3, 1),
            to = LocalDate.of(2023, 3, 5),
            hours = 24.0,
            days = listOf(8.0, 8.0, 8.0, 0.0, 0.0),
            assignment = anAssignment().toDomain(),
            status = ApprovalStatus.REQUESTED,
            sheets = listOf(),
        )

    private fun user(
        email: String,
        accounts: Set<UserAccount> = setOf(mockk()),
    ) = User(
        internalId = 1,
        code = "user-code",
        name = "User",
        email = email,
        enabled = true,
        authorities = setOf(),
        accounts = accounts,
        created = null,
    ).also { every { userRepository.findByCode("user-code") } returns it }

    @Test
    fun `fills a copy of the template and makes someone of the same domain its owner`() {
        user("henk@flock.community")

        val link = service.export(workDay, "user-code")

        assertEquals("https://drive/copy", link)
        assertEquals(listOf("copy template", "owner copy henk@flock.community"), calls)
        val assignment = workDay.assignment
        assertEquals(assignment.person.getFullName(), replaced["#{personFullName}"])
        assertEquals("2023-03-01", replaced["#{fromDate}"])
        assertEquals("2023-03-05", replaced["#{toDate}"])
        assertEquals("MARCH", replaced["#{month}"])
        assertEquals(assignment.client.name, replaced["#{assignmentClientName}"])
        assertEquals(assignment.client.code, replaced["#{assignmentClientId}"])
        assertEquals(assignment.role ?: "-", replaced["#{assignmentDeveloperRole}"])
        assertEquals(assignment.from.toString(), replaced["#{assignmentDateFrom}"])
        assertEquals(assignment.to?.toString() ?: "-", replaced["#{assignmentDateTo}"])
        assertEquals(LocalDate.now().toString(), replaced["#{exportDate}"])
        val expectedTable: Map<String, List<List<Any?>>> =
            mapOf(
                "#{weekTable}" to
                    listOf(
                        listOf("", "", "", "2023-03-01", "2023-03-02", "2023-03-03", "2023-03-04", "2023-03-05", ""),
                        listOf(9, "", "", 8.0, 8.0, 8.0, 0.0, 0.0, 24.0),
                    ),
            )
        assertEquals(expectedTable, tables)
    }

    @Test
    fun `shares the copy with someone of another domain`() {
        user("henk@example.com")

        service.export(workDay, "user-code")

        assertEquals(listOf("copy template", "share copy henk@example.com"), calls)
    }

    @Test
    fun `someone without an account gets an error after the file is copied`() {
        user("henk@flock.community", accounts = setOf())

        assertThrows<NoSuchElementException> { service.export(workDay, "user-code") }

        assertEquals(listOf("copy template"), calls)
        assertTrue(replaced.isEmpty())
    }
}
