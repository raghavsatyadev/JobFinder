@file:OptIn(ExperimentalForeignApi::class)

package io.github.raghavsatyadev.jobfinder.ios

import io.github.raghavsatyadev.jobfinder.ui.platform.NotificationPermission
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusDenied
import platform.UserNotifications.UNAuthorizationStatusEphemeral
import platform.UserNotifications.UNAuthorizationStatusProvisional
import platform.UserNotifications.UNUserNotificationCenter

/** [NotificationPermission] on iOS via [UNUserNotificationCenter]. */
class IosNotificationPermission : NotificationPermission {
  private val _granted = MutableStateFlow(false)
  override val granted: StateFlow<Boolean> = _granted.asStateFlow()

  private val _permanentlyDenied = MutableStateFlow(false)
  override val permanentlyDenied: StateFlow<Boolean> = _permanentlyDenied.asStateFlow()

  init {
    refresh()
  }

  override fun refresh() {
    UNUserNotificationCenter.currentNotificationCenter()
      .getNotificationSettingsWithCompletionHandler { settings ->
        val status = settings?.authorizationStatus
        val allowed =
          status == UNAuthorizationStatusAuthorized ||
            status == UNAuthorizationStatusProvisional ||
            status == UNAuthorizationStatusEphemeral
        _granted.value = allowed
        _permanentlyDenied.value = status == UNAuthorizationStatusDenied
      }
  }

  override fun request() {
    if (_permanentlyDenied.value) {
      openSettings()
      return
    }
    UNUserNotificationCenter.currentNotificationCenter().requestAuthorizationWithOptions(
      UNAuthorizationOptionAlert or UNAuthorizationOptionSound or UNAuthorizationOptionBadge
    ) { allowed, _ ->
      _granted.value = allowed
      refresh()
    }
  }

  override fun openSettings() {
    val url = NSURL.URLWithString(UIApplicationOpenSettingsURLString) ?: return
    UIApplication.sharedApplication.openURL(url, emptyMap<Any?, Any>(), null)
  }
}
