package com.youthshield.app.ui

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.switchmaterial.SwitchMaterial
import com.youthshield.app.R
import com.youthshield.app.policy.PolicyManager
import com.youthshield.app.service.KeepAliveService
import com.youthshield.app.util.LauncherUtil
import com.youthshield.app.util.ServiceUtil

class SettingsActivity : AppCompatActivity() {

    private lateinit var accessibilityStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val blockingSwitch = findViewById<SwitchMaterial>(R.id.blocking_switch)
        val hideIconSwitch = findViewById<SwitchMaterial>(R.id.hide_icon_switch)
        accessibilityStatus = findViewById(R.id.accessibility_status)
        val openAccessibilityButton = findViewById<Button>(R.id.open_accessibility_button)
        val startServiceButton = findViewById<Button>(R.id.start_service_button)

        blockingSwitch.isChecked = PolicyManager.isBlockingEnabled
        hideIconSwitch.isChecked = PolicyManager.isIconHidden

        blockingSwitch.setOnCheckedChangeListener { _, isChecked ->
            PolicyManager.isBlockingEnabled = isChecked
        }

        hideIconSwitch.setOnCheckedChangeListener { _, isChecked ->
            PolicyManager.isIconHidden = isChecked
            LauncherUtil.setIconVisible(this, !isChecked)
        }

        openAccessibilityButton.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        startServiceButton.setOnClickListener {
            val intent = Intent(this, KeepAliveService::class.java)
            startForegroundService(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        val isEnabled = ServiceUtil.isAccessibilityServiceEnabled(
            this,
            "com.youthshield.app/.service.AppBlockerAccessibilityService"
        )
        accessibilityStatus.text = if (isEnabled) {
            "Accessibility Service: ENABLED"
        } else {
            "Accessibility Service: DISABLED"
        }
    }
}
