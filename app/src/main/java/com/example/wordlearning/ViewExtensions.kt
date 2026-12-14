package com.example.wordlearning

import android.content.Context
import android.os.SystemClock
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder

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
 * 通用 Material 确认弹窗（供详情页删除单词、标记完成等操作复用）
 */
fun Context.showConfirmDialog(
    title: String,
    message: String,
    positiveText: String = "Confirm",
    negativeText: String = "Cancel",
    onConfirm: () -> Unit
) {
    MaterialAlertDialogBuilder(this)
        .setTitle(title)
        .setMessage(message)
        .setNegativeButton(negativeText) { dialog, _ ->
            dialog.dismiss()
        }
        .setPositiveButton(positiveText) { dialog, _ ->
            onConfirm()
            dialog.dismiss()
        }
        .show()
}

fun Fragment.showConfirmDialog(
    title: String,
    message: String,
    positiveText: String = "Confirm",
    negativeText: String = "Cancel",
    onConfirm: () -> Unit
) {
    val safeContext = this.context
    if (safeContext != null) {
        safeContext.showConfirmDialog(
            title = title,
            message = message,
            positiveText = positiveText,
            negativeText = negativeText,
            onConfirm = onConfirm
        )
    }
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