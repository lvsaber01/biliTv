package com.lvsaber.bilitv.data

import org.junit.Assert.assertEquals
import org.junit.Test

class RouteTimeoutsTest {
    @Test fun automaticSwitchUsesShorterTimeouts() {
        assertEquals(RouteTimeouts(1200, 2000), alternateTimeouts(AppSettings(), false))
    }

    @Test fun manualOrDisabledKeepsOriginalTimeouts() {
        val original = RouteTimeouts(1500, 2500)
        assertEquals(original, alternateTimeouts(AppSettings(), true))
        assertEquals(original, alternateTimeouts(AppSettings(autoRouteSwitchEnabled = false), false))
        assertEquals(original, alternateTimeouts(AppSettings(routePolicy = AppSettings.RoutePolicy.PREFER_PRIMARY), false))
    }

    @Test fun backupFallsBackToPrimary() {
        val routes = PlaybackRouteSet(listOf(
            PlaybackRoute("route-0", "primary", videoUrl = "main", primary = true),
            PlaybackRoute("route-1", "backup", videoUrl = "other"),
        ))
        assertEquals(listOf("other", "main"), routes.select("route-1").urlsFor("other"))
        assertEquals("route-0", routes.select("missing").selectedRoute?.id)
    }
}
