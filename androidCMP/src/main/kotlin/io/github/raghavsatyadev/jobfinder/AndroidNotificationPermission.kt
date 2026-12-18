package io.github.raghavsatyadev.jobfinder

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import io.github.raghavsatyadev.jobfinder.pairing.CurrentActivity
import io.github.raghavsatyadev.jobfinder.ui.platform.NotificationPermission
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** [NotificationPermission] on Android (runtime prompt on Android 13+). */
class AndroidNotificationPermission(
  private val context: Context,
  private val activities: CurrentActivity,
) : NotificationPermission {
  private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
  private var launcher: (() -> Unit)? = null

  private val _granted = MutableStateFlow(isGranted())
  override val granted: StateFlow<Boolean> = _granted.asStateFlow()

  private val _permanentlyDenied = MutableStateFlow(isPermanentlyDenied(_granted.value))
  override val permanentlyDenied: StateFlow<Boolean> = _permanentlyDenied.asStateFlow()

  fun attach(launch: () -> Unit) {
    launcher = launch
    refresh()
  }

  fun detach(launch: () -> Unit) {
    if (launcher === launch) launcher = null
  }

  fun onPermissionResult(isGranted: Boolean) {
    prefs.edit().putBoolean(KEY_ASKED, true).apply()
    _granted.value = isGranted || isGranted()
    _permanentlyDenied.value = isPermanentlyDenied(_granted.value)
  }

  override fun refresh() {
    val nowGranted = isGranted()
    _granted.value = nowGranted
    _permanentlyDenied.value = isPermanentlyDenied(nowGranted)
  }

  override fun request() {
    refresh()
    if (_granted.value) return
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
    prefs.edit().putBoolean(KEY_ASKED, true).apply()
    val launch = launcher
    if (launch != null) {
      launch()
    } else {
      openSettings()
    }
  }

  override fun openSettings() {
    val intent =
      Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
    val activity = activities.current
    if (activity != null) {
      activity.startActivity(intent)
    } else {
      context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
  }

  private fun isGranted(): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
      ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED

  private fun isPermanentlyDenied(isGranted: Boolean): Boolean {
    if (isGranted || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false
    if (!prefs.getBoolean(KEY_ASKED, false)) return false
    val activity: Activity = activities.current ?: return false
    return !ActivityCompat.shouldShowRequestPermissionRationale(
      activity,
      Manifest.permission.POST_NOTIFICATIONS,
    )
  }

  private companion object {
    const val PREFS = "notification_permission"
    const val KEY_ASKED = "asked"
  }
}
