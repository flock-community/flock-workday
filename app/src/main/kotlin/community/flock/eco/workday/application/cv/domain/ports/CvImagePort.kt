package community.flock.eco.workday.application.cv.domain.ports

import community.flock.eco.workday.application.cv.domain.model.CvImage

/**
 * The images of a CV document, drawn from what was uploaded (PNG, JPEG, GIF, WebP or
 * SVG). Sizes are in points; an image that cannot be read gives none.
 */
interface CvImagePort {
    /** The photo beside the personal details: a square, cropped to fill it. */
    fun photo(
        data: ByteArray,
        size: Double,
    ): CvImage?

    /** A logo, as large as fits in [maxWidth] by [maxHeight], keeping its shape. */
    fun logo(
        data: ByteArray,
        maxWidth: Double,
        maxHeight: Double,
    ): CvImage?

    /** The Flock disc at the top of every page. */
    fun disc(size: Double): CvImage?
}
