package com.example.starwarsrandomcharacter

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.ComponentActivity

class ClickerActivity: ComponentActivity() {
    private lateinit var menuButton: ImageButton

    private lateinit var clickerButton: ImageButton

    private lateinit var coins: TextView



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.clicker)

        coins=findViewById(R.id.textView4)
        coins.text = CoinManager.getCoins(this).toString()

        clickerButton=findViewById(R.id.imageButton)
        clickerButton.setOnClickListener {
            CoinManager.addCoins(this, 1)
            coins.setText(((coins.text.toString().trim().toIntOrNull() ?: 0)+1).toString())

        }



        menuButton = findViewById(R.id.imageButton3)
        menuButton.setOnClickListener {
            val intent = Intent(
                this@ClickerActivity,
                MainActivity::class.java
            ).apply {
            }
            startActivity(intent)
        }
    }
}