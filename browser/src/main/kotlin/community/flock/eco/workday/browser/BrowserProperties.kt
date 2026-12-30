package community.flock.eco.workday.browser

import org.springframework.boot.context.properties.ConfigurationProperties

/** [executable] can name another Chrome or Chromium than the Google Chrome of the image, such as for local development. */
@ConfigurationProperties(prefix = "browser")
data class BrowserProperties(
    val executable: String = "",
)
