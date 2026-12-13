package com.sirisdevelopment.motormind.engine

import com.google.ai.edge.litertlm.Content
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.Message
import kotlin.test.Test
import kotlin.test.assertEquals

/** The Android reply is the message's text parts joined, as replyText does for iOS's JSON. */
class TextOfTest {
    @Test fun joinsTheTextParts() {
        val message = Message.model(Contents.of(Content.Text("Hello, \"world\".\n"), Content.Text("Bye")))
        assertEquals("Hello, \"world\".\nBye", textOf(message))
    }

    @Test fun anEmptyReplyIsEmptyText() {
        assertEquals("", textOf(Message.model(Contents.of(emptyList()))))
    }
}
