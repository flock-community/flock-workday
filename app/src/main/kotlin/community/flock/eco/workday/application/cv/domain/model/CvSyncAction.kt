package community.flock.eco.workday.application.cv.domain.model

/** What a copy does with a field at sync: accept the base's version, skip it, or promote its own to the base. */
enum class CvSyncAction {
    ACCEPT,
    SKIP,
    PROMOTE,
}
