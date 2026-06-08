package com.ideacommons.app.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for [Idea] data model and [IdeaTag] enum.
 */
class IdeaTest {

    @Test
    fun `idea data class default values are correct`() {
        val idea = Idea()
        assertEquals("", idea.id)
        assertEquals("", idea.title)
        assertEquals(emptyList<String>(), idea.tags)
        assertEquals("", idea.summary)
        assertEquals(CreativeCommonsLicense.CC_BY_SA_40.code, idea.license)
        assertEquals(CreativeCommonsLicense.CC_BY_SA_40, idea.licenseEnum)
    }

    @Test
    fun `idea with CC0 license resolves correctly`() {
        val idea = Idea(license = "CC0")
        assertEquals(CreativeCommonsLicense.CC0, idea.licenseEnum)
    }

    @Test
    fun `idea licenseEnum falls back to default for unknown license`() {
        val idea = Idea(license = "invalid-license")
        assertEquals(CreativeCommonsLicense.CC_BY_SA_40, idea.licenseEnum)
    }

    @Test
    fun `all IdeaTag entries have Chinese display names`() {
        IdeaTag.entries.forEach { tag ->
            assertTrue(
                "Tag ${tag.name} display name should not be blank",
                tag.displayName.isNotBlank()
            )
        }
    }

    @Test
    fun `IdeaTag fromDisplayName returns correct tag`() {
        assertEquals(IdeaTag.TECHNOLOGY, IdeaTag.fromDisplayName("科技"))
        assertEquals(IdeaTag.ART, IdeaTag.fromDisplayName("艺术"))
        assertEquals(IdeaTag.SOCIAL_EXPERIMENT, IdeaTag.fromDisplayName("社会实验"))
        assertEquals(IdeaTag.GAME, IdeaTag.fromDisplayName("游戏"))
        assertEquals(IdeaTag.PURE_FANTASY, IdeaTag.fromDisplayName("纯幻想"))
        assertEquals(IdeaTag.FEASIBLE, IdeaTag.fromDisplayName("可落地"))
    }

    @Test
    fun `IdeaTag fromDisplayName returns null for unknown`() {
        assertEquals(null, IdeaTag.fromDisplayName("不存在的标签"))
    }

    @Test
    fun `IdeaFilter default has no filters`() {
        val filter = IdeaFilter()
        assertTrue(filter.selectedTags.isEmpty())
        assertEquals(null, filter.selectedLicense)
        assertTrue(filter.searchQuery.isEmpty())
    }
}
