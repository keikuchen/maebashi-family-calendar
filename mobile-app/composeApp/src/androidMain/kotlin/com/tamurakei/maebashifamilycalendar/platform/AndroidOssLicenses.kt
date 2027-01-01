package com.tamurakei.maebashifamilycalendar.platform

import android.app.Activity
import android.app.Application
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ListView
import android.widget.ScrollView
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.oss.licenses.OssLicensesActivity
import com.google.android.gms.oss.licenses.OssLicensesMenuActivity

internal fun ossLicensesHeaderSurfaceColor(isDark: Boolean): Int =
    if (isDark) 0xFF1B211E.toInt() else 0xFFFFFFFF.toInt()

private object OssLicensesEdgeToEdgeInstaller {
    private const val STATUS_BAR_BACKDROP_TAG = "oss_licenses_status_bar_backdrop"
    private var registered = false

    fun ensureRegistered(application: Application) {
        if (registered) return
        registered = true

        application.registerActivityLifecycleCallbacks(
            object : Application.ActivityLifecycleCallbacks {
                override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
                    if (activity !is OssLicensesMenuActivity && activity !is OssLicensesActivity) {
                        return
                    }
                    configureEdgeToEdge(activity)
                }

                override fun onActivityStarted(activity: Activity) {
                    if (activity !is OssLicensesMenuActivity && activity !is OssLicensesActivity) {
                        return
                    }
                    ViewCompat.requestApplyInsets(activity.window.decorView)
                }

                override fun onActivityResumed(activity: Activity) = Unit
                override fun onActivityPaused(activity: Activity) = Unit
                override fun onActivityStopped(activity: Activity) = Unit
                override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
                override fun onActivityDestroyed(activity: Activity) = Unit
            }
        )
    }

    private fun configureEdgeToEdge(activity: Activity) {
        val window = activity.window
        val isDark = AndroidAppThemeBridge.isDarkTheme
        val barStyle = if (isDark) {
            SystemBarStyle.dark(Color.TRANSPARENT)
        } else {
            SystemBarStyle.light(
                scrim = Color.TRANSPARENT,
                darkScrim = Color.TRANSPARENT,
            )
        }
        if (activity is ComponentActivity) {
            activity.enableEdgeToEdge(
                statusBarStyle = barStyle,
                navigationBarStyle = barStyle,
            )
        }
        applySystemBarsForTheme(window, window.decorView, isDark = isDark)

        window.decorView.post {
            applySystemBarsForTheme(window, window.decorView, isDark = isDark)
            (activity as? AppCompatActivity)?.supportActionBar?.elevation = 0f

            val headerColor = ossLicensesHeaderSurfaceColor(isDark)
            val contentRoot = activity.findViewById<ViewGroup>(android.R.id.content) ?: return@post
            val actionBarContainer = activity.findViewById<View>(androidx.appcompat.R.id.action_bar_container)
            actionBarContainer?.setBackgroundColor(headerColor)
            val decorGroup = window.decorView as? ViewGroup
            val statusBarBackdrop = decorGroup?.let { ensureStatusBarBackdrop(activity, it, headerColor) }
            val fallbackActionBarHeight = resolveActionBarHeightPx(activity)

            var latestLeft = 0
            var latestTop = 0
            var latestRight = 0
            var latestBottom = 0

            fun applyContentInsets() {
                actionBarContainer?.setBackgroundColor(headerColor)
                // ステータスバー背面へ ActionBar と完全同一色の背景を敷き、ライト／ダーク双方で
                // ステータスバーとタイトルバーの境目が出ないようにする
                val actionBarTop = actionBarContainer?.top ?: 0
                val backdropHeight = if (actionBarTop > 0) actionBarTop else latestTop
                statusBarBackdrop?.let { backdrop ->
                    backdrop.setBackgroundColor(headerColor)
                    val lp = backdrop.layoutParams
                    if (lp != null && lp.height != backdropHeight) {
                        lp.height = backdropHeight
                        backdrop.layoutParams = lp
                    }
                    backdrop.visibility = if (backdropHeight > 0) View.VISIBLE else View.GONE
                }

                // ActionBarOverlayLayout 内で ActionBarContainer はステータスバー直下に配置されるため、
                // コンテンツ領域の top パディングを ActionBar の実測下端に揃える
                val measuredBarBottom = actionBarContainer?.bottom ?: 0
                val targetTopPadding = if (measuredBarBottom > 0) {
                    measuredBarBottom
                } else {
                    latestTop + fallbackActionBarHeight
                }

                val scrollable = findScrollableChild(contentRoot)
                if (scrollable != null) {
                    contentRoot.setPadding(latestLeft, targetTopPadding, latestRight, 0)
                    if (scrollable is ViewGroup) {
                        scrollable.clipToPadding = false
                    }
                    scrollable.setPadding(
                        scrollable.paddingLeft,
                        scrollable.paddingTop,
                        scrollable.paddingRight,
                        latestBottom,
                    )
                } else {
                    contentRoot.setPadding(latestLeft, targetTopPadding, latestRight, latestBottom)
                }
            }

            ViewCompat.setOnApplyWindowInsetsListener(window.decorView) { view, windowInsets ->
                val bars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
                )
                latestLeft = bars.left
                latestTop = bars.top
                latestRight = bars.right
                latestBottom = bars.bottom
                applyContentInsets()
                ViewCompat.onApplyWindowInsets(view, windowInsets)
            }

            actionBarContainer?.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
                applyContentInsets()
            }

            // OssLicensesMenuActivity がローディング後に ListView へ非同期差し替えする際にも追従する
            contentRoot.setOnHierarchyChangeListener(
                object : ViewGroup.OnHierarchyChangeListener {
                    override fun onChildViewAdded(parent: View?, child: View?) {
                        contentRoot.post { applyContentInsets() }
                    }

                    override fun onChildViewRemoved(parent: View?, child: View?) = Unit
                }
            )

            ViewCompat.requestApplyInsets(window.decorView)
        }
    }

    private fun ensureStatusBarBackdrop(
        activity: Activity,
        decorGroup: ViewGroup,
        headerColor: Int,
    ): View {
        val existing = decorGroup.findViewWithTag<View>(STATUS_BAR_BACKDROP_TAG)
        if (existing != null) {
            existing.setBackgroundColor(headerColor)
            return existing
        }
        return View(activity).apply {
            tag = STATUS_BAR_BACKDROP_TAG
            setBackgroundColor(headerColor)
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                Gravity.TOP,
            )
            decorGroup.addView(this)
        }
    }

    private fun resolveActionBarHeightPx(activity: Activity): Int {
        val typedValue = TypedValue()
        val resolved = activity.theme.resolveAttribute(androidx.appcompat.R.attr.actionBarSize, typedValue, true)
        return if (resolved) {
            TypedValue.complexToDimensionPixelSize(typedValue.data, activity.resources.displayMetrics)
        } else {
            (56 * activity.resources.displayMetrics.density).toInt()
        }
    }

    private fun findScrollableChild(root: ViewGroup): View? {
        for (index in 0 until root.childCount) {
            val child = root.getChildAt(index)
            if (child is ListView || child is ScrollView) {
                return child
            }
            if (child is ViewGroup) {
                val found = findScrollableChild(child)
                if (found != null) return found
            }
        }
        return null
    }
}

@Composable
actual fun rememberOpenOssLicensesAction(): () -> Unit {
    val context = LocalContext.current
    return remember(context) {
        {
            AndroidAppThemeBridge.applyAppCompatNightMode(AndroidAppThemeBridge.themeMode)
            (context.applicationContext as? Application)?.let { app ->
                OssLicensesEdgeToEdgeInstaller.ensureRegistered(app)
            }
            OssLicensesMenuActivity.setActivityTitle("オープンソースライセンス")
            val intent = Intent(context, OssLicensesMenuActivity::class.java)
            context.startActivity(intent)
        }
    }
}
