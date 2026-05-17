package pl.wsei.pam.lab03

import android.os.Bundle
import android.widget.GridLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import pl.wsei.pam.lab01.R
import java.util.Timer
import kotlin.concurrent.schedule

class Lab03Activity : AppCompatActivity() {
    private lateinit var mBoard: GridLayout
    private lateinit var mBoardModel: MemoryBoardView
    private var cols: Int = 4
    private var rows: Int = 4

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lab03)

        // Pobranie rozmiaru planszy z intencji (przesłane z Lab02Activity)
        val size = intent.getIntArrayExtra("size") ?: intArrayOf(4, 4)
        rows = size[0]
        cols = size[1]

        mBoard = findViewById(R.id.board_grid)
        mBoard.columnCount = cols
        mBoard.rowCount = rows

        mBoardModel = MemoryBoardView(mBoard, cols, rows)

        // Odtworzenie stanu po obrocie ekranu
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
                }
                GameStates.NoMatch -> {
                    e.tiles.forEach { it.revealed = true }
                    Timer().schedule(2000) {
                        runOnUiThread {
                            e.tiles.forEach { it.revealed = false }
                        }
                    }
                }
                GameStates.Finished -> {
                    e.tiles.forEach { it.revealed = true }
                    Toast.makeText(this, "Game finished", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putIntArray("boardState", mBoardModel.getState())
    }
}