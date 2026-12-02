package community.flock.eco.workday.application.document.domain.ports

import community.flock.eco.workday.application.document.domain.model.StorageChuck
import community.flock.eco.workday.application.document.domain.model.StorageMultipartObject
import community.flock.eco.workday.application.document.domain.model.StorageObject
import java.io.File
import java.io.InputStream

/**
 * An object store with buckets. Nothing calls it; StubStoreService implements it. The overloads
 * that took a Spring MultipartFile are not part of the port, as the domain cannot refer to
 * Spring; the stub still has them.
 */
interface ObjectStoragePort {
    fun listObjects(
        bucket: String,
        prefix: String?,
    ): List<String>

    fun hasObject(
        bucket: String,
        key: String,
    ): Boolean

    fun getObject(
        bucket: String,
        key: String,
    ): ByteArray?

    fun putObject(
        bucket: String,
        key: String,
        file: File,
    ): StorageObject

    fun putObject(
        bucket: String,
        key: String,
        input: InputStream,
        length: Long,
    ): StorageObject

    fun initChunk(
        bucket: String,
        key: String,
        metadata: Map<String, String>? = null,
    ): StorageMultipartObject

    fun putChunk(
        bucket: String,
        key: String,
        uploadId: String,
        index: Int,
        file: File,
    ): StorageChuck

    fun putChunk(
        bucket: String,
        key: String,
        uploadId: String,
        index: Int,
        length: Long,
        input: InputStream,
    ): StorageChuck

    fun completeChunk(
        bucket: String,
        key: String,
        uploadId: String,
    ): StorageObject
}
