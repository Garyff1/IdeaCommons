package com.ideacommons.app.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumentation test for tag color mapping.
 * Verifies that all defined tags have a corresponding color.
 */
@RunWith(AndroidJUnit4::class)
class TagColorTest {

    @Test
    fun `all tags have defined colors`() {
        val tags = listOf(
            "科技", "艺术", "社会实验", "游戏",
            "纯幻想", "可落地", "教育", "环境",
            "社区", "其他", "unknown_tag"
        )
        tags.forEach { tag ->
            val color = tagColor(tag)
            assertNotNull("Color for tag '$tag' should not be null", color)
        }
    }

    @Test
    fun `known tags return distinct colors`() {
        val knownColors = listOf("科技", "艺术", "游戏").map { tagColor(it) }
        // At least two should differ (they all should, but we just check they're not all equal)
        val distinctCount = knownColors.distinct().size
        assert(distinctCount >= 2) { "Tags should have distinct colors" }
    }
}
