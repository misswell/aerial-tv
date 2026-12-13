package app.orchard.tv.guard

import org.junit.Assert.assertEquals
import org.junit.Test

class GuardSetupCustomTest {
    @Test
    fun removesOnlyTheOfficialGuard() {
        assertEquals(
            listOf(
                "com.iflytek.xiri/tv.yuyin.XiriAccessibilityService",
                "app.orchard.tv.custom/app.orchard.tv.guard.HomeGuardService",
            ),
            GuardSetup.withoutOfficialGuardEntries(
                listOf(
                    "com.iflytek.xiri/tv.yuyin.XiriAccessibilityService",
                    "app.orchard.tv/app.orchard.tv.guard.HomeGuardService",
                    "app.orchard.tv.custom/app.orchard.tv.guard.HomeGuardService",
                ),
            ),
        )
    }

    @Test
    fun removesOnlyTheOfficialNotificationListener() {
        assertEquals(
            listOf("app.orchard.tv.custom/app.orchard.tv.guard.RevivalListener"),
            GuardSetup.withoutOfficialListenerEntries(
                listOf(
                    "app.orchard.tv/app.orchard.tv.guard.RevivalListener",
                    "app.orchard.tv.custom/app.orchard.tv.guard.RevivalListener",
                ),
            ),
        )
    }
}
