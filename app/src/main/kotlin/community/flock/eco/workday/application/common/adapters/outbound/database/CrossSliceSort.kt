package community.flock.eco.workday.application.common.adapters.outbound.database

import community.flock.eco.workday.application.common.domain.model.Direction
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Sort

/**
 * Whether [this] sort names a property of something another slice holds, such as
 * `person.firstname`. A slice's tables only hold the ids of what other slices hold,
 * so the database cannot sort on such a property: the adapter sorts in memory instead.
 */
fun List<Sort>?.refersToOtherSlice(): Boolean = orEmpty().any { '.' in it.property }

/** [this] rows sorted on [sort], with [key] giving the value of a sort property of a row. */
fun <T> List<T>.sortedBy(
    sort: List<Sort>,
    key: (T, String) -> Comparable<*>?,
): List<T> {
    val comparators =
        sort.map { order ->
            @Suppress("UNCHECKED_CAST")
            val ascending =
                Comparator<T> {
                    a,
                    b,
                    ->
                    compareValues(key(a, order.property) as Comparable<Any>?, key(b, order.property) as Comparable<Any>?)
                }
            if (order.direction == Direction.DESC) ascending.reversed() else ascending
        }
    return comparators.reduceOrNull { acc, comparator -> acc.then(comparator) }?.let(::sortedWith) ?: this
}

/** Page [page] of [size] rows of [this] already sorted rows. */
fun <T> List<T>.page(
    page: Int,
    size: Int,
): Page<T> =
    Page(
        totalPages = if (size <= 0) 1 else (this.size + size - 1) / size,
        totalElements = this.size.toLong(),
        content = if (size <= 0) this else drop(page * size).take(size),
    )

/** Thrown when a list is asked to be sorted on a property the adapter cannot sort on. */
class UnsortablePropertyException(
    property: String,
) : IllegalArgumentException("Cannot sort on $property")
