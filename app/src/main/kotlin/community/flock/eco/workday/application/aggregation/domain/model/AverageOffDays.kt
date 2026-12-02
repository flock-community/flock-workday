package community.flock.eco.workday.application.aggregation.domain.model

/** The days someone does not work for a client in an average year, by the reason why. */
data class AverageOffDays(
    val holiDays: Int,
    val sickDays: Int,
    val publicDays: Int,
    val trainingDays: Int,
) {
    fun total(): Int = holiDays + sickDays + publicDays + trainingDays
}
