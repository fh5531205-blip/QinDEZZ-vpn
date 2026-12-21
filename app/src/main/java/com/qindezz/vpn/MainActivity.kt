package com.qindezz.vpn

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var profileStatus: TextView
    private var selectedProfileName: String? = null
    private val requestCode = 4102

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(13, 13, 18)
        window.navigationBarColor = android.graphics.Color.rgb(13, 13, 18)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 44, 28, 28)
            setBackgroundColor(android.graphics.Color.rgb(13, 13, 18))
        }
        val logo = TextView(this).apply {
            text = "◉  QinDEZZ"
            textSize = 30f
            setTextColor(android.graphics.Color.WHITE)
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "VPN  •  Profile Manager"
            textSize = 14f
            setTextColor(android.graphics.Color.LTGRAY)
            gravity = Gravity.CENTER
        }
        val importButton = Button(this).apply {
            text = "Import .ovpn file"
            setOnClickListener {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "*/*"
                }
                startActivityForResult(intent, requestCode)
            }
        }
        profileStatus = TextView(this).apply {
            text = "No VPN profile selected"
            textSize = 16f
            setTextColor(android.graphics.Color.WHITE)
            setPadding(8, 28, 8, 28)
            gravity = Gravity.CENTER
        }
        val connectButton = Button(this).apply {
            text = "Connect (engine not configured)"
            isEnabled = false
        }
        val note = TextView(this).apply {
            text = "Import your own OpenVPN profile. A valid .ovpn file and working VPN server are required. VPN connection will be enabled after the OpenVPN engine is integrated."
            textSize = 13f
            setTextColor(android.graphics.Color.LTGRAY)
            setPadding(8, 24, 8, 8)
        }
        root.addView(logo)
        root.addView(subtitle)
        root.addView(importButton, matchWrap())
        root.addView(profileStatus)
        root.addView(connectButton, matchWrap())
        root.addView(note)
        setContentView(root)
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    ).apply { topMargin = 28 }

    @Deprecated("Deprecated in Android API, retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == this.requestCode && resultCode == RESULT_OK) {
            data?.data?.let { readProfile(it) }
        }
    }

    private fun readProfile(uri: Uri) {
        try {
            val text = contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                ?: throw IllegalStateException("Could not read file")
            if (text.length > 1_000_000) throw IllegalArgumentException("Profile file is too large")
            val hasRemote = Regex("(?m)^\\s*remote\\s+\\S+\\s+\\d+").containsMatchIn(text)
            val hasProto = Regex("(?m)^\\s*proto\\s+\\S+").containsMatchIn(text)
            if (!hasRemote || !hasProto) {
                Toast.makeText(this, "This does not look like a complete OpenVPN profile.", Toast.LENGTH_LONG).show()
                return
            }
            selectedProfileName = uri.lastPathSegment?.substringAfterLast('/') ?: "VPN profile"
            profileStatus.text = "Imported: $selectedProfileName\nProfile format looks valid."
            Toast.makeText(this, "Profile imported successfully", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Import failed: ${e.message ?: "unknown error"}", Toast.LENGTH_LONG).show()
        }
    }
}
