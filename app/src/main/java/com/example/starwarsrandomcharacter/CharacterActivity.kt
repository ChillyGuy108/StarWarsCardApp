package com.example.starwarsrandomcharacter

import android.graphics.drawable.Drawable
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.Target


class CharacterActivity : ComponentActivity() {

    private lateinit var name: TextView
    private lateinit var height: TextView
    private lateinit var mass: TextView
    private lateinit var gender: TextView
    private lateinit var birth_year: TextView

    private lateinit var image: String

   var id: Int=0

    private lateinit var imageView2: ImageView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_character2)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        id = intent.getStringExtra("id")?.toIntOrNull() ?: 0

        imageView2=findViewById(R.id.imageView2)


        val imageUrl =  "https://starwars-visualguide.com/assets/img/characters/${id}.jpg"

        Glide.with(this)
            .load(imageUrl)
            .into(imageView2)




        name=findViewById(R.id.textView3)
        height=findViewById(R.id.right1)
        mass=findViewById(R.id.right2)
        birth_year=findViewById(R.id.right3)
        gender=findViewById(R.id.right4)
        name.text = intent.getStringExtra("name") ?: "???"
        intent.getStringExtra("height")?.takeIf { it != "unknown" }?.let { height.text = it }
        intent.getStringExtra("mass")?.takeIf { it != "unknown" }?.let { mass.text = it }
        intent.getStringExtra("birth_year")?.takeIf { it != "unknown" }?.let { birth_year.text = it }
        intent.getStringExtra("gender")?.takeIf { it != "unknown" }?.let { gender.text = it }



    }
}