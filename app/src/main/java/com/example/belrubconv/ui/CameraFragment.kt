package com.example.belrubconv.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.belrubconv.R
import com.example.belrubconv.repository.CurrencyRepository
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class CameraFragment : Fragment() {

    private lateinit var cameraExecutor: ExecutorService
    private var previewView: PreviewView? = null
    private var cameraProvider: ProcessCameraProvider? = null

    /** Курс «RUB за 1 BYN»; подгружается один раз при открытии экрана. */
    private var rate: Double? = null
    private var rateLoading = false

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                startCamera()
            } else {
                Toast.makeText(requireContext(), R.string.camera_permission_required, Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_camera, container, false)
        previewView = view.findViewById(R.id.previewView)
        view.findViewById<View>(R.id.captureButton).setOnClickListener {
            Toast.makeText(context, "Наведите камеру на ценник", Toast.LENGTH_SHORT).show()
        }
        cameraExecutor = Executors.newSingleThreadExecutor()
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadRate()

        if (allPermissionsGranted()) {
            startCamera()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun allPermissionsGranted() = ContextCompat.checkSelfPermission(
        requireContext(),
        Manifest.permission.CAMERA
    ) == PackageManager.PERMISSION_GRANTED

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext())

        cameraProviderFuture.addListener({
            cameraProvider = cameraProviderFuture.get()
            bindCameraUseCases()
        }, ContextCompat.getMainExecutor(requireContext()))
    }

    private fun bindCameraUseCases() {
        val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

        val preview = Preview.Builder()
            .build()
            .also { it.setSurfaceProvider(previewView?.surfaceProvider) }

        val imageAnalyzer = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
            .also { it.setAnalyzer(cameraExecutor, TextAnalyzer()) }

        try {
            cameraProvider?.unbindAll()
            cameraProvider?.bindToLifecycle(this, cameraSelector, preview, imageAnalyzer)
        } catch (exc: Exception) {
            Log.e("Camera", "Use case binding failed", exc)
        }
    }

    private fun loadRate() {
        if (rateLoading) return
        rateLoading = true
        viewLifecycleOwner.lifecycleScope.launch {
            val repository = CurrencyRepository(requireContext().applicationContext)
            val result = withContext(Dispatchers.IO) { repository.getExchangeRate() }
            result.onSuccess { value -> rate = value }
                .onFailure { Log.w("Camera", "Rate unavailable, conversion disabled") }
            rateLoading = false
        }
    }

    private inner class TextAnalyzer : ImageAnalysis.Analyzer {
        private val textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        private var lastShownPrice: Double? = null
        private var lastShownAt = 0L

        override fun analyze(imageProxy: ImageProxy) {
            val mediaImage = imageProxy.image
            if (mediaImage == null) {
                imageProxy.close()
                return
            }

            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

            textRecognizer.process(image)
                .addOnSuccessListener { visionText ->
                    val price = extractPrice(visionText.text)
                    if (price != null && price > 0) {
                        // Не показываем одну и ту же цену слишком часто
                        val now = System.currentTimeMillis()
                        if (price != lastShownPrice || now - lastShownAt > 3000) {
                            lastShownPrice = price
                            lastShownAt = now
                            showPriceConversion(price)
                        }
                    }
                }
                .addOnFailureListener { e -> Log.e("TextRecognition", "Text recognition failed", e) }
                .addOnCompleteListener { imageProxy.close() }
        }

        private fun extractPrice(text: String): Double? {
            val regex = Regex("""(\d+(?:[.,]\d{1,2})?)""")
            return regex.find(text)?.value?.replace(',', '.')?.toDoubleOrNull()
        }

        private fun showPriceConversion(priceByn: Double) {
            val currentRate = rate
            val message = if (currentRate != null) {
                val priceRub = priceByn * currentRate
                String.format("%,.2f BYN ≈ %,.2f RUB", priceByn, priceRub)
            } else {
                String.format("Обнаружена цена: %,.2f BYN (курс ещё загружается)", priceByn)
            }
            view?.post {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        cameraExecutor.shutdown()
        previewView = null
    }
}
