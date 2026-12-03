package com.example.myapp011aimagetoapp

import android.graphics.Bitmap
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.myapp011aimagetoapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var originalBitmap: Bitmap? = null
    private var rotationDegrees = 0f
    private var isGrayscale = false

    private val pickImage = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            loadImage(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setEditButtonsEnabled(false)

        binding.btnPick.setOnClickListener {
            pickImage.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }

        binding.btnRotate.setOnClickListener {
            rotationDegrees = (rotationDegrees + 90f) % 360f
            showImage()
        }

        binding.btnGrayscale.setOnClickListener {
            isGrayscale = !isGrayscale
            showImage()
        }

        binding.btnReset.setOnClickListener {
            rotationDegrees = 0f
            isGrayscale = false
            showImage()
        }
    }

    private fun loadImage(uri: Uri) {
        try {
            val source = ImageDecoder.createSource(contentResolver, uri)
            val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val largestSide = maxOf(info.size.width, info.size.height)
                decoder.setTargetSampleSize(maxOf(1, largestSide / 2048))
            }
            originalBitmap = bitmap
            rotationDegrees = 0f
            isGrayscale = false
            setEditButtonsEnabled(true)
            showImage()
        } catch (e: Exception) {
            Toast.makeText(this, "Obrázek se nepodařilo načíst", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showImage() {
        val bitmap = originalBitmap ?: return

        val matrix = Matrix()
        matrix.postRotate(rotationDegrees)
        val rotated = Bitmap.createBitmap(
            bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true
        )
        binding.imageView.setImageBitmap(rotated)

        if (isGrayscale) {
            val colorMatrix = ColorMatrix()
            colorMatrix.setSaturation(0f)
            binding.imageView.colorFilter = ColorMatrixColorFilter(colorMatrix)
        } else {
            binding.imageView.colorFilter = null
        }
    }

    private fun setEditButtonsEnabled(enabled: Boolean) {
        binding.btnRotate.isEnabled = enabled
        binding.btnGrayscale.isEnabled = enabled
        binding.btnReset.isEnabled = enabled
    }
}