package com.example.monopolibeirut

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val Player1 = findViewById<EditText>(R.id.Player1)
        val Player2 = findViewById<EditText>(R.id.Player2)
        val Player3 = findViewById<EditText>(R.id.Player3)
        val btnStart = findViewById<Button>(R.id.btnStart)

        btnStart.setOnClickListener {
            val p1 = Player1.text.toString().trim()
            val p2 = Player2.text.toString().trim()
            val p3 = Player3.text.toString().trim()

            if (p1.isEmpty() || p2.isEmpty()) {
                Toast.makeText(this, "This game required 2 players or more!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val names = arrayListOf(p1, p2)
            if (p3.isNotEmpty())
                names.add(p3)

            val intent = Intent(this, GameActivity::class.java)
            intent.putExtra("players", names)
            startActivity(intent)
        }
    }
}