package com.example.starwarsrandomcharacter

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.Log.e
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.starwarsrandomcharacter.ui.theme.StarWarsRandomCharacterTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var button: ImageButton

    private val viewModel: CharacterViewModel by viewModels {
        CharacterViewModelFactory(Repository(Swapi.service))
    }

    override fun onResume() {
        super.onResume()
        val tvCoins = findViewById<TextView>(R.id.textView4)
        tvCoins.text = CoinManager.getCoins(this).toString()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.menu)
        button=findViewById<ImageButton>(R.id.imageButton2)
        button.setOnClickListener {
            if (CoinManager.getCoins(this) >= 20) {
                viewModel.loadRandomCharacter()
                CoinManager.spendCoins(this, 20)
            }
            else{
                val intent = Intent(this@MainActivity,
                    ClickerActivity::class.java).apply {
                }
                startActivity(intent)
            }

        }



        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (state) {
                        is CharacterUiState.Success -> {
                            val (id,character) = state.character
                            val intent = Intent(this@MainActivity,
                                CharacterActivity::class.java).apply {
                                putExtra("id", id)
                                putExtra("name", character.name)
                                putExtra("height", character.height)
                                putExtra("mass", character.mass)
                                putExtra("birth_year", character.birthYear)
                                putExtra("gender", character.gender)

                            }
                            startActivity(intent)
                        }
                        is CharacterUiState.Error -> {
                            Log.e("MainActivity", "Ошибка при получении персонажа: ${state.message}")

                        }

                        is CharacterUiState.Idle -> {

                        }
                        is CharacterUiState.Loading -> {
                            Log.d("MainActivity", "Загрузка персонажа...")

                        }
                    }
                }
            }
        }

    }
}


