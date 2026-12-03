package community.flock.eco.workday.application.common.adapters.outbound.database.mappers

import community.flock.eco.workday.application.common.domain.model.Direction
import community.flock.eco.workday.application.common.domain.model.Page
import community.flock.eco.workday.application.common.domain.model.Pageable
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Page as PageEntity
import org.springframework.data.domain.Sort as SpringSort

fun <ENTITY> PageEntity<ENTITY>.toDomainPage(): Page<ENTITY> =
    Page(
        totalPages = totalPages,
        totalElements = totalElements,
        content = content,
    )

fun <ENTITY, DOMAIN> PageEntity<ENTITY>.toDomainPage(entityMapper: ENTITY.() -> (DOMAIN)): Page<DOMAIN> =
    Page(
        totalPages = totalPages,
        totalElements = totalElements,
        content = content.map { entityMapper(it) },
    )

/**
 * The page with its content mapped as a whole, so the mapper can load what the entities
 * refer to in one go instead of entity by entity.
 */
fun <ENTITY, DOMAIN> PageEntity<ENTITY>.toDomainPageOf(contentMapper: (List<ENTITY>) -> List<DOMAIN>): Page<DOMAIN> =
    Page(
        totalPages = totalPages,
        totalElements = totalElements,
        content = contentMapper(content),
    )

fun Pageable.toEntity(): PageRequest {
    val sort1 = sort
    return if (sort1.isNullOrEmpty()) {
        PageRequest.of(page, size)
    } else {
        PageRequest.of(
            page,
            size,
            sort1
                .map { SpringSort.by(it.direction.toEntity(), it.property) }
                .reduce { acc, sort -> acc.and(sort) },
        )
    }
}

fun Direction.toEntity(): SpringSort.Direction =
    when (this) {
        Direction.ASC -> SpringSort.Direction.ASC
        Direction.DESC -> SpringSort.Direction.DESC
    }
