package pl.wsei.pam.lab03

import android.animation.Animator
import android.animation.Animator.AnimatorListener
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.media.MediaPlayer
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.animation.DecelerateInterpolator
import android.widget.GridLayout
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import pl.wsei.pam.lab01.R
import java.util.Random

class Lab03Activity : AppCompatActivity() {
    private lateinit var mBoard: GridLayout
    private lateinit var mBoardModel: MemoryBoardView
    private var cols: Int = 4
    private var rows: Int = 4

    private lateinit var completionPlayer: MediaPlayer
    private lateinit var negativePlayer: MediaPlayer

    // Pole decydujące czy dźwięk jest włączony (sterowane menu)
    private var isSound: Boolean = true

    // Flaga blokująca klikanie nowych kart w trakcie animacji niedopasowanej pary
    private var isBoardLocked: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lab03)

        val size = intent.getIntArrayExtra("size") ?: intArrayOf(4, 4)
        rows = size[0]
        cols = size[1]

        mBoard = findViewById(R.id.board_grid)
        mBoard.columnCount = cols
        mBoard.rowCount = rows

        mBoardModel = MemoryBoardView(mBoard, cols, rows)

        if (savedInstanceState != null) {
            val savedState = savedInstanceState.getIntArray("boardState")
            if (savedState != null) {
                mBoardModel.setState(savedState)
            }
        }

        mBoardModel.setOnGameChangeListener { e ->
            when (e.state) {
                GameStates.Matching -> {
                    e.tiles.forEach { it.revealed = true }
                }
                GameStates.Match -> {
                    e.tiles.forEach { it.revealed = true }
                    if (isSound) completionPlayer.start()
                    // Animacja pasujących kart - każda osobno z lekkim opóźnieniem
                    e.tiles.forEach { tile ->
                        animatePairedButton(tile.button) {
                            // po animacji nie odkrywamy kart z powrotem - są dopasowane
                        }
                    }
                }
                GameStates.NoMatch -> {
                    // Blokujemy planszę żeby gracz nie klikał w trakcie animacji
                    isBoardLocked = true
                    setBoardEnabled(false)

                    e.tiles.forEach { it.revealed = true }
                    if (isSound) negativePlayer.start()

                    // Animacja "wahania" dla niedopasowanych - po jej zakończeniu zakrywamy
                    animateMismatchedButtons(e.tiles.map { it.button }) {
                        runOnUiThread {
                            e.tiles.forEach { it.revealed = false }
                            isBoardLocked = false
                            setBoardEnabled(true)
                        }
                    }
                }
                GameStates.Finished -> {
                    e.tiles.forEach { it.revealed = true }
                    if (isSound) completionPlayer.start()
                    e.tiles.forEach { tile ->
                        animatePairedButton(tile.button) {}
                    }
                    Toast.makeText(this, "Game finished", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        completionPlayer = MediaPlayer.create(applicationContext, R.raw.completion)
        negativePlayer = MediaPlayer.create(applicationContext, R.raw.negative_guitar)
    }

    override fun onPause() {
        super.onPause()
        completionPlayer.release()
        negativePlayer.release()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putIntArray("boardState", mBoardModel.getState())
    }

    // === Menu ActionBar ===

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.board_activity_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.board_activity_sound -> {
                if (isSound) {
                    Toast.makeText(this, "Sound turn off", Toast.LENGTH_SHORT).show()
                    item.setIcon(R.drawable.baseline_volume_off_24)
                    isSound = false
                } else {
                    Toast.makeText(this, "Sound turn on", Toast.LENGTH_SHORT).show()
                    item.setIcon(R.drawable.baseline_volume_up_24)
                    isSound = true
                }
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }

    // === Animacje ===

    // Animacja pary dopasowanej: rotacja, powiększenie i zanikanie
    private fun animatePairedButton(button: ImageButton, action: () -> Unit) {
        val set = AnimatorSet()
        val random = Random()
        button.pivotX = random.nextFloat() * 200f
        button.pivotY = random.nextFloat() * 200f

        val rotation = ObjectAnimator.ofFloat(button, "rotation", 1080f)
        val scaleX = ObjectAnimator.ofFloat(button, "scaleX", 1f, 4f)
        val scaleY = ObjectAnimator.ofFloat(button, "scaleY", 1f, 4f)
        val fade = ObjectAnimator.ofFloat(button, "alpha", 1f, 0f)
        set.startDelay = 200
        set.duration = 1500
        set.interpolator = DecelerateInterpolator()
        set.playTogether(rotation, scaleX, scaleY, fade)
        set.addListener(object : AnimatorListener {
            override fun onAnimationStart(animation: Animator) {}
            override fun onAnimationEnd(animation: Animator) {
                button.scaleX = 1f
                button.scaleY = 1f
                button.alpha = 0.0f
                action()
            }
            override fun onAnimationCancel(animation: Animator) {}
            override fun onAnimationRepeat(animation: Animator) {}
        })
        set.start()
    }

    // Animacja pary niedopasowanej: rotacja w lewo-prawo jak "nie nie nie"
    private fun animateMismatchedButtons(buttons: List<ImageButton>, action: () -> Unit) {
        val set = AnimatorSet()
        val animators = mutableListOf<ObjectAnimator>()
        for (button in buttons) {
            // Rotacja: 0 → 15 → -15 → 15 → -15 → 0 stopni (efekt wahania)
            val shake = ObjectAnimator.ofFloat(button, "rotation", 0f, 15f, -15f, 15f, -15f, 0f)
            shake.duration = 800
            animators.add(shake)
        }
        set.playTogether(animators.toList())
        set.startDelay = 500
        set.addListener(object : AnimatorListener {
            override fun onAnimationStart(animation: Animator) {}
            override fun onAnimationEnd(animation: Animator) {
                action()
            }
            override fun onAnimationCancel(animation: Animator) {}
            override fun onAnimationRepeat(animation: Animator) {}
        })
        set.start()
    }

    // Włącza/wyłącza klikanie wszystkich kart - ważne by gracz nie mógł
    // klikać 3. karty w trakcie animacji niedopasowanej pary
    private fun setBoardEnabled(enabled: Boolean) {
        for (i in 0 until mBoard.childCount) {
            mBoard.getChildAt(i).isEnabled = enabled
        }
    }
}