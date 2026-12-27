package com.example.monopolibeirut

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.w3c.dom.Text
import kotlin.random.Random

class GameActivity : AppCompatActivity() {

    private lateinit var turn: TextView
    private lateinit var info: TextView
    private lateinit var btnRoll: Button
    private lateinit var btnBuy: Button
    private lateinit var btnSell: Button
    private lateinit var gridBoard: GridLayout

    private var players = mutableListOf<Player>()
    private var properties = mutableListOf<Property>()
    private var playerIndex = 0
    private var currentProperty: Property? = null
    private var hasRolled = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        turn = findViewById<TextView>(R.id.Turn)
        info = findViewById<TextView>(R.id.Info)
        btnRoll = findViewById<Button>(R.id.btnRoll)
        btnBuy = findViewById<Button>(R.id.btnBuy)
        btnSell = findViewById<Button>(R.id.btnSell)
        gridBoard = findViewById<GridLayout>(R.id.gridBoard)

        val names = intent.getStringArrayListExtra("players") ?: arrayListOf("Player1", "Player2")
        for (n in names) players.add(Player(n))

        properties = GameData.getProperties().toMutableList()

        btnBuy.isEnabled = false
        updateUI("${currentPlayer().name}'s turn ! please roll the dice ")
        btnRoll.setOnClickListener { rollDice() }
        btnBuy.setOnClickListener { buyProperty() }
        btnSell.setOnClickListener { sellProperty() }
    }

    private fun currentPlayer() = players[playerIndex]

    private fun playerColor(name: String?): Int {
        val index = players.indexOfFirst { it.name == name }
        return when (index) {
            0 -> Color.parseColor("#E53935")
            1 -> Color.parseColor("#1E88E5")
            2 -> Color.parseColor("#43A047")
            else -> Color.GRAY
        }
    }

    private fun rollDice() {
        if (hasRolled) { nextTurn(); return }

        val p = currentPlayer()
        if (p.inJail) {
            p.inJail = false
            p.money -= 100
            updateUI("${p.name} ken bil Habs, dafa3 100$ w tli3!")
            if (p.money < 0) { gameOver(p); return }
            hasRolled = true
            btnRoll.text = "NEXT PLAYER"
            return
        }

        val dice = Random.nextInt(1, 7)
        val oldPos = p.position
        p.position = (p.position + dice) % 20
        if (p.position < oldPos) p.money += 100

        hasRolled = true
        btnBuy.isEnabled = false

        val prop = properties[p.position]
        currentProperty = prop

        var msg = "${p.name} kabab 🎲 $dice\nWosil 3a: ${prop.name}\n"
        if (p.position < oldPos) msg += "Marra2 3a START +100$\n"

        when (prop.type) {
            "start" -> {
                p.money += 100
                msg += "START! +100$"
                updateUI(msg); btnRoll.text = "NEXT PLAYER"
            }
            "jail" -> {
                p.inJail = true
                msg += "ROUMIEH! Rah tighib w tidfa3 100$ la totla3"
                updateUI(msg); btnRoll.text = "NEXT PLAYER"
            }
            "tax" -> {
                p.money -= 50
                msg += "TAX! -50$"
                updateUI(msg); btnRoll.text = "NEXT PLAYER"
                if (p.money < 0) gameOver(p)
            }
            "bonus" -> {
                p.money += 50
                msg += "BONUS! +50$"
                updateUI(msg); btnRoll.text = "NEXT PLAYER"
            }
            "chance" -> {
                val card = GameData.getChanceCards().random()
                msg += "CHANCE: $card\n"
                when {
                    card.contains("Rbe7it 100") -> p.money += 100
                    card.contains("Idfa3 100") -> p.money -= 100
                    card.contains("Rbe7it 50") -> p.money += 50
                    card.contains("Idfa3 150") -> p.money -= 150
                    card.contains("START") -> { p.position = 0; p.money += 100 }
                }
                updateUI(msg); btnRoll.text = "NEXT PLAYER"
                if (p.money < 0) gameOver(p)
            }
            else -> {
                if (prop.owner == null) {
                    msg += "Se3ra: ${prop.price}$ | Rent: ${prop.rent}$\nBaddak tishtriye?"
                    btnBuy.isEnabled = true
                    updateUI(msg); btnRoll.text = "SKIP / NEXT"
                } else if (prop.owner == p.name) {
                    msg += "Hayda ilak!"
                    updateUI(msg); btnRoll.text = "NEXT PLAYER"
                } else {
                    val owner = players.find { it.name == prop.owner }
                    p.money -= prop.rent
                    if (owner != null) owner.money += prop.rent
                    msg += "Taba3 ${prop.owner}! Dafa3it Rent ${prop.rent}$"
                    updateUI(msg); btnRoll.text = "NEXT PLAYER"
                    if (p.money < 0) gameOver(p)
                }
            }
        }
    }

    private fun buyProperty() {
        val p = currentPlayer()
        val prop = currentProperty ?: return
        if (p.money >= prop.price) {
            p.money -= prop.price
            prop.owner = p.name
            p.properties.add(prop)
            updateUI("${p.name} chtara ${prop.name} bi ${prop.price}$!")
        } else {
            Toast.makeText(this, "Ma ma3ak masare!", Toast.LENGTH_SHORT).show()
        }
        btnBuy.isEnabled = false
        hasRolled = true
        btnRoll.text = "NEXT PLAYER"
    }

    private fun sellProperty() {
        val p = currentPlayer()
        if (p.properties.isEmpty()) {
            Toast.makeText(this, "Ma 3indak chi tbi3o!", Toast.LENGTH_SHORT).show()
            return
        }
        val prop = p.properties.removeAt(0)
        prop.owner = null
        p.money += prop.price / 2
        updateUI("${p.name} be3 ${prop.name} bi ${prop.price / 2}$")
    }

    private fun nextTurn() {
        hasRolled = false
        btnBuy.isEnabled = false
        btnRoll.text = "ROLL DICE"
        playerIndex = (playerIndex + 1) % players.size
        updateUI("Dawr ${currentPlayer().name}")
    }

    private fun gameOver(loser: Player) {
        updateUI("${loser.name} IFLAS! Kheser!")
        btnRoll.isEnabled = false
        btnBuy.isEnabled = false
    }

    private fun updateUI(msg: String) {
        val p = currentPlayer()
        turn.text = "TURN: ${p.name} | MONEY: ${p.money}$ | POSITION: ${p.position}"
        info.text = msg
        drawBoard()
    }

    private fun drawBoard() {
        gridBoard.removeAllViews()
        val coords = listOf(
            5 to 5, 5 to 4, 5 to 3, 5 to 2, 5 to 1, 5 to 0,
            4 to 0, 3 to 0, 2 to 0, 1 to 0, 0 to 0,
            0 to 1, 0 to 2, 0 to 3, 0 to 4, 0 to 5,
            1 to 5, 2 to 5, 3 to 5, 4 to 5
        )

        val center = TextView(this)
        center.text = "★\nMONOPOLY\nBEIRUT\n★\n\n${currentPlayer().name}\n turn"
        center.textSize = 18f
        center.gravity = Gravity.CENTER
        center.setTextColor(Color.parseColor("#C62828"))
        center.setBackgroundColor(Color.parseColor("#FFF8E1"))
        val dimension = GridLayout.LayoutParams()
        dimension.rowSpec = GridLayout.spec(1, 4, 1f)
        dimension.columnSpec = GridLayout.spec(1, 4, 1f)
        dimension.width = 0
        dimension.height = 0
        center.layoutParams = dimension
        gridBoard.addView(center)

        for (i in properties.indices) {
            val prop = properties[i]
            val cellLayout = LinearLayout(this)
            cellLayout.orientation = LinearLayout.VERTICAL
            cellLayout.gravity = Gravity.CENTER
            cellLayout.setPadding(4, 4, 4, 4)

            // L KHANE KILLA: iza mchtreye -> lawn l player, iza la2 -> lawn sebit
            val isOwned = prop.owner != null
            when {
                isOwned -> cellLayout.setBackgroundColor(playerColor(prop.owner))
                prop.type == "start" -> cellLayout.setBackgroundColor(Color.parseColor("#A5D6A7"))
                prop.type == "jail" -> cellLayout.setBackgroundColor(Color.parseColor("#90A4AE"))
                prop.type == "tax" -> cellLayout.setBackgroundColor(Color.parseColor("#EF9A9A"))
                prop.type == "bonus" -> cellLayout.setBackgroundColor(Color.parseColor("#FFE082"))
                prop.type == "chance" -> cellLayout.setBackgroundColor(Color.parseColor("#CE93D8"))
                else -> cellLayout.setBackgroundResource(R.drawable.cell_border)
            }

            val txtView = TextView(this)
            var txt = when (prop.type) {
                "start" -> "▶ START\n+100$"
                "jail" -> "⛓️ JAIL"
                "tax" -> "TAX\n-50$"
                "bonus" -> "🎁 BONUS\n+50$"
                "chance" -> "? CHANCE"
                else -> prop.name + "\n" + prop.price + "$"
            }
            for ((index, player) in players.withIndex()) {
                if (player.position == i) txt += when (index) { 0 -> "\n🔴"; 1 -> "\n🔵"; 2 -> "\n🟢"; else -> "\n🟡" }
            }
            if (isOwned) txt += "\n★ ${prop.owner}"
            txtView.text = txt
            txtView.textSize = 9f
            txtView.gravity = Gravity.CENTER
            txtView.setTypeface(null, Typeface.BOLD)
            // Iza l khane mlawne, l khat abyad la yibayyin
            if (isOwned) txtView.setTextColor(Color.WHITE) else txtView.setTextColor(Color.BLACK)
            cellLayout.addView(txtView)

            val params = GridLayout.LayoutParams()
            params.rowSpec = GridLayout.spec(coords[i].first, 1f)
            params.columnSpec = GridLayout.spec(coords[i].second, 1f)
            params.width = 0
            params.height = 0
            cellLayout.layoutParams = params
            gridBoard.addView(cellLayout)
        }
    }
}