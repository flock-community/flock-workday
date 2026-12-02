package community.flock.eco.workday.application.cv.adapters.outbound.database.mappers

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import community.flock.eco.workday.application.cv.domain.model.CvSnapshot

/**
 * A [CvSnapshot] as the JSON the database holds: the content of a revision
 * (`cv_revision.content`) and what a copy agreed with its base (`cv.base_snapshot`).
 * The JSON has the property names of [CvSnapshot] and its months as `yyyy-MM` strings.
 * It is written and read with a mapper of its own, not the one of the application, so
 * the format does not move with the settings of the API. Rows from before item ids have
 * no `id` on their assignments and skills, and still load.
 */
object CvSnapshotJson {
    private val mapper = jacksonObjectMapper()

    fun write(snapshot: CvSnapshot): String = mapper.writeValueAsString(snapshot)

    fun read(json: String): CvSnapshot = mapper.readValue(json, CvSnapshot::class.java)
}
