package com.jarvis.agent

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Self-hosted update check: GET https://momoverse.cv/apps/jarvis/latest.json once a day on launch.
 * Expected JSON: {"versionCode":2,"versionName":"1.0.1","apkUrl":"https://...","notes":"..."}
 * Shows a dismissible dialog only when the remote versionCode is newer.
 * All failures are silent — an update check must never break launch.
 */
object UpdateChecker {
    private const val MANIFEST_URL = "https://momoverse.cv/apps/jarvis/latest.json"
    private const val PREFS = "update_check"
    private const val KEY_LAST_CHECK = "last_check_ms"
    private const val DAY_MS = 24L * 60 * 60 * 1000

    fun check(activity: Activity) {
        val prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        if (now - prefs.getLong(KEY_LAST_CHECK, 0L) < DAY_MS) return
        prefs.edit().putLong(KEY_LAST_CHECK, now).apply()
        Thread {
            try {
                val conn = URL(MANIFEST_URL).openConnection() as HttpURLConnection
                conn.connectTimeout = 8000
                conn.readTimeout = 8000
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                val remoteCode = json.optInt("versionCode", 0)
                val info = activity.packageManager.getPackageInfo(activity.packageName, 0)
                @Suppress("DEPRECATION")
                val localCode = if (Build.VERSION.SDK_INT >= 28) info.longVersionCode
                    else info.versionCode.toLong()
                if (remoteCode > localCode) {
                    val name = json.optString("versionName", "")
                    val apkUrl = json.optString("apkUrl", "")
                    val notes = json.optString("notes", "")
                    activity.runOnUiThread {
                        if (!activity.isFinishing && !activity.isDestroyed) {
                            AlertDialog.Builder(activity)
                                .setTitle("Update available" + if (name.isNotEmpty()) " — v$name" else "")
                                .setMessage(notes.ifEmpty { "A new version is ready to download." })
                                .setPositiveButton("Download") { _, _ ->
                                    if (apkUrl.isNotEmpty()) {
                                        activity.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse(apkUrl))
                                        )
                                    }
                                }
                                .setNegativeButton("Later", null)
                                .show()
                        }
                    }
                }
            } catch (_: Throwable) {
                // Silent: offline, bad JSON, or host down — try again tomorrow.
            }
        }.start()
    }
}
