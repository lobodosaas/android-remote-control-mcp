package com.danielealbano.androidremotecontrolmcp.services.notifications

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("NotificationData.contentHash")
class NotificationContentHashTest {
    private val base =
        NotificationData(
            notificationId = "abc12345",
            packageName = "com.whatsapp.w4b",
            appName = "WhatsApp Business",
            title = "Maria",
            text = "ok",
            bigText = null,
            subText = null,
            timestamp = 1L,
            isOngoing = false,
            isClearable = true,
            category = "msg",
            groupKey = null,
            actions = emptyList(),
            messages = listOf(NotificationMessageData("ok", 1000L, "Maria")),
        )

    @Test
    fun `same content re-posted with a new post time is a duplicate`() {
        assertEquals(base.contentHash(), base.copy(timestamp = 999L).contentHash())
    }

    @Test
    fun `same text sent again is not a duplicate`() {
        val repeated = base.copy(messages = base.messages + NotificationMessageData("ok", 2000L, "Maria"))
        assertNotEquals(base.contentHash(), repeated.contentHash())
    }

    @Test
    fun `different text is not a duplicate`() {
        assertNotEquals(base.contentHash(), base.copy(text = "outra").contentHash())
    }
}
