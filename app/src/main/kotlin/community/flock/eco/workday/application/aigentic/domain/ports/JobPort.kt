package community.flock.eco.workday.application.aigentic.domain.ports

import community.flock.eco.workday.application.aigentic.domain.model.EmailJob

/** The jobs of the job slice, as the aigentic slice uses them. */
fun interface JobPort {
    /** Creates [job] and gives its code. */
    fun create(job: EmailJob): String
}
