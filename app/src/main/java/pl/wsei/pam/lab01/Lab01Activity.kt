package pl.wsei.pam.lab01

import android.os.Bundle
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toolbar.LayoutParams
import androidx.appcompat.app.AppCompatActivity

class Lab01Activity : AppCompatActivity() {
    lateinit var mLayout: LinearLayout
    lateinit var mTitle: TextView
    var mBoxes: MutableList<CheckBox> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lab01)
        mLayout = findViewById(R.id.main)

        mTitle = TextView(this)
        mTitle.text = "Laboratorium 1"
        mTitle.textSize = 24f
        val params = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        params.setMargins(20, 20, 20, 20)
        mTitle.textAlignment = TextView.TEXT_ALIGNMENT_CENTER
        mTitle.layoutParams = params
        mLayout.addView(mTitle)

        for (i in 1..6) {
            val checkBox = CheckBox(this)
            checkBox.text = "Zadanie ${i}"
            checkBox.isEnabled = false
            mLayout.addView(checkBox)
            mBoxes.add(checkBox)
        }

        // Automatyczne uruchomienie testów po starcie aktywności
        if (task11(4, 6) in 0.666665..0.666667 &&
            task11(7, -6) in -1.1666667..-1.1666665) {
            mBoxes[0].isChecked = true
        }

        if (task12(7U, 6U) == "7 + 6 = 13" &&
            task12(12U, 15U) == "12 + 15 = 27") {
            mBoxes[1].isChecked = true
        }

        if (task13(0.0, 5.4f) && !task13(7.0, 5.4f) &&
            !task13(-6.0, -1.0f) && task13(6.0, 9.1f) &&
            !task13(6.0, -1.0f) && task13(1.0, 1.1f)) {
            mBoxes[2].isChecked = true
        }

        if (task14(-2, 5) == "-2 + 5 = 3" &&
            task14(-2, -5) == "-2 - 5 = -7") {
            mBoxes[3].isChecked = true
        }

        if (task15("DOBRY") == 4 &&
            task15("barDzo dobry") == 5 &&
            task15("doStateczny") == 3 &&
            task15("Dopuszczający") == 2 &&
            task15("NIEDOSTATECZNY") == 1 &&
            task15("XYZ") == -1) {
            mBoxes[4].isChecked = true
        }

        if (task16(
                mapOf("A" to 2U, "B" to 4U, "C" to 3U),
                mapOf("A" to 1U, "B" to 2U)
            ) == 2U &&
            task16(
                mapOf("A" to 2U, "B" to 4U, "C" to 3U),
                mapOf("F" to 1U, "G" to 2U)
            ) == 0U &&
            task16(
                mapOf("A" to 23U, "B" to 47U, "C" to 30U),
                mapOf("A" to 1U, "B" to 2U, "C" to 4U)
            ) == 7U) {
            mBoxes[5].isChecked = true
        }
    }

    // ===== Funkcje zadań Kotlin =====

    private fun task11(a: Int, b: Int): Double {
        return a.toDouble() / b
    }

    private fun task12(a: UInt, b: UInt): String {
        return "$a + $b = ${a + b}"
    }

    fun task13(a: Double, b: Float): Boolean {
        return a >= 0 && a < b.toDouble()
    }

    fun task14(a: Int, b: Int): String {
        val sign = if (b < 0) "-" else "+"
        val absB = Math.abs(b)
        return "$a $sign $absB = ${a + b}"
    }

    fun task15(degree: String): Int {
        return when (degree.lowercase()) {
            "bardzo dobry" -> 5
            "dobry" -> 4
            "dostateczny" -> 3
            "dopuszczający" -> 2
            "niedostateczny" -> 1
            else -> -1
        }
    }

    fun task16(store: Map<String, UInt>, asset: Map<String, UInt>): UInt {
        var min = UInt.MAX_VALUE
        for ((key, needed) in asset) {
            val available = store[key] ?: 0U
            val howMany = available / needed
            if (howMany < min) {
                min = howMany
            }
        }
        return if (min == UInt.MAX_VALUE) 0U else min
    }
}