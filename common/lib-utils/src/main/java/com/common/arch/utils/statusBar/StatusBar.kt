package com.common.arch.utils.statusBar

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.RelativeLayout
import androidx.annotation.ColorInt
import androidx.annotation.ColorRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

private const val COLOR_TRANSPARENT = 0

//<editor-fold desc="状态栏颜色">
/** 设置状态栏颜色 */
fun Activity.statusBarColor(@ColorInt color: Int) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        window.statusBarColor = color
    }
}

/** 设置状态栏颜色 */
fun Activity.statusBarColorRes(@ColorRes colorRes: Int) = statusBarColor(resources.getColor(colorRes))
//</editor-fold>

// <editor-fold desc="透明状态栏">
/**
 * 使用视图的背景色作为状态栏颜色
 * @param v 提取该View的背景颜色设置为状态栏颜色, 如果该View没有背景颜色则该函数调用无效
 * @param darkMode 是否显示暗色状态栏文字颜色
 */
@JvmOverloads
fun Activity.immersive(v: View, darkMode: Boolean? = null) {
    val background = v.background
    if (background is ColorDrawable) {
        immersive(background.color, darkMode)
    }
}

/**
 * 设置沉浸式状态栏。
 * - 若 color = 透明（默认），则状态栏完全透明，内容延伸到状态栏下方（全屏效果）。
 * - 若 color 为非透明，则状态栏显示指定颜色，内容不延伸到状态栏下（传统效果）。
 *
 * @param color 状态栏颜色，不指定则为透明
 * @param darkMode 是否显示暗色状态栏文字颜色（null 表示不改变）
 */
@JvmOverloads
fun Activity.immersive(@ColorInt color: Int = COLOR_TRANSPARENT, darkMode: Boolean? = null) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
        // 清除可能冲突的透明状态栏标志
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
        // 必须添加此标志才能自定义状态栏颜色
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)

        // 统一启用边缘到边缘（内容延伸到系统栏下），确保状态栏颜色绘制
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = color
    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
        window.addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
        if (color != COLOR_TRANSPARENT) {
            setTranslucentView(window.decorView as ViewGroup, color)
        }
    }
    darkMode?.let { setDarkMode(it) }
}

/**
 * 退出沉浸式状态栏并恢复默认状态栏颜色
 * @param black 是否仅恢复为黑色状态栏+白色文字（不恢复原始颜色）
 */
@JvmOverloads
fun Activity.immersiveExit(black: Boolean = false) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            // 恢复内容不延伸到系统栏下方
            WindowCompat.setDecorFitsSystemWindows(window, true)
            window.clearFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)

            if (black) {
                window.statusBarColor = Color.BLACK
                setDarkMode(false)
            } else {
                val typedArray = obtainStyledAttributes(intArrayOf(android.R.attr.statusBarColor))
                val defaultColor = typedArray.getColor(0, Color.TRANSPARENT)
                typedArray.recycle()
                window.statusBarColor = defaultColor
            }
        }
    }
}

/**
 * 使用颜色资源设置沉浸式状态栏
 */
@JvmOverloads
fun Activity.immersiveRes(@ColorRes color: Int, darkMode: Boolean? = null) =
    immersive(resources.getColor(color), darkMode)
// </editor-fold>

//<editor-fold desc="暗色模式">
/**
 * 开关状态栏暗色模式（文字/图标颜色）
 * @param darkMode true=暗色文字，false=亮色文字
 */
@JvmOverloads
fun Activity.darkMode(darkMode: Boolean = true) = setDarkMode(darkMode)

private fun Activity.setDarkMode(darkMode: Boolean) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        val insetsController = WindowInsetsControllerCompat(window, window.decorView)
        insetsController.isAppearanceLightStatusBars = darkMode
    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
        @Suppress("DEPRECATION")
        var systemUiVisibility = window.decorView.systemUiVisibility
        systemUiVisibility = if (darkMode) {
            systemUiVisibility or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        } else {
            systemUiVisibility and View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
        }
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = systemUiVisibility
    }
}
//</editor-fold>

// <editor-fold desc="间距">
/**
 * 增加View的paddingTop为状态栏高度，防止内容与状态栏重叠
 * @param remove 是否减去已添加的高度
 */
@JvmOverloads
fun View.statusPadding(remove: Boolean = false) {
    if (this is RelativeLayout) {
        throw UnsupportedOperationException("Unsupported set statusPadding for RelativeLayout")
    }
    if (Build.VERSION.SDK_INT >= 19) {
        val statusBarHeight = context.statusBarHeight
        val lp = layoutParams
        if (lp != null && lp.height > 0) {
            lp.height += statusBarHeight
        }
        if (remove) {
            if (paddingTop < statusBarHeight) return
            setPadding(paddingLeft, paddingTop - statusBarHeight, paddingRight, paddingBottom)
        } else {
            if (paddingTop >= statusBarHeight) return
            setPadding(paddingLeft, paddingTop + statusBarHeight, paddingRight, paddingBottom)
        }
    }
}

/**
 * 增加View的marginTop为状态栏高度
 * @param remove 是否减去已添加的高度
 */
@JvmOverloads
fun View.statusMargin(remove: Boolean = false) {
    if (Build.VERSION.SDK_INT >= 19) {
        val statusBarHeight = context.statusBarHeight
        val lp = layoutParams as ViewGroup.MarginLayoutParams
        if (remove) {
            if (lp.topMargin < statusBarHeight) return
            lp.topMargin -= statusBarHeight
            layoutParams = lp
        } else {
            if (lp.topMargin >= statusBarHeight) return
            lp.topMargin += statusBarHeight
            layoutParams = lp
        }
    }
}

/** 用于 API 19 模拟状态栏颜色 */
private fun Context.setTranslucentView(container: ViewGroup, color: Int) {
    if (Build.VERSION.SDK_INT == 19) {
        var simulateStatusBar: View? = container.findViewById(android.R.id.custom)
        if (simulateStatusBar == null && color != 0) {
            simulateStatusBar = View(container.context)
            simulateStatusBar.id = android.R.id.custom
            val lp = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, statusBarHeight)
            container.addView(simulateStatusBar, lp)
        }
        simulateStatusBar?.setBackgroundColor(color)
    }
}
//</editor-fold>

//<editor-fold desc="ActionBar">
fun AppCompatActivity.setActionBarBackground(@ColorInt color: Int) {
    supportActionBar?.setBackgroundDrawable(ColorDrawable(color))
}

fun AppCompatActivity.setActionBarBackgroundRes(@ColorRes color: Int) {
    supportActionBar?.setBackgroundDrawable(ColorDrawable(resources.getColor(color)))
}

fun AppCompatActivity.setActionBarTransparent() {
    supportActionBar?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
}
//</editor-fold>

// <editor-fold desc="辅助">
/**
 * 显示或隐藏导航栏（Android 15+ 可能受限）
 */
@JvmOverloads
fun Activity.setNavigationBar(enabled: Boolean = true) {
    if (Build.VERSION.SDK_INT in 12..18) {
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = if (enabled) View.VISIBLE else View.GONE
    } else if (Build.VERSION.SDK_INT >= 19) {
        @Suppress("DEPRECATION")
        val systemUiVisibility = window.decorView.systemUiVisibility
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = if (enabled) {
            systemUiVisibility and View.SYSTEM_UI_FLAG_HIDE_NAVIGATION and View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        } else {
            systemUiVisibility or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        }
    }
}

/**
 * 全屏模式（隐藏状态栏）
 */
@JvmOverloads
fun Activity.setFullscreen(enabled: Boolean = true) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        if (enabled) {
            controller.hide(WindowInsetsCompat.Type.statusBars())
        } else {
            controller.show(WindowInsetsCompat.Type.statusBars())
        }
    } else {
        @Suppress("DEPRECATION")
        val systemUiVisibility = window.decorView.systemUiVisibility
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = if (enabled) {
            systemUiVisibility or View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        } else {
            systemUiVisibility or View.SYSTEM_UI_FLAG_LAYOUT_STABLE and View.SYSTEM_UI_FLAG_FULLSCREEN.inv()
        }
    }
}

/** 是否存在导航栏 */
val Activity?.isNavigationBar: Boolean
    get() {
        this ?: return false
        val vp = window.decorView as? ViewGroup ?: return false
        for (i in 0 until vp.childCount) {
            val child = vp.getChildAt(i)
            if (child.id != -1 && "navigationBarBackground" == resources.getResourceEntryName(child.id))
                return true
        }
        return false
    }

/** 导航栏高度（若无则为0） */
val Context?.navigationBarHeight: Int
    get() {
        this ?: return 0
        val id = resources.getIdentifier("navigation_bar_height", "dimen", "android")
        return if (id > 0) resources.getDimensionPixelSize(id) else 0
    }

/** 状态栏高度（可靠获取） */
val Context?.statusBarHeight: Int
    get() {
        this ?: return 0
        val id = resources.getIdentifier("status_bar_height", "dimen", "android")
        return if (id > 0) {
            resources.getDimensionPixelSize(id)
        } else {
            (24 * resources.displayMetrics.density).toInt()
        }
    }
// </editor-fold>