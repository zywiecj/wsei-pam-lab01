package pl.wsei.pam.lab03

import android.view.Gravity
import android.view.View
import android.widget.GridLayout
import android.widget.ImageButton
import pl.wsei.pam.lab01.R
import java.util.Stack

class MemoryBoardView(
    private val gridLayout: GridLayout,
    private val cols: Int,
    private val rows: Int
) {
    private val tiles: MutableMap<String, Tile> = mutableMapOf()

    private val icons: List<Int> = listOf(
        R.drawable.baseline_rocket_launch_24,
        R.drawable.baseline_audiotrack_24,
        R.drawable.baseline_favorite_24,
        R.drawable.baseline_star_24,
        R.drawable.baseline_home_24,
        R.drawable.baseline_settings_24,
        R.drawable.baseline_search_24,
        R.drawable.baseline_lock_24,
        R.drawable.baseline_email_24
    )

    private val deckResource: Int = R.drawable.deck
    private var onGameChangeStateListener: (MemoryGameEvent) -> Unit = { _ -> }
    private val matchedPair: Stack<Tile> = Stack()
    private val logic: MemoryGameLogic = MemoryGameLogic((cols * rows) / 2)

    init {
        val totalCells = cols * rows
        val pairCount = totalCells / 2
        val hasOddCard = totalCells % 2 != 0

        val baseIcons: List<Int> = if (icons.size >= pairCount + (if (hasOddCard) 1 else 0)) {
            icons.subList(0, pairCount + (if (hasOddCard) 1 else 0))
        } else {
            List(pairCount + (if (hasOddCard) 1 else 0)) { idx -> icons[idx % icons.size] }
        }

        val shuffledIcons: MutableList<Int> = mutableListOf<Int>().also {
            it.addAll(baseIcons.subList(0, pairCount))
            it.addAll(baseIcons.subList(0, pairCount))
            if (hasOddCard) {
                it.add(baseIcons[pairCount])
            }
            it.shuffle()
        }

        var iconIndex = 0
        for (row in 0 until rows) {
            for (col in 0 until cols) {
                if (iconIndex >= shuffledIcons.size) break
                val btn = ImageButton(gridLayout.context).also {
                    it.tag = "${row}x${col}"
                    val layoutParams = GridLayout.LayoutParams()
                    layoutParams.width = 0
                    layoutParams.height = 0
                    layoutParams.setGravity(Gravity.CENTER)
                    layoutParams.columnSpec = GridLayout.spec(col, 1, 1f)
                    layoutParams.rowSpec = GridLayout.spec(row, 1, 1f)
                    it.layoutParams = layoutParams
                    gridLayout.addView(it)
                }
                addTile(btn, shuffledIcons[iconIndex])
                iconIndex++
            }
        }
    }

    private fun onClickTile(v: View) {
        val tile = tiles[v.tag]
        matchedPair.push(tile)
        val matchResult = logic.process {
            tile?.tileResource ?: -1
        }
        onGameChangeStateListener(MemoryGameEvent(matchedPair.toList(), matchResult))
        if (matchResult != GameStates.Matching) {
            matchedPair.clear()
        }
    }

    fun setOnGameChangeListener(listener: (event: MemoryGameEvent) -> Unit) {
        onGameChangeStateListener = listener
    }

    private fun addTile(button: ImageButton, resourceImage: Int) {
        button.setOnClickListener(::onClickTile)
        val tile = Tile(button, resourceImage, deckResource)
        tiles[button.tag.toString()] = tile
    }

    // === Zapis i odtwarzanie stanu (po obrocie ekranu) ===

    fun getState(): IntArray {
        val state = IntArray(cols * rows)
        var i = 0
        for (row in 0 until rows) {
            for (col in 0 until cols) {
                val tile = tiles["${row}x${col}"]
                state[i] = if (tile?.revealed == true) tile.tileResource else -1
                i++
            }
        }
        return state
    }

    fun setState(state: IntArray) {
        var i = 0
        for (row in 0 until rows) {
            for (col in 0 until cols) {
                if (i >= state.size) break
                val tile = tiles["${row}x${col}"]
                if (state[i] != -1 && tile != null) {
                    tile.revealed = true
                }
                i++
            }
        }
    }
}