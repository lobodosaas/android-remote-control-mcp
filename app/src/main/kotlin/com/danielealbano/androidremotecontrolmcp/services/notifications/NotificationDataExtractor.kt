package com.danielealbano.androidremotecontrolmcp.services.notifications

import android.app.Notification
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.service.notification.StatusBarNotification
import com.danielealbano.androidremotecontrolmcp.utils.Logger
import java.util.concurrent.ConcurrentHashMap

object NotificationDataExtractor {
    private const val TAG = "MCP:NotifExtractor"
    private val appNameCache = ConcurrentHashMap<String, String>()

    fun extract(
        sbn: StatusBarNotification,
        context: Context,
    ): NotificationData {
        val notification = sbn.notification
        val extras = notification.extras
        val appName =
            appNameCache.getOrPut(sbn.packageName) {
                val pm = context.packageManager
                try {
                    pm
                        .getApplicationLabel(
                            pm.getApplicationInfo(sbn.packageName, PackageManager.ApplicationInfoFlags.of(0)),
                        ).toString()
                } catch (_: PackageManager.NameNotFoundException) {
                    Logger.d(TAG, "App not found for ${sbn.packageName}, using package name")
                    sbn.packageName
                }
            }
        val actions =
            notification.actions?.mapIndexed { index, action ->
                NotificationActionData(
                    actionId = NotificationProviderImpl.computeActionHash(sbn.key, index),
                    index = index,
                    title = action.title?.toString() ?: "",
                    acceptsText = action.remoteInputs?.any { !it.isDataOnly } ?: false,
                )
            } ?: emptyList()
        return NotificationData(
            notificationId = NotificationProviderImpl.computeNotificationHash(sbn.key),
            packageName = sbn.packageName,
            appName = appName,
            title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString(),
            text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString(),
            bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString(),
            subText = extras.getCharSequence(Notification.EXTRA_SUB_TEXT)?.toString(),
            timestamp = sbn.postTime,
            isOngoing = notification.flags and Notification.FLAG_ONGOING_EVENT != 0,
            isClearable = sbn.isClearable,
            category = notification.category,
            groupKey = sbn.groupKey,
            actions = actions,
            messages = extractMessages(extras),
            isGroupConversation = extras.getBoolean(Notification.EXTRA_IS_GROUP_CONVERSATION, false),
            isGroupSummary = notification.flags and Notification.FLAG_GROUP_SUMMARY != 0,
            shortcutId = notification.shortcutId,
        )
    }

    /** The messages of a MessagingStyle notification (each with its own timestamp), or none. */
    private fun extractMessages(extras: Bundle): List<NotificationMessageData> =
        try {
            // Typed read: anything in the array that is not a Bundle is rejected instead of being unparcelled.
            val bundles = extras.getParcelableArray(Notification.EXTRA_MESSAGES, Bundle::class.java)
            if (bundles == null) {
                emptyList()
            } else {
                Notification.MessagingStyle.Message.getMessagesFromBundleArray(bundles).mapNotNull { message ->
                    val text = message.text?.toString() ?: return@mapNotNull null
                    NotificationMessageData(
                        text = text,
                        timestamp = message.timestamp,
                        sender = message.senderPerson?.name?.toString(),
                    )
                }
            }
        } catch (
            @Suppress("TooGenericExceptionCaught") e: Exception,
        ) {
            // Another app built this notification: a malformed extra must not break the listener.
            Logger.d(TAG, "Could not read conversation messages: ${e.javaClass.simpleName}")
            emptyList()
        }
}
