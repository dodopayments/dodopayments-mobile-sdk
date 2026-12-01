package com.dodopayments.checkout

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle

/**
 * Catches the browser's navigation to the merchant `return_url` scheme and
 * forwards it to [BrowserCheckoutHostActivity], then finishes itself so it
 * never lingers in the back stack.
 *
 * The library's own manifest already declares this activity's intent-filter,
 * using `${dodoCallbackScheme}` as the scheme. Set that placeholder in your
 * own app's `build.gradle`:
 *
 * ```kotlin
 * android {
 *     defaultConfig {
 *         manifestPlaceholders["dodoCallbackScheme"] = "myapp"
 *     }
 * }
 * ```
 *
 * That one Gradle property is the entire merchant setup cost — no manifest
 * XML to hand-copy. `myapp` here must match the scheme used in
 * `CheckoutParams.returnUrl` (e.g. `myapp://checkout/return`). If it's ever
 * left unset, the build fails immediately with an unresolved-placeholder
 * error rather than silently failing at checkout time; if it's set but
 * doesn't match `returnUrl`'s scheme, [DodoCheckout.start] throws a clear
 * `PLATFORM_ERROR` before presenting anything (see `RedirectResolution`).
 */
internal class BrowserRedirectActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val redirectUri = intent?.data?.toString()
        if (redirectUri == null) {
            finish()
            return
        }
        val forward = BrowserCheckoutHostActivity.redirectIntent(this, redirectUri)
        if (forwardIntoHostTask(forward)) {
            // This activity was started as the root of its own throwaway task
            // (see forwardIntoHostTask), so drop that task too rather than
            // leaving an empty entry in Recents.
            finishAndRemoveTask()
        } else {
            startActivity(forward)
            finish()
        }
    }

    /**
     * Delivers [forward] into the task that holds the live
     * [BrowserCheckoutHostActivity], when that isn't this activity's own task.
     *
     * Chrome starts the redirect with `FLAG_ACTIVITY_NEW_TASK`. Android only
     * reuses an existing task for that when the affinities match, and an
     * empty `android:taskAffinity` (the `flutter create` default for
     * `MainActivity`) never matches anything. So this activity becomes the
     * root of a new task, and a plain `startActivity(CLEAR_TOP | SINGLE_TOP)`
     * from here only searches that new task, misses the host, and creates a
     * fresh one with no checkout parameters. Starting the intent through the
     * host's own [ActivityManager.AppTask] makes `CLEAR_TOP` find the real
     * host (and clear the Custom Tab above it), so the result is delivered
     * via `onNewIntent` regardless of the app's affinity setup.
     *
     * Returns false when there's nothing to redirect into (no live host, e.g.
     * after process death, or the host is already in this task), so the
     * caller falls back to a plain `startActivity`.
     */
    private fun forwardIntoHostTask(forward: Intent): Boolean {
        val hostTaskId = CheckoutCoordinator.hostTaskId ?: return false
        if (hostTaskId == taskId) return false
        return try {
            val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
                ?: return false
            val hostTask = activityManager.appTasks.firstOrNull { task ->
                runCatching { task.taskInfo.idCompat() }.getOrNull() == hostTaskId
            } ?: return false
            hostTask.moveToFront()
            hostTask.startActivity(this, forward, null)
            true
        } catch (t: RuntimeException) {
            // AppTask calls throw IllegalArgumentException if the task
            // disappears mid-lookup; fall back to the plain path.
            false
        }
    }

    private fun ActivityManager.RecentTaskInfo.idCompat(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            taskId
        } else {
            @Suppress("DEPRECATION")
            persistentId
        }
}
