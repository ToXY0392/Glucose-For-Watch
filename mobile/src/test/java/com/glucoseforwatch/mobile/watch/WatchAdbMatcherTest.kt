package com.glucoseforwatch.mobile.watch

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.InetAddress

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

    @Test
    fun same_name_announced_by_two_hosts_is_ambiguous() {
        assertNull(
            WatchAdbMatcher.match(
                pairing = listOf(AdbService(watch, "192.168.1.107", 36841), AdbService(watch, "192.168.1.66", 36841)),
                connect = listOf(AdbService(watch, "192.168.1.107", 45775), AdbService(watch, "192.168.1.66", 45775)),
            ),
        )
    }

    @Test
    fun two_watches_in_pairing_mode_are_ambiguous() {
        assertNull(
            WatchAdbMatcher.match(
                pairing = listOf(AdbService(watch, "192.168.1.107", 36841), AdbService("adb-OTHER-xyz", "192.168.1.50", 37000)),
                connect = listOf(AdbService(watch, "192.168.1.107", 45775), AdbService("adb-OTHER-xyz", "192.168.1.50", 40000)),
            ),
        )
    }

    @Test
    fun only_local_network_addresses_are_kept_ipv4_first() {
        val hosts =
            WatchAdbMatcher.lanHosts(
                listOf("127.0.0.1", "8.8.8.8", "0.0.0.0", "fe80::1", "192.168.1.107").map(InetAddress::getByName),
            )

        assertEquals(listOf("192.168.1.107"), hosts)
    }

    @Test
    fun ipv6_link_local_is_used_when_there_is_no_ipv4() {
        val hosts = WatchAdbMatcher.lanHosts(listOf("::1", "fe80::1").map(InetAddress::getByName))

        assertEquals(1, hosts.size)
        assertTrue(hosts.single().startsWith("fe80:"))
    }

    @Test
    fun loopback_or_public_address_alone_is_refused() {
        assertTrue(WatchAdbMatcher.lanHosts(listOf("127.0.0.1", "::1", "8.8.8.8").map(InetAddress::getByName)).isEmpty())
    }
}
