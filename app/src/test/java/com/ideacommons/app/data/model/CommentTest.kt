package com.ideacommons.app.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for [Comment] data model.
 */
class CommentTest {

    @Test
    fun `comment default values are correct`() {
        val comment = Comment()
        assertEquals("", comment.id)
        assertEquals("", comment.content)
        assertEquals("", comment.authorId)
        assertEquals("", comment.authorName)
        assertEquals(null, comment.parentId)
    }

    @Test
    fun `top-level comment has isTopLevel true`() {
        val comment = Comment(parentId = null)
        assertTrue(comment.isTopLevel)

        val comment2 = Comment(parentId = "")
        assertTrue(comment2.isTopLevel)
    }

    @Test
    fun `reply comment has isTopLevel false`() {
        val reply = Comment(parentId = "some-parent-id")
        assertFalse(reply.isTopLevel)
    }
}
