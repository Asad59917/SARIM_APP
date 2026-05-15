package com.example.moodweatherapp


import android.app.Dialog
import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.moodweatherapp.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HomeFragment : Fragment() {

    private lateinit var etMoodInput: EditText
    private lateinit var btnGenerate: Button
    private lateinit var btnHomeInfo: Button
    private lateinit var layoutWeatherResult: LinearLayout
    private lateinit var tvGreeting: TextView
    private lateinit var tvDate: TextView
    private lateinit var tvDailyTip: TextView
    private lateinit var tvStreak: TextView
    private lateinit var tvTotalEntries: TextView
    private lateinit var tvWeatherEmoji: TextView
    private lateinit var tvWeatherTitle: TextView
    private lateinit var tvWeatherTemp: TextView
    private lateinit var tvWeatherDesc: TextView
    private lateinit var tvWeatherAdvice: TextView

    private lateinit var pillHappy: Button
    private lateinit var pillCalm: Button
    private lateinit var pillSad: Button
    private lateinit var pillAnxious: Button
    private lateinit var pillAngry: Button
    private lateinit var pillTired: Button

    private lateinit var prefs: SharedPreferences
    private lateinit var historyPrefs: SharedPreferences

    private val dailyTips = arrayOf(
        "Take a deep breath. You've got this.",
        "Your feelings are valid — all of them.",
        "Progress isn't always visible, but it's happening.",
        "Be as kind to yourself as you are to others.",
        "Rest is productive. Rest is necessary.",
        "Small steps still move you forward.",
        "It's okay to not be okay today.",
        "Drink water. Stretch. Look out a window.",
        "You don't have to earn rest.",
        "Feelings are weather — they pass.",
        "Pause. Breathe. Continue.",
        "Today is a new forecast."
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val root = inflater.inflate(R.layout.fragment_home, container, false)

        prefs = requireActivity().getSharedPreferences("MoodWeatherPrefs", Context.MODE_PRIVATE)
        historyPrefs = requireActivity().getSharedPreferences("MoodHistory", Context.MODE_PRIVATE)

        etMoodInput = root.findViewById(R.id.etMoodInput)
        btnGenerate = root.findViewById(R.id.btnGenerate)
        btnHomeInfo = root.findViewById(R.id.btnHomeInfo)
        layoutWeatherResult = root.findViewById(R.id.layoutWeatherResult)
        tvGreeting = root.findViewById(R.id.tvGreeting)
        tvDate = root.findViewById(R.id.tvDate)
        tvDailyTip = root.findViewById(R.id.tvDailyTip)
        tvStreak = root.findViewById(R.id.tvStreak)
        tvTotalEntries = root.findViewById(R.id.tvTotalEntries)
        tvWeatherEmoji = root.findViewById(R.id.tvWeatherEmoji)
        tvWeatherTitle = root.findViewById(R.id.tvWeatherTitle)
        tvWeatherTemp = root.findViewById(R.id.tvWeatherTemp)
        tvWeatherDesc = root.findViewById(R.id.tvWeatherDesc)
        tvWeatherAdvice = root.findViewById(R.id.tvWeatherAdvice)

        pillHappy = root.findViewById(R.id.pillHappy)
        pillCalm = root.findViewById(R.id.pillCalm)
        pillSad = root.findViewById(R.id.pillSad)
        pillAnxious = root.findViewById(R.id.pillAnxious)
        pillAngry = root.findViewById(R.id.pillAngry)
        pillTired = root.findViewById(R.id.pillTired)

        val name = prefs.getString("username", "") ?: ""
        val hour = SimpleDateFormat("HH", Locale.getDefault()).format(Date()).toInt()
        val timeGreet = when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
        val emoji = when {
            hour < 12 -> "☀️"
            hour < 17 -> "🌤️"
            else -> "🌙"
        }
        tvGreeting.text = if (name.isEmpty()) "$timeGreet! $emoji" else "$timeGreet, $name! $emoji"

        tvDate.text = SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date())

        val dayOfYear = SimpleDateFormat("D", Locale.getDefault()).format(Date()).toInt()
        tvDailyTip.text = dailyTips[dayOfYear % dailyTips.size]

        updateStats()

        pillHappy.setOnClickListener { etMoodInput.setText("happy") }
        pillCalm.setOnClickListener { etMoodInput.setText("calm") }
        pillSad.setOnClickListener { etMoodInput.setText("sad") }
        pillAnxious.setOnClickListener { etMoodInput.setText("anxious") }
        pillAngry.setOnClickListener { etMoodInput.setText("angry") }
        pillTired.setOnClickListener { etMoodInput.setText("tired") }

        btnGenerate.setOnClickListener { generateForecast() }
        btnHomeInfo.setOnClickListener { showInfoDialog() }

        return root
    }

    override fun onResume() {
        super.onResume()
        updateStats()
    }

    private fun updateStats() {
        val total = historyPrefs.getInt("count", 0)
        tvTotalEntries.text = total.toString()
        tvStreak.text = calculateStreak().toString()
    }

    private fun calculateStreak(): Int {
        val count = historyPrefs.getInt("count", 0)
        if (count == 0) return 0

        val today = SimpleDateFormat("MMM dd", Locale.getDefault()).format(Date())
        val lastDate = historyPrefs.getString("entry_${count - 1}_date", "") ?: ""

        return if (lastDate.startsWith(today)) {
            historyPrefs.getInt("streak", 1)
        } else {
            historyPrefs.getInt("streak", 0)
        }
    }

    private fun generateForecast() {
        val input = etMoodInput.text.toString().lowercase().trim()
        if (input.isEmpty()) {
            etMoodInput.error = "Tell me how you feel first!"
            return
        }

        val emoji: String
        val title: String
        val temp: String
        val desc: String
        val advice: String

        when {
            containsAny(input, "happy", "joy", "great", "amazing", "wonderful", "excited", "love") -> {
                emoji = "☀️🌈"
                title = "Radiant Sunshine"
                temp = "28°E (Emotional)"
                desc = "Bright skies with warm emotional rays. Perfect conditions for connection and creativity."
                advice = "💡 Share your sunshine with someone today — good energy is contagious."
            }
            containsAny(input, "chill", "calm", "peaceful", "relax", "okay", "fine", "good") -> {
                emoji = "🌤️💨"
                title = "Partly Cloudy, Light Breeze"
                temp = "21°E (Emotional)"
                desc = "Comfortable conditions. A light emotional breeze — nothing too intense."
                advice = "💡 A great time for quiet reflection or a solo walk."
            }
            containsAny(input, "sad", "down", "low", "unhappy", "miss", "alone", "lonely") -> {
                emoji = "🌧️💧"
                title = "Light Rain, Overcast"
                temp = "12°E (Emotional)"
                desc = "Steady drizzle inside. These emotional rains are necessary — they help things grow."
                advice = "💡 Be kind to yourself today. Rest, hydrate, call someone you trust."
            }
            containsAny(input, "anxious", "nervous", "worried", "stress", "overthink", "panic") -> {
                emoji = "⛈️🌀"
                title = "Thunderstorm Warning"
                temp = "15°E (Emotional)"
                desc = "Strong gusts and electrical activity. Your nervous system is working overtime."
                advice = "💡 Try 4-7-8 breathing: inhale 4 counts, hold 7, exhale 8. Repeat 3 times."
            }
            containsAny(input, "angry", "mad", "furious", "rage", "annoyed", "frustrated") -> {
                emoji = "🌋🔥"
                title = "Volcanic Activity Detected"
                temp = "38°E (Emotional)"
                desc = "High-pressure zone. Emotional heat is rising from the surface."
                advice = "💡 Write it out before you speak it out. Let the lava cool before you move."
            }
            containsAny(input, "tired", "exhausted", "sleepy", "drained", "empty") -> {
                emoji = "🌫️😶‍🌫️"
                title = "Dense Fog, Low Visibility"
                temp = "10°E (Emotional)"
                desc = "Heavy fog blankets everything. Moving slowly is perfectly acceptable today."
                advice = "💡 Rest without guilt. Even resting is productive when your body needs it."
            }
            containsAny(input, "hopeful", "better", "healing", "trying", "getting there") -> {
                emoji = "🌥️🌱"
                title = "Clearing Skies"
                temp = "18°E (Emotional)"
                desc = "Clouds are parting. Small breaks of light are appearing on the horizon."
                advice = "💡 Keep going. Progress isn't always visible — but it's happening."
            }
            containsAny(input, "bored", "meh", "nothing", "blank", "numb") -> {
                emoji = "🌑🌬️"
                title = "Grey and Still"
                temp = "14°E (Emotional)"
                desc = "Flat, uneventful atmospheric pressure. A quiet day inside the emotional landscape."
                advice = "💡 Boredom is often creativity waiting for an invitation. Try something small and new."
            }
            else -> {
                emoji = "🌈☁️"
                title = "Mixed Conditions"
                temp = "17°E (Emotional)"
                desc = "A complex emotional atmosphere — multiple systems converging. That's very human."
                advice = "💡 Mixed feelings are valid. You don't have to pick just one emotion today."
            }
        }

        tvWeatherEmoji.text = emoji
        tvWeatherTitle.text = title
        tvWeatherTemp.text = temp
        tvWeatherDesc.text = desc
        tvWeatherAdvice.text = advice

        val date = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date())
        val count = historyPrefs.getInt("count", 0)
        historyPrefs.edit()
            .putString("entry_${count}_date", date)
            .putString("entry_${count}_mood", etMoodInput.text.toString())
            .putString("entry_${count}_emoji", emoji)
            .putString("entry_${count}_title", title)
            .putInt("count", count + 1)
            .putInt("streak", historyPrefs.getInt("streak", 0) + 1)
            .apply()

        updateStats()

        layoutWeatherResult.visibility = View.VISIBLE
        layoutWeatherResult.startAnimation(AnimationUtils.loadAnimation(context, android.R.anim.fade_in))
    }

    private fun containsAny(input: String, vararg keywords: String): Boolean {
        return keywords.any { input.contains(it) }
    }

    private fun showInfoDialog() {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_info_weather)

        dialog.window?.apply {
            setBackgroundDrawableResource(android.R.color.transparent)
            setLayout(
                (resources.displayMetrics.widthPixels * 0.9).toInt(),
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val btnClose: Button = dialog.findViewById(R.id.btnCloseInfo)
        btnClose.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }
}