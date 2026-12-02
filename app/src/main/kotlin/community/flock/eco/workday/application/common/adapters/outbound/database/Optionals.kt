package community.flock.eco.workday.application.common.adapters.outbound.database

import java.util.Optional

fun <T> Optional<T>.toNullable(): T? = orElse(null)
