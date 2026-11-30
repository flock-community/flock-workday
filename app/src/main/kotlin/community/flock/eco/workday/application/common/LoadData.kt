package community.flock.eco.workday.application.common

interface LoadData<T> {
    fun load(n: Int = 33): Iterable<T>
}
