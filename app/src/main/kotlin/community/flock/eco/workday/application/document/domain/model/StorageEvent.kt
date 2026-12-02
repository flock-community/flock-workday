package community.flock.eco.workday.application.document.domain.model

import community.flock.eco.workday.application.common.domain.model.Event

sealed class StorageEvent(
    open val entity: Any,
) : Event

data class PutObjectStorageEvent(
    override val entity: Any,
) : StorageEvent(entity)

data class PutChunkObjectStorageEvent(
    override val entity: Any,
) : StorageEvent(entity)

data class CompleteObjectStorageEvent(
    override val entity: Any,
) : StorageEvent(entity)
