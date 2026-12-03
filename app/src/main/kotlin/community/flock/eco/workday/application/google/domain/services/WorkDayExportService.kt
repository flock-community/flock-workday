package community.flock.eco.workday.application.google.domain.services

import community.flock.eco.workday.application.google.domain.model.DriveFile
import community.flock.eco.workday.application.google.domain.model.ExportedWorkDay
import community.flock.eco.workday.application.google.domain.model.WorkDaySheetTag
import community.flock.eco.workday.application.google.domain.model.toWorkWeeks
import community.flock.eco.workday.application.google.domain.ports.GoogleDrivePort
import community.flock.eco.workday.application.google.domain.ports.GoogleSheetsPort
import community.flock.eco.workday.application.google.domain.ports.UserPort
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class WorkDayExportService(
    private val drive: GoogleDrivePort,
    private val sheets: GoogleSheetsPort,
    private val userPort: UserPort,
    private val templateId: String,
) {
    /** Exports [workday] to a copy of the sheet template for the user [userCode], and returns the link to it. */
    fun export(
        workday: ExportedWorkDay,
        userCode: String,
    ): String {
        val file = drive.copyFile(templateId, buildFileName(workday))
        shareOrMoveFile(file, userCode)
        replaceSimpleTags(file.id, workday)
        insertTable(file.id, workday)
        return file.link
    }

    // Someone in the domain of the owner of the copy becomes its owner; anyone else may edit it
    private fun shareOrMoveFile(
        file: DriveFile,
        userCode: String,
    ) {
        val email = getUserEmail(userCode)
        val currentEmail = file.ownerEmails.first()
        if (isDomainEqual(email, currentEmail)) drive.transferOwnership(file.id, email) else drive.shareFile(file.id, email)
    }

    private fun isDomainEqual(
        mail1: String,
        mail2: String,
    ) = mail1.substringAfter('@') == mail2.substringAfter('@')

    // Someone without any account got a NoSuchElementException here before, and still does: after
    // the file is copied.
    private fun getUserEmail(userCode: String): String =
        userPort.findEmailOfUserWithAccount(userCode)
            ?: throw NoSuchElementException("Collection is empty.")

    private fun insertTable(
        id: String,
        workday: ExportedWorkDay,
    ) {
        val weekRows =
            workday.toWorkWeeks().flatMap { (weekNumber, workedDays) ->
                listOf(
                    listOf(
                        listOf(""),
                        DayOfWeek.values().map { dayOfWeek ->
                            // "YYYY" is the week-based year, which differs from the year around New Year. Kept as it was.
                            workedDays.firstOrNull { it.date.dayOfWeek.value == dayOfWeek.value }?.date?.format(
                                DateTimeFormatter.ofPattern("YYYY-MM-dd"),
                            ) ?: ""
                        },
                        listOf(""),
                    ).flatten(),
                    listOf(
                        listOf(weekNumber),
                        DayOfWeek.values().map { dayOfWeek ->
                            workedDays.firstOrNull { it.date.dayOfWeek.value == dayOfWeek.value }?.value ?: ""
                        },
                        listOf(workedDays.sumOf { it.value }),
                    ).flatten(),
                )
            }
        sheets.findCellAndInsertRowByTag(id, WorkDaySheetTag.WEEK_TABLE.value, weekRows)
    }

    private fun replaceSimpleTags(
        id: String,
        workday: ExportedWorkDay,
    ) {
        sheets.findAndReplaceCellByTag(
            id,
            WorkDaySheetTag.ASSIGNMENT_DEVELOPER_FULL_NAME.value,
            workday.personFullName,
        )
        sheets.findAndReplaceCellByTag(id, WorkDaySheetTag.FROM_DATE.value, workday.from.format(DateTimeFormatter.ISO_DATE))
        sheets.findAndReplaceCellByTag(id, WorkDaySheetTag.TO_DATE.value, workday.to.format(DateTimeFormatter.ISO_DATE))
        sheets.findAndReplaceCellByTag(id, WorkDaySheetTag.MONTH.value, workday.from.month.name)
        sheets.findAndReplaceCellByTag(id, WorkDaySheetTag.ASSIGNMENT_CLIENT_NAME.value, workday.clientName)
        sheets.findAndReplaceCellByTag(id, WorkDaySheetTag.ASSIGNMENT_CLIENT_CODE.value, workday.clientCode)
        sheets.findAndReplaceCellByTag(id, WorkDaySheetTag.ASSIGNMENT_DEVELOPER_ROLE.value, workday.role ?: "-")
        sheets.findAndReplaceCellByTag(
            id,
            WorkDaySheetTag.ASSIGNMENT_CONTRACT_DATE_FROM.value,
            workday.assignmentFrom.format(DateTimeFormatter.ISO_DATE),
        )
        sheets.findAndReplaceCellByTag(
            id,
            WorkDaySheetTag.ASSIGNMENT_CONTRACT_DATE_TO.value,
            workday.assignmentTo?.format(DateTimeFormatter.ISO_DATE) ?: "-",
        )
        sheets.findAndReplaceCellByTag(
            id,
            WorkDaySheetTag.EXPORT_DATE.value,
            LocalDateTime.now().format(DateTimeFormatter.ISO_DATE) ?: "-",
        )
    }

    private fun buildFileName(workday: ExportedWorkDay): String =
        "${
            LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            )
        } Workday ${workday.personLastname} ${workday.from.month.name}"
}
