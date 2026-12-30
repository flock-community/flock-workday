package community.flock.eco.workday.browser

import org.junit.jupiter.api.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AllowedAddressesTest {
    private val allowed = AllowedAddresses(listOf("Stedin-vms.my.site.com"))

    @Test
    fun `pages and data come from the allowed host only`() {
        assertTrue(allowed.allows("https://stedin-vms.my.site.com/vms/login"))
        assertTrue(allowed.allows("https://stedin-vms.my.site.com/aura?r=1", "POST", "xhr"))
        assertFalse(allowed.allows("https://other.my.site.com/vms/login"))
        assertFalse(allowed.allows("https://stedin-vms.my.site.com.evil.com/"))
        assertFalse(allowed.allows("https://evil.com/", "GET", "document"))
        assertFalse(allowed.allows("https://evil.com/collect", "GET", "xhr"))
        assertFalse(allowed.allows("https://evil.com/collect", "GET", "fetch"))
        assertFalse(allowed.allows("https://evil.com/collect", "POST", "ping"))
    }

    @Test
    fun `static parts of a page may come from another public host, but nothing is sent there`() {
        assertTrue(allowed.allows("https://static.lightning.force.com/app.js", "GET", "script"))
        assertTrue(allowed.allows("https://fonts.gstatic.com/a.woff2?x=a|b", "GET", "font"))
        assertFalse(allowed.allows("https://static.lightning.force.com/app.js", "POST", "script"))
    }

    @Test
    fun `an address that is not public is never requested, also when its host is allowed`() {
        listOf(
            "http://metadata.google.internal/computeMetadata/v1/",
            "https://metadata.google.internal/",
            "https://169.254.169.254/",
            "https://[::1]/",
            "https://localhost/",
            "https://workday-app-abc.a.run.app/",
            "https://user@example.com/",
            "https://example.com:8443/",
            "http://example.com/",
            "file:///etc/passwd",
            "not an address",
        ).forEach { url ->
            val hosts = AllowedAddresses(listOfNotNull(AllowedAddresses.hostOf(url)))
            assertFalse(hosts.allows(url), url)
            assertFalse(hosts.allows(url, "GET", "image"), url)
        }
    }
}
