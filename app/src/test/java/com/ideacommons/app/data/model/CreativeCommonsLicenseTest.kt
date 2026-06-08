package com.ideacommons.app.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for [CreativeCommonsLicense] enum.
 */
class CreativeCommonsLicenseTest {

    @Test
    fun `fromCode returns correct enum for known codes`() {
        assertEquals(CreativeCommonsLicense.CC_BY_SA_40, CreativeCommonsLicense.fromCode("CC-BY-SA-4.0"))
        assertEquals(CreativeCommonsLicense.CC_BY_NC_SA_40, CreativeCommonsLicense.fromCode("CC-BY-NC-SA-4.0"))
        assertEquals(CreativeCommonsLicense.CC_BY_ND_40, CreativeCommonsLicense.fromCode("CC-BY-ND-4.0"))
        assertEquals(CreativeCommonsLicense.CC0, CreativeCommonsLicense.fromCode("CC0"))
    }

    @Test
    fun `fromCode returns default for unknown code`() {
        assertEquals(CreativeCommonsLicense.CC_BY_SA_40, CreativeCommonsLicense.fromCode("UNKNOWN"))
        assertEquals(CreativeCommonsLicense.CC_BY_SA_40, CreativeCommonsLicense.fromCode(""))
    }

    @Test
    fun `CC BY-SA allows commercial and derivatives`() {
        assertTrue(CreativeCommonsLicense.CC_BY_SA_40.allowsCommercial)
        assertTrue(CreativeCommonsLicense.CC_BY_SA_40.allowsDerivatives)
        assertFalse(CreativeCommonsLicense.CC_BY_SA_40.isPublicDomain)
    }

    @Test
    fun `CC BY-NC-SA disallows commercial`() {
        assertFalse(CreativeCommonsLicense.CC_BY_NC_SA_40.allowsCommercial)
        assertTrue(CreativeCommonsLicense.CC_BY_NC_SA_40.allowsDerivatives)
    }

    @Test
    fun `CC BY-ND disallows derivatives`() {
        assertTrue(CreativeCommonsLicense.CC_BY_ND_40.allowsCommercial)
        assertFalse(CreativeCommonsLicense.CC_BY_ND_40.allowsDerivatives)
    }

    @Test
    fun `CC0 is public domain`() {
        assertTrue(CreativeCommonsLicense.CC0.allowsCommercial)
        assertTrue(CreativeCommonsLicense.CC0.allowsDerivatives)
        assertTrue(CreativeCommonsLicense.CC0.isPublicDomain)
    }

    @Test
    fun `all licenses have valid URLs`() {
        CreativeCommonsLicense.entries.forEach { license ->
            assertNotNull("License ${license.code} URL is null", license.url)
            assertTrue("License ${license.code} URL is empty", license.url.isNotBlank())
        }
    }

    @Test
    fun `all licenses have non-empty display names`() {
        CreativeCommonsLicense.entries.forEach { license ->
            assertTrue("License ${license.code} display name is empty", license.displayName.isNotBlank())
        }
    }

    @Test
    fun `IdeaTag fromDisplayName works correctly`() {
        assertEquals(IdeaTag.TECHNOLOGY, IdeaTag.fromDisplayName("科技"))
        assertEquals(IdeaTag.ART, IdeaTag.fromDisplayName("艺术"))
        assertEquals(IdeaTag.GAME, IdeaTag.fromDisplayName("游戏"))
        assertEquals(null, IdeaTag.fromDisplayName("不存在的标签"))
    }
}
