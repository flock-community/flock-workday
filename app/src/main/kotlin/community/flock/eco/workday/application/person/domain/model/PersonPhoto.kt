package community.flock.eco.workday.application.person.domain.model

import java.util.Base64

/**
 * The person's photo, shown in the header of each of their CVs. Kept apart from [Person] so
 * loading a person, which happens everywhere, does not load the photo's bytes as well.
 */
class PersonPhoto(
    val personId: Long,
    /** What the photo's bytes turned out to be. */
    val contentType: String,
    val data: ByteArray,
) {
    /** The photo as a data URL the browser can use directly as an `<img src>`. */
    fun dataUrl(): String = "data:$contentType;base64,${Base64.getEncoder().encodeToString(data)}"

    override fun toString(): String = "PersonPhoto(personId=$personId, contentType=$contentType)"

    companion object {
        /** The photo is small: half a megabyte is plenty, same ceiling as a logo. */
        const val MAX_SIZE = 512 * 1024
    }
}

/** The image bytes of a base64 string, optionally a data URL (`data:image/png;base64,...`). */
fun decodeImage(value: String): ByteArray = Base64.getDecoder().decode(value.substringAfter("base64,").trim())

/** A [PhotoChange] the service has checked: a replacement carries the content type its bytes turned out to be. */
sealed interface PersonPhotoUpdate {
    data object Keep : PersonPhotoUpdate

    data object Remove : PersonPhotoUpdate

    class Replace(
        val contentType: String,
        val data: ByteArray,
    ) : PersonPhotoUpdate
}

/** The photo is not an image the application accepts. */
class PersonPhotoInvalidException(
    override val message: String,
) : RuntimeException(message)
