package om.edu.unizwa.aiac.crashtrace.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.chaquo.python.PyObject
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class PythonAnalysisResult(
    val success: Boolean,
    val yellowPixels: Int = 0,
    val skidPixels: Int = 0,
    val scaleCm2PerPx: Double = 0.0,
    val pixelsPerCm: Double = 0.0,
    val skidAreaCm2: Double = 0.0,
    val skidLengthM: Double = 0.0,
    val maskBitmap: Bitmap? = null,
    val errorMessage: String? = null,
)

data class PhysicsSpeedResult(
    val success: Boolean,
    val speedMs: Double = 0.0,
    val speedKmh: Double = 0.0,
    val errorMessage: String? = null,
)

object ChaquopyManager {

    private fun ensureStarted(context: Context) {
        if (!Python.isStarted()) {
            Python.start(AndroidPlatform(context.applicationContext))
        }
    }

    suspend fun analyzeImage(
        context: Context,
        imageBytes: ByteArray,
        tireWidthCm: Double,
    ): PythonAnalysisResult = withContext(Dispatchers.IO) {
        try {
            ensureStarted(context)
            val py = Python.getInstance()
            val module: PyObject = py.getModule("skid_analyzer")
            val jsonStr = module.callAttr("analyze_skid_image", imageBytes, tireWidthCm).toString()
            val json = JSONObject(jsonStr)

            if (!json.optBoolean("success", false)) {
                return@withContext PythonAnalysisResult(
                    success = false,
                    errorMessage = json.optString("error", "Analysis failed."),
                )
            }

            val yellowPixels = json.getInt("yellow_pixels")
            val skidPixels = json.getInt("skid_pixels")
            val scaleCm2PerPx = json.getDouble("scale_cm2_per_px")
            val pixelsPerCm = json.getDouble("pixels_per_cm")
            val skidAreaCm2 = json.getDouble("skid_area_cm2")
            val skidLengthM = json.getDouble("skid_length_m")

            val maskBytesArray = json.optJSONArray("mask_png_bytes")
            var maskBitmap: Bitmap? = null
            if (maskBytesArray != null) {
                val bytes = ByteArray(maskBytesArray.length()) { i -> maskBytesArray.getInt(i).toByte() }
                maskBitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            }

            PythonAnalysisResult(
                success = true,
                yellowPixels = yellowPixels,
                skidPixels = skidPixels,
                scaleCm2PerPx = scaleCm2PerPx,
                pixelsPerCm = pixelsPerCm,
                skidAreaCm2 = skidAreaCm2,
                skidLengthM = skidLengthM,
                maskBitmap = maskBitmap,
            )
        } catch (e: Exception) {
            PythonAnalysisResult(
                success = false,
                errorMessage = e.localizedMessage ?: "Python execution error.",
            )
        }
    }

    suspend fun calculateSpeed(
        context: Context,
        skidLengthM: Double,
        frictionCoeff: Double,
    ): PhysicsSpeedResult = withContext(Dispatchers.IO) {
        try {
            ensureStarted(context)
            val py = Python.getInstance()
            val module: PyObject = py.getModule("skid_analyzer")
            val jsonStr = module.callAttr("calculate_physics_speed", skidLengthM, frictionCoeff).toString()
            val json = JSONObject(jsonStr)

            if (!json.optBoolean("success", false)) {
                return@withContext PhysicsSpeedResult(
                    success = false,
                    errorMessage = json.optString("error", "Invalid calculation inputs."),
                )
            }

            PhysicsSpeedResult(
                success = true,
                speedMs = json.getDouble("speed_ms"),
                speedKmh = json.getDouble("speed_kmh"),
            )
        } catch (e: Exception) {
            PhysicsSpeedResult(
                success = false,
                errorMessage = e.localizedMessage ?: "Calculation error.",
            )
        }
    }
}