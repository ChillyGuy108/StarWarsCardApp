package com.example.starwarsrandomcharacter

import android.Manifest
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

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Button
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import java.io.OutputStream


class CharacterActivity : ComponentActivity() {

    private lateinit var name: TextView

    private lateinit var height: TextView
    private lateinit var mass: TextView
    private lateinit var gender: TextView
    private lateinit var birth_year: TextView

    private lateinit var image: String

    private lateinit var downloadButton: ImageButton

    private lateinit var cardRoot: View

    private lateinit var menuButton: ImageButton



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

        cardRoot = findViewById(R.id.cardRoot)
        downloadButton=findViewById(R.id.downloadButton)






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
        downloadButton.setOnClickListener { onDownloadClick() }

        menuButton=findViewById(R.id.imageButton3)
        menuButton.setOnClickListener {
            val intent = Intent(this@CharacterActivity,
                MainActivity::class.java).apply {
            }
            startActivity(intent)
        }



    }

    override fun onResume() {
        super.onResume()
        val tvCoins = findViewById<TextView>(R.id.textView4)
        tvCoins.text = CoinManager.getCoins(this).toString()
    }


    fun View.toBitmap(): Bitmap {
        if (width == 0 || height == 0) {
            measure(
                View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY)
            )
            layout(0, 0, measuredWidth, measuredHeight)
        }
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        draw(canvas)
        return bitmap
    }

    private fun performDownload() {
        val bitmap = cardRoot.toBitmap()
        val fileName = "SW_${name.text.toString().replace(" ", "_")}_${System.currentTimeMillis()}"

        val ok = saveBitmapToGallery(this, bitmap, fileName)
        Toast.makeText(
            this,
            if (ok) "Сохранено в галерею" else "Не удалось сохранить",
            Toast.LENGTH_SHORT
        ).show()
    }

    private val requestStoragePermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) performDownload()
            else Toast.makeText(this, "Нет разрешения", Toast.LENGTH_SHORT).show()
        }

    private fun onDownloadClick() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
            == PackageManager.PERMISSION_GRANTED
        ) {
            performDownload()
        } else {
            requestStoragePermission.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
    }

    fun saveBitmapToGallery(context: Context, bitmap: Bitmap, fileName: String): Boolean {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "$fileName.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH,
                    Environment.DIRECTORY_PICTURES + "/StarWarsCards")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }

        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: return false

        return try {
            resolver.openOutputStream(uri)?.use { out: OutputStream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
            }
            true
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            false
        }
    }
}