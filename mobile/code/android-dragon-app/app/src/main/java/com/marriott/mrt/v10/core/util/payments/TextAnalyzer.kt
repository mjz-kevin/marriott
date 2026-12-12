package com.marriott.mrt.v10.core.util.payments

import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.lifecycle.Lifecycle
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.marriott.mrt.core.logging.TLogger
import kotlinx.coroutines.flow.MutableStateFlow

class TextAnalyzer(
        lifeCycle: Lifecycle,
        private val result: MutableStateFlow<String>
) : ImageAnalysis.Analyzer {

    companion object {
        val TAG: String by lazy {
            TextAnalyzer::class.java.simpleName
        }
    }

    private val scanner by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    init {
        lifeCycle.addObserver(scanner)
    }

    /**
     * Get image and rotations from [ImageProxy] from CameraX to process the image via
     * the ML Text Recognition [scanner] class and pass back the result to the
     * MutableStateFlow.
     *
     * @param imageProxy
     */
    @ExperimentalGetImage
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image ?: return
        val rotationDegrees = imageProxy.imageInfo.rotationDegrees
        val image = InputImage.fromMediaImage(mediaImage, rotationDegrees)

        scanner.process(image)
                .addOnSuccessListener {
                    TLogger.d(TAG, "analyze: ${it.text}")
                    result.value = it.text
                }.addOnFailureListener { exe ->
                    TLogger.e(TAG, "Text analyzer failed.", exe)
                }.addOnCompleteListener {
                    imageProxy.close()
                }
    }
}
