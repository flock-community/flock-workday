package community.flock.eco.workday.application.assignment.domain.model

import community.flock.eco.workday.application.common.domain.model.Sort

/** Which part of a sorted list of assignments to return. */
sealed interface AssignmentPaging {
    val sort: List<Sort>

    /** Page number [page] (counted from 0) of pages of [size] assignments. */
    data class Paged(
        val page: Int,
        val size: Int,
        override val sort: List<Sort> = emptyList(),
    ) : AssignmentPaging

    /** The whole list, for example for the assignment selector. */
    data class Unpaged(
        override val sort: List<Sort> = emptyList(),
    ) : AssignmentPaging
}
