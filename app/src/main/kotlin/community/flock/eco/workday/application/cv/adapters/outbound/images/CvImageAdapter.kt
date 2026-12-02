package community.flock.eco.workday.application.cv.adapters.outbound.images

import community.flock.eco.workday.application.cv.domain.model.CvImage
import community.flock.eco.workday.application.cv.domain.ports.CvImagePort
import org.springframework.stereotype.Component

/** Draws the images of a CV with [CvImages]. */
@Component
class CvImageAdapter : CvImagePort {
    override fun photo(
        data: ByteArray,
        size: Double,
    ): CvImage? = CvImages.photo(data, size)

    override fun logo(
        data: ByteArray,
        maxWidth: Double,
        maxHeight: Double,
    ): CvImage? = CvImages.logo(data, maxWidth, maxHeight)

    override fun disc(size: Double): CvImage? = CvImages.disc(size)
}
