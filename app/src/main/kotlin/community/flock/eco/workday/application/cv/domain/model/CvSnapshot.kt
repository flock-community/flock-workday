package community.flock.eco.workday.application.cv.domain.model

/**
 * The content of a CV as a revision stores it, and as a copy keeps what it agreed with
 * its base; months are `yyyy-MM`. The [Experience.id] and [Skill.id] are the item ids;
 * revisions from before item ids have none.
 *
 * The database holds it as JSON with exactly these property names (see CvSnapshotJson in
 * the database adapter): renaming or removing a property here breaks reading the rows
 * that are stored already.
 */
data class CvSnapshot(
    val name: String,
    val language: CvLanguage,
    val place: String? = null,
    val phone: String? = null,
    val summary: String? = null,
    val experiences: List<Experience> = emptyList(),
    val skills: List<Skill> = emptyList(),
    val education: String? = null,
    val subjects: String? = null,
    val languages: String? = null,
) {
    data class Experience(
        val id: String? = null,
        val from: String,
        val to: String? = null,
        val role: String,
        val client: String,
        val employer: String? = null,
        val technologies: List<String> = emptyList(),
        val description: String? = null,
        val logoId: String? = null,
    )

    data class Skill(
        val id: String? = null,
        val category: String? = null,
        val name: String,
        val level: Int? = null,
    )
}
