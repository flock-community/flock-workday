package community.flock.eco.workday.browser

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

/**
 * The browser service: a Chrome that Workday drives over a WebSocket (see SessionHandler). It runs in a
 * container of its own, without the database, the secrets or the agents of Workday. It has no login of its
 * own: on Google Cloud, Cloud Run only lets the service account of Workday in. Never make it public.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
class Application

fun main(args: Array<String>) {
    runApplication<Application>(*args)
}
