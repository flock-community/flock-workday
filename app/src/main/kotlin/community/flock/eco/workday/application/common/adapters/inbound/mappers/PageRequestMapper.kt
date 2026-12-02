package community.flock.eco.workday.application.common.adapters.inbound.mappers

import community.flock.eco.workday.application.common.domain.model.Direction
import community.flock.eco.workday.application.common.domain.model.Pageable
import community.flock.eco.workday.application.common.domain.model.Sort
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort as SpringSort

fun PageRequest.toDomain(): Pageable {
    val toList = sort.toList()
    return Pageable(
        page = pageNumber,
        size = pageSize,
        sort =
            toList.map { s ->
                Sort(
                    property = s.property,
                    direction = s.direction.toDomain(),
                )
            },
    )
}

private fun SpringSort.Direction.toDomain(): Direction =
    when (this) {
        SpringSort.Direction.ASC -> Direction.ASC
        SpringSort.Direction.DESC -> Direction.DESC
    }
