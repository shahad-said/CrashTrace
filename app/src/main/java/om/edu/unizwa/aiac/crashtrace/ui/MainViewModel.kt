package om.edu.unizwa.aiac.crashtrace.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import om.edu.unizwa.aiac.crashtrace.data.AppDatabase
import om.edu.unizwa.aiac.crashtrace.data.SkidCaseEntity
import om.edu.unizwa.aiac.crashtrace.util.ChaquopyManager
import om.edu.unizwa.aiac.crashtrace.util.ImageUtils
import om.edu.unizwa.aiac.crashtrace.util.LocationHelper
import om.edu.unizwa.aiac.crashtrace.util.PythonAnalysisResult

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDatabase(application).skidCaseDao()

    // Image Capture State
    private val _capturedBitmap = MutableStateFlow<Bitmap?>(null)
    val capturedBitmap: StateFlow<Bitmap?> = _capturedBitmap.asStateFlow()

    private val _capturedBytes = MutableStateFlow<ByteArray?>(null)

    // Analysis State
    private val _analysisResult = MutableStateFlow<PythonAnalysisResult?>(null)
    val analysisResult: StateFlow<PythonAnalysisResult?> = _analysisResult.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    private val _analysisError = MutableStateFlow<String?>(null)
    val analysisError: StateFlow<String?> = _analysisError.asStateFlow()

    // Form Inputs
    private val _caseTitle = MutableStateFlow("")
    val caseTitle: StateFlow<String> = _caseTitle.asStateFlow()

    private val _roadCondition = MutableStateFlow("Dry Asphalt")
    val roadCondition: StateFlow<String> = _roadCondition.asStateFlow()

    private val _frictionCoeffStr = MutableStateFlow("0.75")
    val frictionCoeffStr: StateFlow<String> = _frictionCoeffStr.asStateFlow()

    private val _tireWidthCmStr = MutableStateFlow("20.0")
    val tireWidthCmStr: StateFlow<String> = _tireWidthCmStr.asStateFlow()

    // App Preferences / Settings State
    private val _darkThreshold = MutableStateFlow(85.0)
    val darkThreshold: StateFlow<Double> = _darkThreshold.asStateFlow()

    private val _defaultRoadCondition = MutableStateFlow("Dry Asphalt")
    val defaultRoadCondition: StateFlow<String> = _defaultRoadCondition.asStateFlow()

    private val _standardTireWidthCm = MutableStateFlow(20.0)
    val standardTireWidthCm: StateFlow<Double> = _standardTireWidthCm.asStateFlow()

    private val _calibrationCardAreaCm2 = MutableStateFlow(400.0)
    val calibrationCardAreaCm2: StateFlow<Double> = _calibrationCardAreaCm2.asStateFlow()

    private val _gpsAutoTaggingEnabled = MutableStateFlow(true)
    val gpsAutoTaggingEnabled: StateFlow<Boolean> = _gpsAutoTaggingEnabled.asStateFlow()

    // Calculated Speed State
    private val _speedKmh = MutableStateFlow<Double?>(null)
    val speedKmh: StateFlow<Double?> = _speedKmh.asStateFlow()

    private val _speedError = MutableStateFlow<String?>(null)
    val speedError: StateFlow<String?> = _speedError.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    // History Filter & Search State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedFilterCondition = MutableStateFlow("All")
    val selectedFilterCondition: StateFlow<String> = _selectedFilterCondition.asStateFlow()

    val savedCases: StateFlow<List<SkidCaseEntity>> = combine(
        dao.getAllCases(),
        _searchQuery,
        _selectedFilterCondition,
    ) { cases, query, filter ->
        cases.filter { case ->
            val matchesQuery = query.isBlank() || case.caseTitle.contains(query, ignoreCase = true)
            val matchesFilter = when (filter) {
                "All" -> true
                "High Speed" -> case.estimatedSpeedKmh >= 70.0
                else -> case.roadCondition.contains(filter, ignoreCase = true)
            }
            matchesQuery && matchesFilter
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onImageCaptured(bitmap: Bitmap) {
        _capturedBitmap.value = bitmap
        _capturedBytes.value = ImageUtils.bitmapToByteArray(bitmap)
        _caseTitle.value = ""
        _analysisResult.value = null
        _analysisError.value = null
        _speedKmh.value = null
        _speedError.value = null
    }

    fun updateCaseTitle(title: String) {
        _caseTitle.value = title
    }

    fun updateRoadCondition(condition: String, defaultCoeff: Double? = null) {
        _roadCondition.value = condition
        if (defaultCoeff != null) {
            _frictionCoeffStr.value = defaultCoeff.toString()
        }
        invalidateSpeed()
    }

    fun updateFrictionCoeff(coeffStr: String) {
        _frictionCoeffStr.value = coeffStr
        invalidateSpeed()
    }

    fun updateTireWidth(widthStr: String) {
        _tireWidthCmStr.value = widthStr
        invalidateSpeed()
        runAnalysis()
    }

    fun setDarkThreshold(threshold: Double) {
        _darkThreshold.value = threshold
        if (_capturedBytes.value != null) {
            runAnalysis()
        }
    }

    fun setDefaultRoadSurface(condition: String, coeff: Double) {
        _defaultRoadCondition.value = condition
        updateRoadCondition(condition, coeff)
    }

    fun setStandardTireWidth(width: Double) {
        val rounded = kotlin.math.round(width * 10.0) / 10.0
        _standardTireWidthCm.value = rounded
        _tireWidthCmStr.value = rounded.toString()
        invalidateSpeed()
        if (_capturedBytes.value != null) {
            runAnalysis()
        }
    }

    fun setCalibrationCardArea(area: Double) {
        _calibrationCardAreaCm2.value = area
        invalidateSpeed()
    }

    fun setGpsAutoTagging(enabled: Boolean) {
        _gpsAutoTaggingEnabled.value = enabled
    }

    fun resetSettingsToDefault() {
        _darkThreshold.value = 85.0
        _defaultRoadCondition.value = "Dry Asphalt"
        _standardTireWidthCm.value = 20.0
        _calibrationCardAreaCm2.value = 400.0
        _gpsAutoTaggingEnabled.value = true
        updateRoadCondition("Dry Asphalt", 0.75)
        _tireWidthCmStr.value = "20.0"
    }

    private fun invalidateSpeed() {
        _speedKmh.value = null
        _speedError.value = null
    }

    fun runAnalysis() {
        val bytes = _capturedBytes.value ?: return
        val tireWidth = _tireWidthCmStr.value.toDoubleOrNull() ?: _standardTireWidthCm.value

        viewModelScope.launch {
            _isAnalyzing.value = true
            _analysisError.value = null
            invalidateSpeed()

            val result = ChaquopyManager.analyzeImage(getApplication(), bytes, tireWidth)
            _isAnalyzing.value = false

            if (result.success) {
                _analysisResult.value = result
            } else {
                _analysisError.value = result.errorMessage ?: "Analysis failed."
            }
        }
    }

    fun calculateSpeed() {
        val analysis = _analysisResult.value
        if (analysis == null || !analysis.success) {
            _speedError.value = "Perform image analysis first."
            return
        }

        val friction = _frictionCoeffStr.value.toDoubleOrNull()
        if (friction == null || friction < 0.10 || friction > 1.20) {
            _speedError.value = "Friction coefficient must be between 0.10 and 1.20."
            return
        }

        viewModelScope.launch {
            val res = ChaquopyManager.calculateSpeed(getApplication(), analysis.skidLengthM, friction)
            if (res.success) {
                _speedKmh.value = res.speedKmh
                _speedError.value = null
            } else {
                _speedError.value = res.errorMessage ?: "Calculation error."
            }
        }
    }

    fun saveCase(onSuccess: () -> Unit) {
        val analysis = _analysisResult.value ?: return
        val speed = _speedKmh.value ?: return
        val friction = _frictionCoeffStr.value.toDoubleOrNull() ?: 0.75
        val tireWidth = _tireWidthCmStr.value.toDoubleOrNull() ?: _standardTireWidthCm.value

        viewModelScope.launch {
            _isSaving.value = true
            val app = getApplication<Application>()

            var maskPath = ""
            if (analysis.maskBitmap != null) {
                val file = ImageUtils.saveBitmapToFile(app, analysis.maskBitmap, "mask_${System.currentTimeMillis()}.png")
                maskPath = file.absolutePath
            }

            val gps = if (_gpsAutoTaggingEnabled.value) {
                LocationHelper.getCurrentLocation(app)
            } else null

            val entity = SkidCaseEntity(
                caseTitle = _caseTitle.value.ifBlank { "Case #${System.currentTimeMillis() % 100}" },
                timestamp = System.currentTimeMillis(),
                roadCondition = _roadCondition.value,
                frictionCoeff = friction,
                tireWidthCm = tireWidth,
                skidLengthM = analysis.skidLengthM,
                estimatedSpeedKmh = speed,
                latitude = gps?.first,
                longitude = gps?.second,
                maskImagePath = maskPath,
            )

            dao.insertCase(entity)
            _isSaving.value = false
            onSuccess()
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateFilterCondition(condition: String) {
        _selectedFilterCondition.value = condition
    }

    fun deleteCase(caseEntity: SkidCaseEntity) {
        viewModelScope.launch {
            dao.deleteCase(caseEntity)
        }
    }
}