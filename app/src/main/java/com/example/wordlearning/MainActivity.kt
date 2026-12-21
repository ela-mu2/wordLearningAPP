package com.example.wordlearning
// PJ
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.wordlearning.databinding.ActivityMainBinding

/**
 * 主 Activity 导航容器 [单 Activity 架构]
 * ViewBinding + 沉浸式边到边适配
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 开启全屏沉浸式体验 [EdgeToEdge]
        this.enableEdgeToEdge()

        this.binding = ActivityMainBinding.inflate(this.layoutInflater)
        this.setContentView(this.binding.root)

        // 动态监听系统栏高度，避免被状态栏/导航栏遮挡 [Insets 适配]
        ViewCompat.setOnApplyWindowInsetsListener(this.binding.main) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}
