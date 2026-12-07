package pl.cisza.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Checks mapping of Android package names to supported sources. */
class SourceTest {

    /** Known chat app packages map to their source. */
    @Test
    fun knownPackageIsMapped() {
        assertEquals(Source.WHATSAPP, Source.fromPackage("com.whatsapp"))
        assertEquals(Source.INSTAGRAM, Source.fromPackage("com.instagram.android"))
    }

    /** Other apps, including the main Facebook app, are ignored. */
    @Test
    fun unknownPackageIsIgnored() {
        assertNull(Source.fromPackage("com.facebook.katana"))
    }
}
