package com.payet.studio

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var payetCanvas: PayetEngineView

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val source = ImageDecoder.createSource(contentResolver, it)
            val bitmap = ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.isMutableRequired = true
            }
            payetCanvas.setShirtImage(bitmap)
            Toast.makeText(this, "Baju dimuat! Geser/cubit payet untuk menyesuaikan posisi", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        payetCanvas = findViewById(R.id.payetCanvas)

        findViewById<Button>(R.id.btnUpload).setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        findViewById<Button>(R.id.btnStyle1).setOnClickListener {
            payetCanvas.setPatternStyle(1)
        }

        findViewById<Button>(R.id.btnStyle2).setOnClickListener {
            payetCanvas.setPatternStyle(2)
        }

        findViewById<Button>(R.id.btnStyle3).setOnClickListener {
            payetCanvas.setPatternStyle(3)
        }

        findViewById<Button>(R.id.btnColor).setOnClickListener {
            payetCanvas.cycleColorTheme()
        }

        findViewById<Button>(R.id.btnSave).setOnClickListener {
            saveToGallery(payetCanvas.exportResultBitmap())
        }
    }

    private fun saveToGallery(bitmap: Bitmap) {
        val filename = "Payet_${System.currentTimeMillis()}.jpg"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/PayetStudio")
        }

        val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        if (uri != null) {
            contentResolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
            }
            Toast.makeText(this, "Tersimpan di Galeri (Pictures/PayetStudio)", Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(this, "Gagal menyimpan gambar", Toast.LENGTH_SHORT).show()
        }
    }
}
