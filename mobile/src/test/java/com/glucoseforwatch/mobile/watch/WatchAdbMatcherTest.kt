package com.glucoseforwatch.mobile.watch

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WatchAdbMatcherTest {
    private val watch = "adb-3A251RTJWWKFFD-DKGmGk"

    @Test
    fun pairing_and_connection_of_the_same_watch_make_a_target() {
        val target = WatchAdbMatcher.match(
            pairing = listOf(AdbService(watch, "192.168.1.107", 36841)),
            connect = listOf(AdbService("adb-OTHER-xyz", "192.168.1.50", 40000), AdbService(watch, "192.168.1.107", 45775)),
        )

        assertEquals(WatchAdbTarget(watch, "192.168.1.107", 36841, 45775), target)
    }

    @Test
    fun no_target_without_the_pairing_screen_or_the_connection_service() {
        assertNull(WatchAdbMatcher.match(emptyList(), listOf(AdbService(watch, "192.168.1.107", 45775))))
        assertNull(WatchAdbMatcher.match(listOf(AdbService(watch, "192.168.1.107", 36841)), emptyList()))
    }

    @Test
    fun services_of_different_watches_or_hosts_are_not_mixed() {
        assertNull(
            WatchAdbMatcher.match(
                listOf(AdbService(watch, "192.168.1.107", 36841)),
                listOf(AdbService("adb-OTHER-xyz", "192.168.1.107", 45775), AdbService(watch, "192.168.1.99", 45775)),
            ),
        )
    }
}
