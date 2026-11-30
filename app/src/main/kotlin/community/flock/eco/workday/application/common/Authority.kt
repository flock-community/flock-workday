package community.flock.eco.workday.application.common

import java.io.Serializable

interface Authority : Serializable {
    fun toName() = "${javaClass.simpleName}.${toString()}"
}
