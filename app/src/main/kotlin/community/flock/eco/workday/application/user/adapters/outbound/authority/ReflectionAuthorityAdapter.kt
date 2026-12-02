package community.flock.eco.workday.application.user.adapters.outbound.authority

import community.flock.eco.workday.application.common.authority.Authority
import community.flock.eco.workday.application.user.domain.ports.AuthorityPort
import org.reflections.Reflections
import org.springframework.stereotype.Component

/** Finds the authorities on the classpath: the constants of every enum that is an [Authority]. */
@Component
class ReflectionAuthorityAdapter : AuthorityPort {
    private val reflections = Reflections("community.flock.eco")

    private val classes: Set<Class<out Authority>> = reflections.getSubTypesOf(Authority::class.java).toSet()

    override fun findAllNames(): List<String> =
        classes
            .filter { it.isEnum }
            .flatMap { it.enumConstants.toList() }
            .map { it.toName() }
}
