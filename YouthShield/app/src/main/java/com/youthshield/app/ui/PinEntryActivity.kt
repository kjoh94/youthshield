package com.youthshield.app.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.youthshield.app.R
import com.youthshield.app.policy.PolicyManager

class PinEntryActivity : AppCompatActivity() {

    private lateinit var pinInput: EditText
    private lateinit var confirmInput: EditText
    private lateinit var submitButton: Button
    private lateinit var titleText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pin_entry)

        pinInput = findViewById(R.id.pin_input)
        confirmInput = findViewById(R.id.pin_confirm_input)
        submitButton = findViewById(R.id.submit_button)
        titleText = findViewById(R.id.title_text)

        if (PolicyManager.isPinSet) {
            titleText.text = "Enter PIN"
            confirmInput.visibility = View.GONE
            submitButton.setOnClickListener { verifyPin() }
        } else {
            titleText.text = "Create PIN"
            confirmInput.visibility = View.VISIBLE
            submitButton.setOnClickListener { createPin() }
        }
    }

    private fun verifyPin() {
        val input = pinInput.text.toString()
        if (PolicyManager.verifyPin(input)) {
            startActivity(Intent(this, SettingsActivity::class.java))
            finish()
        } else {
            Toast.makeText(this, "Incorrect PIN", Toast.LENGTH_SHORT).show()
            pinInput.text.clear()
        }
    }

    private fun createPin() {
        val pin = pinInput.text.toString()
        val confirm = confirmInput.text.toString()
        if (pin.length < 4) {
            Toast.makeText(this, "PIN must be at least 4 digits", Toast.LENGTH_SHORT).show()
            return
        }
        if (pin != confirm) {
            Toast.makeText(this, "PINs do not match", Toast.LENGTH_SHORT).show()
            return
        }
        PolicyManager.pinHash = PolicyManager.hashPin(pin)
        startActivity(Intent(this, SettingsActivity::class.java))
        finish()
    }
}
