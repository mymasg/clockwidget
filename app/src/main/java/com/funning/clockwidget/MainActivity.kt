package com.funning.clockwidget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Bundle
import android.widget.Button
import android.widget.TextView

/** 主界面：预览组件，并提供“一键添加到桌面”。 */
class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 预览区复用的是组件布局，农历那一行需要自己填。
        findViewById<TextView>(R.id.lunar_date).text = lunarLine(this)

        val manager = AppWidgetManager.getInstance(this)
        val addButton = findViewById<Button>(R.id.btn_add)
        val hint = findViewById<TextView>(R.id.tv_hint)

        if (manager.isRequestPinAppWidgetSupported) {
            hint.setText(R.string.hint_pin_supported)
            addButton.setOnClickListener {
                manager.requestPinAppWidget(
                    ComponentName(this, ClockWidgetProvider::class.java),
                    null,
                    null,
                )
            }
        } else {
            // 桌面不支持应用内直接添加，只能让用户到桌面的组件列表里手动添加。
            hint.setText(R.string.hint_manual_add)
            addButton.isEnabled = false
        }
    }
}
