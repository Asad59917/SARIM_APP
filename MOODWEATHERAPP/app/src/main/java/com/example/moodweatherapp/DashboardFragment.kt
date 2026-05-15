package com.example.moodweatherapp

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.moodweatherapp.R
import kotlin.math.min

class DashboardFragment : Fragment() {

    private lateinit var layoutHistory: LinearLayout

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val root = inflater.inflate(R.layout.fragment_forecast, container, false)
        layoutHistory = root.findViewById(R.id.layoutHistory)
        return root
    }

    override fun onResume() {
        super.onResume()
        loadHistory()
    }

    private fun loadHistory() {
        layoutHistory.removeAllViews()
        val historyPrefs = requireActivity().getSharedPreferences("MoodHistory", Context.MODE_PRIVATE)
        val count = historyPrefs.getInt("count", 0)

        if (count == 0) {
            val empty = TextView(context).apply {
                text = "No mood entries yet.\nGo to Home and generate your first forecast! ☁️"
                setTextColor(Color.parseColor("#6B7280"))
                textSize = 16f
                gravity = Gravity.CENTER
                setPadding(0, 80, 0, 0)
            }
            layoutHistory.addView(empty)
            return
        }

        for (i in count - 1 downTo 0) {
            val date = historyPrefs.getString("entry_${i}_date", "") ?: ""
            val mood = historyPrefs.getString("entry_${i}_mood", "") ?: ""
            val emoji = historyPrefs.getString("entry_${i}_emoji", "🌤️") ?: "🌤️"
            val title = historyPrefs.getString("entry_${i}_title", "") ?: ""

            val item = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                setBackgroundResource(R.drawable.history_item_bg)
                setPadding(dpToPx(16), dpToPx(14), dpToPx(16), dpToPx(14))
                gravity = Gravity.CENTER_VERTICAL
            }

            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(0, 0, 0, dpToPx(10))
            item.layoutParams = params

            val emojiView = TextView(context).apply {
                text = emoji.substring(0, min(2, emoji.length))
                textSize = 32f
                setPadding(0, 0, dpToPx(14), 0)
            }

            val textCol = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }

            val titleView = TextView(context).apply {
                text = title
                setTextColor(Color.parseColor("#1F2937"))
                textSize = 15f
            }

            val moodView = TextView(context).apply {
                text = "\"$mood\""
                setTextColor(Color.parseColor("#6B7280"))
                textSize = 12f
            }

            val dateView = TextView(context).apply {
                text = date
                setTextColor(Color.parseColor("#9CA3AF"))
                textSize = 11f
            }

            textCol.addView(titleView)
            textCol.addView(moodView)
            textCol.addView(dateView)

            item.addView(emojiView)
            item.addView(textCol)
            layoutHistory.addView(item)
        }
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }
}