package community.flock.eco.workday.application.document.domain.services

import community.flock.eco.workday.application.document.domain.ports.DocumentStoragePort
import java.util.UUID

class DocumentService(
    private val documentStorage: DocumentStoragePort,
) {
    fun storeDocument(byteArray: ByteArray): UUID = documentStorage.storeDocument(byteArray)

    fun readDocument(uuid: UUID): ByteArray = documentStorage.readDocument(uuid)
}
