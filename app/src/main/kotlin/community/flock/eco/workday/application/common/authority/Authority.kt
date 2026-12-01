package community.flock.eco.workday.application.common.authority

import java.io.Serializable

interface Authority : Serializable {
    fun toName() = "${javaClass.simpleName}.${toString()}"
}
