package community.flock.eco.workday.application.document.domain.ports

import java.util.UUID

interface DocumentStoragePort {
    fun storeDocument(byteArray: ByteArray): UUID

    fun readDocument(uuid: UUID): ByteArray
}
