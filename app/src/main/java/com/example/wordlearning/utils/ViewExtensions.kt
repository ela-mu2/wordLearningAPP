package com.example.wordlearning.utils

import android.content.Context
import android.os.SystemClock
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.LayoutRes
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.wordlearning.R

/**
 * 防重复点击扩展函数，避免快速连续点击触发多次导航或保存
 */
fun View.setOnSingleClickListener(
    intervalMs: Long = 600L,
    onSingleClick: (View) -> Unit
) {
    var lastClickTime = 0L
    this.setOnClickListener { clickedView ->
        val currentTime = SystemClock.elapsedRealtime()
        if (currentTime - lastClickTime >= intervalMs) {
            lastClickTime = currentTime
            onSingleClick(clickedView)
        }
    }
}

/**
 * 基于 sortDialog 规范的基础 Dialog 显示扩展函数
 * 统一处理布局填充、窗口背景透明（露出 bg_dialog_rounded 16dp 圆角）、视图配置与 show/dismiss 显隐控制
 */
fun Context.showCustomDialog(
    @LayoutRes layoutResId: Int,
    setupView: (dialogView: View, dialog: AlertDialog) -> Unit
): AlertDialog {
    val dialogView = LayoutInflater.from(this).inflate(layoutResId, null)
    val dialog = AlertDialog.Builder(this)
        .setView(dialogView)
        .create()

    // 隐藏系统默认矩形底色，露出 16dp 圆角背景
    dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

    setupView(dialogView, dialog)
    dialog.show()
    return dialog
}

fun Fragment.showCustomDialog(
    @LayoutRes layoutResId: Int,
    setupView: (dialogView: View, dialog: AlertDialog) -> Unit
): AlertDialog? {
    return context?.showCustomDialog(layoutResId, setupView)
}

/**
 * 自定义圆角确认弹窗（基于 sortDialog 基准规范，使用 R.layout.dialog_confirm）
 */
fun Context.showConfirmDialog(
    title: String,
    message: String,
    positiveText: String = "Confirm",
    negativeText: String = "Cancel",
    onConfirm: () -> Unit
): AlertDialog {
    return showCustomDialog(R.layout.dialog_confirm) { dialogView, dialog ->
        dialogView.findViewById<TextView>(R.id.tvDialogTitle).text = title
        dialogView.findViewById<TextView>(R.id.tvDialogMessage).text = message

        dialogView.findViewById<TextView>(R.id.btnNegative).apply {
            text = negativeText
            setOnSingleClickListener {
                dialog.dismiss()
            }
        }

        dialogView.findViewById<Button>(R.id.btnPositive).apply {
            text = positiveText
            setOnSingleClickListener {
                onConfirm()
                dialog.dismiss()
            }
        }
    }
}

fun Fragment.showConfirmDialog(
    title: String,
    message: String,
    positiveText: String = "Confirm",
    negativeText: String = "Cancel",
    onConfirm: () -> Unit
): AlertDialog? {
    return context?.showConfirmDialog(
        title = title,
        message = message,
        positiveText = positiveText,
        negativeText = negativeText,
        onConfirm = onConfirm
    )
}

/**
 * 简化 Toast 提示
 */
fun Context.showToast(message: String, isLong: Boolean = false) {
    val duration = if (isLong) {
        Toast.LENGTH_LONG
    } else {
        Toast.LENGTH_SHORT
    }
    Toast.makeText(this, message, duration).show()
}

fun Fragment.showToast(message: String, isLong: Boolean = false) {
    val safeContext = this.context
    if (safeContext != null) {
        safeContext.showToast(message, isLong)
    }
}
