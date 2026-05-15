package com.example.moodweatherapp

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.appcompat.widget.SwitchCompat
import androidx.fragment.app.Fragment
import com.example.moodweatherapp.R

class NotificationsFragment : Fragment() {

    private lateinit var etUsername: EditText
    private lateinit var rgTheme: RadioGroup
    private lateinit var rbBlue: RadioButton
    private lateinit var rbPurple: RadioButton
    private lateinit var rbGreen: RadioButton
    private lateinit var switchNotifications: SwitchCompat
    private lateinit var btnSaveSettings: Button
    private lateinit var tvSavedConfirm: TextView

    private lateinit var prefs: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val root = inflater.inflate(R.layout.fragment_settings, container, false)

        prefs = requireActivity().getSharedPreferences("MoodWeatherPrefs", Context.MODE_PRIVATE)

        etUsername = root.findViewById(R.id.etUsername)
        rgTheme = root.findViewById(R.id.rgTheme)
        rbBlue = root.findViewById(R.id.rbBlue)
        rbPurple = root.findViewById(R.id.rbPurple)
        rbGreen = root.findViewById(R.id.rbGreen)
        switchNotifications = root.findViewById(R.id.switchNotifications)
        btnSaveSettings = root.findViewById(R.id.btnSaveSettings)
        tvSavedConfirm = root.findViewById(R.id.tvSavedConfirm)

        etUsername.setText(prefs.getString("username", ""))
        switchNotifications.isChecked = prefs.getBoolean("notifications", false)

        when (prefs.getString("theme", "blue")) {
            "purple" -> rbPurple.isChecked = true
            "green" -> rbGreen.isChecked = true
            else -> rbBlue.isChecked = true
        }

        btnSaveSettings.setOnClickListener { saveSettings() }

        return root
    }

    private fun saveSettings() {
        val username = etUsername.text.toString().trim()
        val notifications = switchNotifications.isChecked

        val theme = when (rgTheme.checkedRadioButtonId) {
            R.id.rbPurple -> "purple"
            R.id.rbGreen -> "green"
            else -> "blue"
        }

        prefs.edit()
            .putString("username", username)
            .putBoolean("notifications", notifications)
            .putString("theme", theme)
            .apply()

        tvSavedConfirm.visibility = View.VISIBLE
        tvSavedConfirm.postDelayed({ tvSavedConfirm.visibility = View.GONE }, 3000)
    }
}