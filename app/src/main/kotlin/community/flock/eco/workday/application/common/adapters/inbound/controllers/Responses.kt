package community.flock.eco.workday.application.common.adapters.inbound.controllers

import org.springframework.http.ResponseEntity

fun <T> T?.toResponse(): ResponseEntity<T> =
    when (this) {
        is Unit -> ResponseEntity.noContent().build<T>()
        null -> ResponseEntity.notFound().build<T>()
        else -> ResponseEntity.ok<T>(this)
    }
