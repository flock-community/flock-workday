package community.flock.eco.workday.application.config.cloud

import community.flock.eco.workday.application.document.domain.model.PutObjectStorageEvent
import community.flock.eco.workday.application.document.domain.model.StorageChuck
import community.flock.eco.workday.application.document.domain.model.StorageMultipartObject
import community.flock.eco.workday.application.document.domain.model.StorageObject
import community.flock.eco.workday.application.document.domain.ports.ObjectStoragePort
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Component
import org.springframework.web.multipart.MultipartFile
import java.io.File
import java.io.InputStream

@Component
@ConditionalOnProperty("flock.eco.cloud.stub.enabled")
class StubStoreService(
    private val publisher: ApplicationEventPublisher,
) : ObjectStoragePort {
    private val logger = LoggerFactory.getLogger(javaClass)

    private val store: MutableMap<String, MutableMap<String, ByteArray>> = mutableMapOf()

    private fun put(
        bucket: String,
        key: String,
        array: ByteArray,
    ) {
        store
            .getOrPut(bucket) { mutableMapOf() }
            .also {
                it[key] = array
                logger.info("Put file in bucket: $bucket with key: $key")
                publisher.publishEvent(PutObjectStorageEvent(array))
            }
    }

    fun get(
        bucket: String,
        key: String,
    ): ByteArray? =
        store[bucket]
            ?.get(key)
            .also {
                logger.info("Get file from bucket: $bucket and key: $key")
            }

    override fun listObjects(
        bucket: String,
        prefix: String?,
    ): List<String> =
        store[bucket]
            ?.map { it.key }
            ?.filter { it.startsWith(prefix ?: "") }
            ?.take(100)
            ?: listOf()

    override fun hasObject(
        bucket: String,
        key: String,
    ): Boolean = store[bucket]?.contains(key) ?: false

    override fun getObject(
        bucket: String,
        key: String,
    ): ByteArray? = store[bucket]?.get(key)

    override fun putObject(
        bucket: String,
        key: String,
        file: File,
    ): StorageObject =
        put(bucket, key, file.readBytes())
            .let { StorageObject() }

    // Not part of the port, which cannot refer to Spring
    fun putObject(
        bucket: String,
        key: String,
        file: MultipartFile,
    ): StorageObject =
        put(bucket, key, file.bytes)
            .let { StorageObject() }

    override fun putObject(
        bucket: String,
        key: String,
        input: InputStream,
        length: Long,
    ): StorageObject =
        put(bucket, key, input.readBytes())
            .let { StorageObject() }

    override fun initChunk(
        bucket: String,
        key: String,
        metadata: Map<String, String>?,
    ): StorageMultipartObject =
        put(bucket, key, ByteArray(0))
            .let { StorageMultipartObject(uploadId = "0") }

    // Not part of the port, which cannot refer to Spring
    fun putChunk(
        bucket: String,
        key: String,
        uploadId: String,
        index: Int,
        file: MultipartFile,
    ): StorageChuck =
        get(bucket, key)
            ?.let {
                put(bucket, key, (it + file.bytes))
            }.let { StorageChuck() }

    override fun putChunk(
        bucket: String,
        key: String,
        uploadId: String,
        index: Int,
        file: File,
    ): StorageChuck =
        get(bucket, key)
            ?.let {
                put(bucket, key, it + file.readBytes())
            }.let { StorageChuck() }

    override fun putChunk(
        bucket: String,
        key: String,
        uploadId: String,
        index: Int,
        length: Long,
        input: InputStream,
    ): StorageChuck =
        get(bucket, key)
            ?.let {
                put(bucket, key, (it + input.readBytes()))
            }.let { StorageChuck() }

    override fun completeChunk(
        bucket: String,
        key: String,
        uploadId: String,
    ): StorageObject = StorageObject()
}
