package pl.wsei.pam.lab01

import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toolbar.LayoutParams
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    lateinit var mLayout: LinearLayout
    lateinit var mTitle: TextView
    lateinit var mProgress: ProgressBar
    var mBoxes: MutableList<CheckBox> = mutableListOf()
    var mButtons: MutableList<Button> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        mLayout = findViewById(R.id.main)

        // Tytuł na górze ekranu
        mTitle = TextView(this)
        mTitle.text = "Laboratorium 2"
        mTitle.textSize = 24f
        val params = LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        params.setMargins(20, 20, 20, 20)
        mTitle.textAlignment = TextView.TEXT_ALIGNMENT_CENTER
        mTitle.layoutParams = params
        mLayout.addView(mTitle)

        // Pętla tworząca 6 wierszy: [CheckBox + przycisk "Testuj"]
        for (i in 1..6) {
            // Wiersz - poziomy LinearLayout
            val row = LinearLayout(this)
            row.layoutParams = LinearLayout.LayoutParams(
                LayoutParams.WRAP_CONTENT,
                LayoutParams.WRAP_CONTENT
            )
            row.orientation = LinearLayout.HORIZONTAL

            // CheckBox z numerem zadania (wyłączony - reaguje tylko na test)
            val checkBox = CheckBox(this).also {
                it.text = "Zadanie ${i}"
                it.isEnabled = false
            }

            // Przycisk "Testuj" - po kliknięciu uruchamia test dla zadania i
            val button = Button(this).also {
                it.text = "Testuj"
                it.setOnClickListener {
                    // Nie testuj ponownie jeśli już zaliczone (żeby pasek nie szedł powyżej 100%)
                    if (!mBoxes[i - 1].isChecked) {
                        val passed = runTask(i)
                        if (passed) {
                            mBoxes[i - 1].isChecked = true
                            mProgress.progress += 17  // 1/6 z 100 to ok. 17
                        }
                    }
                }
            }

            // Dodajemy checkbox i przycisk do wiersza, wiersz do głównego layoutu
            row.addView(checkBox)
            row.addView(button)
            mLayout.addView(row)

            // Zapamiętujemy referencje, by móc do nich sięgać z innych miejsc
            mBoxes.add(checkBox)
            mButtons.add(button)
        }

        // ProgressBar na dole ekranu (poziomy pasek postępu)
        mProgress = ProgressBar(
            this,
            null,
            androidx.appcompat.R.attr.progressBarStyle,
            androidx.appcompat.R.style.Widget_AppCompat_ProgressBar_Horizontal
        )
        mLayout.addView(mProgress)
    }

    // Uruchamia test dla zadania o numerze i, zwraca true jeśli wszystkie asercje przeszły
    private fun runTask(i: Int): Boolean {
        return when (i) {
            1 -> task11(4, 6) in 0.666665..0.666667 &&
                    task11(7, -6) in -1.1666667..-1.1666665

            2 -> task12(7U, 6U) == "7 + 6 = 13" &&
                    task12(12U, 15U) == "12 + 15 = 27"

            3 -> task13(0.0, 5.4f) && !task13(7.0, 5.4f) &&
                    !task13(-6.0, -1.0f) && task13(6.0, 9.1f) &&
                    !task13(6.0, -1.0f) && task13(1.0, 1.1f)

            4 -> task14(-2, 5) == "-2 + 5 = 3" &&
                    task14(-2, -5) == "-2 - 5 = -7"

            5 -> task15("DOBRY") == 4 &&
                    task15("barDzo dobry") == 5 &&
                    task15("doStateczny") == 3 &&
                    task15("Dopuszczający") == 2 &&
                    task15("NIEDOSTATECZNY") == 1 &&
                    task15("XYZ") == -1

            6 -> task16(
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
                    ) == 7U

            else -> false
        }
    }

    // ===== Funkcje zadań z Lab 1 (te same rozwiązania) =====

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