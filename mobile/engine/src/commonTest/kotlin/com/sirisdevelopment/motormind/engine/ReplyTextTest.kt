package com.sirisdevelopment.motormind.engine

import kotlin.test.Test
import kotlin.test.assertEquals

class ReplyTextTest {
    @Test fun joinsTheTextPartsAndUnescapes() {
        val json = """{"role":"assistant","content":[{"type":"text","text":"Hello, \"world\".\nBye"}]}"""
        assertEquals("Hello, \"world\".\nBye", replyText(json))
    }
}
