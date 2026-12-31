package community.flock.eco.workday.application.mocks

import community.flock.eco.workday.application.job.adapters.outbound.database.JobRepository
import community.flock.eco.workday.application.job.adapters.outbound.database.model.Job
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Component
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Component
@ConditionalOnProperty(prefix = "flock.eco.workday", name = ["develop"])
class LoadJobData(
    private val jobRepository: JobRepository,
    private val loadClientData: LoadClientData,
    loadData: LoadData,
) {
    val data: MutableSet<Job> = mutableSetOf()

    init {
        loadData.load {
            create(
                title = "Senior Kotlin developer",
                description = "Build and maintain the payment platform of a large retailer, in a team of six.",
                startDate = LocalDate.now().plusMonths(1).withDayOfMonth(1),
                endDate =
                    LocalDate
                        .now()
                        .plusMonths(13)
                        .withDayOfMonth(1)
                        .minusDays(1),
                rateMin = 95.0,
                rateMax = 105.0,
                client = "client_a",
                reference = "REQ-2027-001",
                deadline =
                    LocalDate
                        .now()
                        .plusWeeks(1)
                        .atTime(12, 0)
                        .atZone(ZoneId.of("Europe/Amsterdam"))
                        .toInstant(),
            )
            create(
                title = "React frontend engineer",
                description = "Rebuild the customer portal of an insurer in React and TypeScript.",
                startDate = LocalDate.now().plusWeeks(2),
                rateMin = 95.0,
                rateMax = 95.0,
                client = "client_b",
            )
            create(
                title = "Cloud architect",
                description = "Help a public organisation move its applications to the cloud. Start and rate to be agreed.",
            )
        }
    }

    private fun create(
        title: String,
        description: String,
        startDate: LocalDate? = null,
        endDate: LocalDate? = null,
        rateMin: Double? = null,
        rateMax: Double? = null,
        client: String? = null,
        reference: String? = null,
        deadline: Instant? = null,
    ) = jobRepository
        .save(
            Job(
                title = title,
                description = description,
                startDate = startDate,
                endDate = endDate,
                rateMin = rateMin,
                rateMax = rateMax,
                reference = reference,
                deadline = deadline,
                createdAt = Instant.now(),
                clientId =
                    client?.let {
                        loadClientData.findClientByCode(it).id
                    },
            ),
        ).also { data.add(it) }
}
