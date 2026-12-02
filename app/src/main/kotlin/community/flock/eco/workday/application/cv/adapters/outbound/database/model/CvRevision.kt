package community.flock.eco.workday.application.cv.adapters.outbound.database.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.ManyToOne
import org.hibernate.annotations.OnDelete
import org.hibernate.annotations.OnDeleteAction
import java.time.Instant
import java.util.UUID

/**
 * An earlier version of a [Cv]: what it held until it was saved at [savedAt]. The
 * content is the JSON of a snapshot (see CvSnapshotJson), so a revision keeps its shape even when
 * the CV it belongs to changes.
 */
@Entity
class CvRevision(
    @Id
    val id: UUID = UUID.randomUUID(),
    @ManyToOne(optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    val cv: Cv,
    val savedAt: Instant,
    // TEXT in the database (changelog 039); the length is for schemas Hibernate generates
    @Column(nullable = false, length = 1_000_000)
    val content: String,
)
