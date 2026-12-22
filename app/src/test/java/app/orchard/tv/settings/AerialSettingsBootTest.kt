package app.orchard.tv.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class AerialSettingsBootTest {
    @Test
    fun backgroundAudioPrecedesPlayerAndRespectsRestrictions() {
        val audio = app.orchard.tv.BackgroundStartup.PACKAGE
        val player = "com.xiaodianshi.tv.yst"
        val saved = AerialSettings.parseBootApps("$audio\n$player\n$audio")
        assertEquals(listOf(audio, player), AerialSettings.bootAppsForLaunch(saved, null, null))
        assertEquals(listOf(audio), AerialSettings.bootAppsForLaunch(saved, player, null))
        assertEquals(listOf(player), AerialSettings.bootAppsForLaunch(saved, null, setOf(player)))
    }

    @Test
    fun parsesSavedOrderWithoutBlanksOrDuplicates() {
        assertEquals(
            listOf("com.example.one", "com.example.two"),
            AerialSettings.parseBootApps("\n com.example.one \ncom.example.two\ncom.example.one\n"),
        )
    }

    @Test
    fun togglingAddsAtTheEndAndRemovesWithoutReorderingOthers() {
        val first = AerialSettings.toggledBootApps(emptyList(), "com.example.one")
        val both = AerialSettings.toggledBootApps(first, "com.example.two")
        assertEquals(listOf("com.example.one", "com.example.two"), both)
        assertEquals(
            listOf("com.example.two"),
            AerialSettings.toggledBootApps(both, "com.example.one"),
        )
    }

    @Test
    fun launchListSkipsTheForegroundTargetAndKidsDisallowedApps() {
        assertEquals(
            listOf("com.example.one", "com.example.three"),
            AerialSettings.bootAppsForLaunch(
                pkgs = listOf("com.example.one", "com.example.two", "com.example.three"),
                targetPkg = "com.example.two",
                allowed = setOf("com.example.one", "com.example.three"),
            ),
        )
    }
}
