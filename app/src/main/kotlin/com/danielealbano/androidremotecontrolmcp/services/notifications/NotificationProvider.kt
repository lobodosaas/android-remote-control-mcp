package com.danielealbano.androidremotecontrolmcp.services.notifications

data class NotificationData(
    val notificationId: String,
    val packageName: String,
    val appName: String,
    val title: String?,
    val text: String?,
    val bigText: String?,
    val subText: String?,
    val timestamp: Long,
    val isOngoing: Boolean,
    val isClearable: Boolean,
    val category: String?,
    val groupKey: String?,
    val actions: List<NotificationActionData>,
    /** Messages of a conversation notification (MessagingStyle), oldest first; empty for other notifications. */
    val messages: List<NotificationMessageData> = emptyList(),
    val isGroupConversation: Boolean = false,
    /** True for the summary notification that groups an app's conversation notifications. */
    val isGroupSummary: Boolean = false,
    /** Conversation shortcut id; messaging apps use a stable id of the chat (WhatsApp: the contact's JID). */
    val shortcutId: String? = null,
)

/** One message of a conversation notification. [sender] is null when the device's own user wrote it. */
data class NotificationMessageData(
    val text: String,
    val timestamp: Long,
    val sender: String?,
)

/**
 * Hash of what a notification shows, used to drop re-posts that changed nothing. The post time is left out
 * on purpose (apps re-post unchanged notifications); each message's own timestamp is included, so the same
 * text sent twice is a change and not a duplicate.
 */
fun NotificationData.contentHash(): Int {
    var hash = title?.hashCode() ?: 0
    hash = CONTENT_HASH_PRIME * hash + (text?.hashCode() ?: 0)
    hash = CONTENT_HASH_PRIME * hash + (bigText?.hashCode() ?: 0)
    hash = CONTENT_HASH_PRIME * hash + (subText?.hashCode() ?: 0)
    hash = CONTENT_HASH_PRIME * hash + actions.size
    for (message in messages) {
        hash = CONTENT_HASH_PRIME * hash + message.text.hashCode()
        hash = CONTENT_HASH_PRIME * hash + message.timestamp.hashCode()
    }
    return hash
}

private const val CONTENT_HASH_PRIME = 31

data class NotificationActionData(
    val actionId: String,
    val index: Int,
    val title: String,
    val acceptsText: Boolean,
)

interface NotificationProvider {
    fun isReady(): Boolean

    suspend fun getNotifications(
        packageName: String? = null,
        limit: Int? = null,
    ): List<NotificationData>

    suspend fun openNotification(notificationId: String): Result<Unit>

    suspend fun dismissNotification(notificationId: String): Result<Unit>

    suspend fun snoozeNotification(
        notificationId: String,
        durationMs: Long,
    ): Result<Unit>

    suspend fun executeAction(actionId: String): Result<Unit>

    suspend fun replyToAction(
        actionId: String,
        text: String,
    ): Result<Unit>
}
