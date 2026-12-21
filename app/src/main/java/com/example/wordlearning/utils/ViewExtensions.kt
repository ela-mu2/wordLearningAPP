package com.example.wordlearning.utils
// PJ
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
 * 全局 UI 扩展函数集 [开闭原则]
 * 防连击 + 自定义透明背景圆角 Dialog 封装
 */

// 计算点击时间间隔防连击 [防连击]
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

// 统一弹窗配置，去除原生矩形底色透出 16dp 圆角 [Dialog 封装]
fun Context.showCustomDialog(
    @LayoutRes layoutResId: Int,
    setupView: (dialogView: View, dialog: AlertDialog) -> Unit
): AlertDialog {
    val dialogView = LayoutInflater.from(this).inflate(layoutResId, null)
    val dialog = AlertDialog.Builder(this)
        .setView(dialogView)
        .create()

    // 设为透明底色，露出 custom shape 圆角 [圆角透明背景]
    dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

    // 回调配置 View [高阶函数回调]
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

// 通用确认弹窗封装 [复用 ConfirmDialog]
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

// 简化 Toast 弹出扩展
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
