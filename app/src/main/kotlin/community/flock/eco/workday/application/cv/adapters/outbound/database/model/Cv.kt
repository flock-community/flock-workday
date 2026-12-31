package community.flock.eco.workday.application.cv.adapters.outbound.database.model

import community.flock.eco.workday.application.common.adapters.outbound.database.EventEntityListeners
import community.flock.eco.workday.application.common.adapters.outbound.database.model.AbstractCodeEntity
import community.flock.eco.workday.application.cv.domain.model.CvLanguage
import jakarta.persistence.AttributeConverter
import jakarta.persistence.CollectionTable
import jakarta.persistence.Column
import jakarta.persistence.Convert
import jakarta.persistence.Converter
import jakarta.persistence.ElementCollection
import jakarta.persistence.Embeddable
import jakarta.persistence.Entity
import jakarta.persistence.EntityListeners
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.OrderColumn
import jakarta.persistence.Table
import jakarta.persistence.UniqueConstraint
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.annotations.OnDelete
import org.hibernate.annotations.OnDeleteAction
import org.hibernate.type.SqlTypes
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID
import community.flock.eco.workday.application.cv.domain.model.Cv as CvDomain

/**
 * A CV as the database holds it; see the domain model for what it means. The assignments
 * and skills are rows of their own (`cv_experience`, `cv_skill`), and [baseSnapshot] is
 * a JSON column.
 */
@Entity
@EntityListeners(EventEntityListeners::class)
@Table(
    uniqueConstraints = [
        UniqueConstraint(name = "cv_person_name_unique", columnNames = ["person_id", "name"]),
        UniqueConstraint(name = "cv_person_language_base_unique", columnNames = ["person_id", "language", "base"]),
    ],
)
class Cv(
    id: Long = 0,
    code: String = UUID.randomUUID().toString(),
    // The person lives in the person slice: the CV holds its internal id only. A CV is personal
    // data: it goes when its person goes, which the foreign key in the database takes care of.
    @Column(name = "person_id", nullable = false)
    val personId: Long,
    @Column(length = CvDomain.CV_NAME_LENGTH)
    val name: String,
    @Enumerated(EnumType.STRING)
    @Column(length = 2)
    val language: CvLanguage,
    val place: String? = null,
    val phone: String? = null,
    @Column(length = CvDomain.CV_TEXT_LENGTH)
    val summary: String? = null,
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "cv_experience", joinColumns = [JoinColumn(name = "cv_id")])
    @OrderColumn(name = "experience_order")
    @OnDelete(action = OnDeleteAction.CASCADE)
    val experiences: List<CvExperience> = emptyList(),
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "cv_skill", joinColumns = [JoinColumn(name = "cv_id")])
    @OrderColumn(name = "skill_order")
    @OnDelete(action = OnDeleteAction.CASCADE)
    val skills: List<CvSkill> = emptyList(),
    @Column(length = CvDomain.CV_SECTION_LENGTH)
    val education: String? = null,
    @Column(length = CvDomain.CV_SECTION_LENGTH)
    val subjects: String? = null,
    @Column(length = CvDomain.CV_SECTION_LENGTH)
    val languages: String? = null,
    val updatedAt: Instant = Instant.now(),
    @Convert(converter = BaseFlagConverter::class)
    @Column(nullable = true)
    val base: Boolean = false,
    // A copy loses its base only when the base is deleted, which is refused while it has copies
    @ManyToOne
    @JoinColumn(name = "based_on_id")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    val basedOn: Cv? = null,
    val basedOnUpdatedAt: Instant? = null,
    /**
     * For a copy: the base as this copy last agreed with it, as the JSON of a snapshot
     * (see CvSnapshotJson). TEXT in the database (changelog 042).
     */
    @Column(length = 1_000_000)
    val baseSnapshot: String? = null,
    // The job lives in the job slice; deleting it sets this to null (the foreign key of db.changelog-058)
    @Column(name = "job_id")
    val jobId: Long? = null,
) : AbstractCodeEntity(id, code) {
    override fun toString(): String = "Cv(id=$id, code=$code, personId=$personId, name='$name', language=$language)"
}

/**
 * One assignment or job on a CV, a row of `cv_experience`.
 */
@Embeddable
class CvExperience(
    @Column(name = "from_month")
    @Convert(converter = YearMonthConverter::class)
    val from: YearMonth,
    @Column(name = "to_month")
    @Convert(converter = YearMonthConverter::class)
    val to: YearMonth? = null,
    val role: String,
    val client: String,
    val employer: String? = null,
    /** An array column (TEXT[]), so a technology can hold any character, commas too. */
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(nullable = false)
    val technologies: List<String> = emptyList(),
    @Column(length = CvDomain.CV_TEXT_LENGTH)
    val description: String? = null,
    /** The id of the logo (of the logo slice) to show with the assignment; a deleted logo leaves none. */
    val logoId: UUID? = null,
    @Column(nullable = false)
    val itemId: UUID = UUID.randomUUID(),
)

/**
 * A skill in the skills matrix of a CV, a row of `cv_skill`.
 */
@Embeddable
class CvSkill(
    val category: String? = null,
    val name: String,
    @Column(name = "skill_level")
    val level: Int? = null,
    @Column(nullable = false)
    val itemId: UUID = UUID.randomUUID(),
)

/**
 * [Cv.base] is stored as TRUE or NULL, never FALSE: the unique constraint on person,
 * language and base then allows a single base next to any number of copies.
 */
@Converter
class BaseFlagConverter : AttributeConverter<Boolean, Boolean?> {
    override fun convertToDatabaseColumn(attribute: Boolean?): Boolean? = if (attribute == true) true else null

    override fun convertToEntityAttribute(dbData: Boolean?): Boolean = dbData == true
}

/** A month is stored as the first day of that month. */
@Converter
class YearMonthConverter : AttributeConverter<YearMonth?, LocalDate?> {
    override fun convertToDatabaseColumn(attribute: YearMonth?): LocalDate? = attribute?.atDay(1)

    override fun convertToEntityAttribute(dbData: LocalDate?): YearMonth? = dbData?.let(YearMonth::from)
}
