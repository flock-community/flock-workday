package community.flock.eco.workday.application.common.adapters.outbound.mail

import java.time.LocalDate
import java.time.format.DateTimeFormatter

val humanReadableDateFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy")

fun LocalDate.toHumanReadable(): String = format(humanReadableDateFormat)
