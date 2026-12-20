package om.edu.unizwa.aiac.crashtrace.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import om.edu.unizwa.aiac.crashtrace.ui.MainViewModel
import om.edu.unizwa.aiac.crashtrace.ui.theme.AmberAccent
import om.edu.unizwa.aiac.crashtrace.ui.theme.CyanPrimary
import om.edu.unizwa.aiac.crashtrace.util.ImageUtils
import java.io.File

@Composable
fun CaptureScreen(
    viewModel: MainViewModel,
    onNavigateToAnalysis: () -> Unit,
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA,
            ) == PackageManager.PERMISSION_GRANTED,
        )
    }
    var showPermissionRationale by remember { mutableStateOf(!hasCameraPermission) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { isGranted ->
        hasCameraPermission = isGranted
    }

    if (showPermissionRationale && !hasCameraPermission) {
        AlertDialog(
            onDismissRequest = { showPermissionRationale = false },
            title = { Text("Camera Permission Needed") },
            text = { Text("CrashTrace needs access to your camera to photograph tire skid marks and the 20x20 cm yellow reference card for speed estimation.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPermissionRationale = false
                        permissionLauncher.launch(Manifest.permission.CAMERA)
                    },
                ) {
                    Text("Allow Camera")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionRationale = false }) {
                    Text("Not Now")
                }
            },
        )
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri ->
        uri?.let {
            val inputStream = context.contentResolver.openInputStream(it)
            val tempFile = File.createTempFile("gallery_pick_", ".jpg", context.cacheDir)
            tempFile.outputStream().use { out -> inputStream?.copyTo(out) }
            val bitmap = ImageUtils.decodeAndRotateBitmap(tempFile)
            if (bitmap != null) {
                viewModel.onImageCaptured(bitmap)
                viewModel.runAnalysis()
                onNavigateToAnalysis()
            }
        }
    }

    if (!hasCameraPermission) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = CyanPrimary,
                            modifier = Modifier.size(64.dp),
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Camera Permission Required",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "CrashTrace requires camera access to capture tire skid marks and calibration cards.",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CyanPrimary),
                        ) {
                            Text("Grant Permission", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    } else {
        CameraPreviewContent(
            context = context,
            onPhotoCaptured = { bitmap ->
                viewModel.onImageCaptured(bitmap)
                viewModel.runAnalysis()
                onNavigateToAnalysis()
            },
            onPickFromGallery = { galleryLauncher.launch("image/*") },
        )
    }
}

@Composable
private fun CameraPreviewContent(
    context: Context,
    onPhotoCaptured: (Bitmap) -> Unit,
    onPickFromGallery: () -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var imageCapture: ImageCapture? by remember { mutableStateOf(null) }
    var isCapturing by remember { mutableStateOf(false) }

    val previewView = remember { PreviewView(context) }

    DisposableEffect(lifecycleOwner) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        val listener = Runnable {
            try {
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val capture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .build()
                imageCapture = capture

                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    preview,
                    capture,
                )
            } catch (_: Exception) {
            }
        }
        cameraProviderFuture.addListener(listener, executor)

        onDispose {
            try {
                val cameraProvider = cameraProviderFuture.get()
                cameraProvider.unbindAll()
            } catch (_: Exception) {
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize(),
        )

        // Top Yellow/Amber Pill Badge: "CALIBRATED • 20x20 CM" (Matching Screen 1 Mockup)
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 44.dp)
                .background(Color(0xFFFEF3C7), RoundedCornerShape(16.dp))
                .border(1.dp, AmberAccent, RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 6.dp),
        ) {
            Text(
                text = "CALIBRATED • 20x20 CM",
                color = Color(0xFFD97706),
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp,
            )
        }

        // Target Reticle Overlay: Cyan Corners + Yellow Crosshair Center
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f - 40f
            val boxSize = w * 0.44f
            val half = boxSize / 2f

            val left = cx - half
            val top = cy - half
            val right = cx + half
            val bottom = cy + half
            val cornerLen = 32f
            val strokeW = 5f

            val cyan = CyanPrimary

            // Top-Left Corner
            drawLine(cyan, Offset(left, top), Offset(left + cornerLen, top), strokeWidth = strokeW)
            drawLine(cyan, Offset(left, top), Offset(left, top + cornerLen), strokeWidth = strokeW)

            // Top-Right Corner
            drawLine(cyan, Offset(right, top), Offset(right - cornerLen, top), strokeWidth = strokeW)
            drawLine(cyan, Offset(right, top), Offset(right, top + cornerLen), strokeWidth = strokeW)

            // Bottom-Left Corner
            drawLine(cyan, Offset(left, bottom), Offset(left + cornerLen, bottom), strokeWidth = strokeW)
            drawLine(cyan, Offset(left, bottom), Offset(left, bottom - cornerLen), strokeWidth = strokeW)

            // Bottom-Right Corner
            drawLine(cyan, Offset(right, bottom), Offset(right - cornerLen, bottom), strokeWidth = strokeW)
            drawLine(cyan, Offset(right, bottom), Offset(right, bottom - cornerLen), strokeWidth = strokeW)

            // Center Target Crosshair & Circle
            drawCircle(cyan, radius = 30f, center = Offset(cx, cy), style = Stroke(width = 3f))
            drawLine(AmberAccent, Offset(cx - 15f, cy), Offset(cx + 15f, cy), strokeWidth = 3f)
            drawLine(AmberAccent, Offset(cx, cy - 15f), Offset(cx, cy + 15f), strokeWidth = 3f)
        }

        // Bottom Controls Row: Switch Camera (Left) | Large Golden Shutter (Center) | Gallery (Right)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 36.dp, start = 32.dp, end = 32.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Camera Switch Button (White Rounded Square)
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(Color.White.copy(alpha = 0.9f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                IconButton(onClick = {}) {
                    Icon(
                        imageVector = Icons.Default.Cameraswitch,
                        contentDescription = "Camera",
                        tint = Color.Black,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            // Large Golden Glowing Shutter Button (Center)
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(Color(0xFFFEF08A), CircleShape)
                    .border(4.dp, AmberAccent, CircleShape)
                    .padding(6.dp)
                    .background(AmberAccent, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                IconButton(
                    onClick = {
                        val capture = imageCapture ?: return@IconButton
                        isCapturing = true
                        val photoFile = File.createTempFile("crashtrace_photo_", ".jpg", context.cacheDir)
                        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

                        capture.takePicture(
                            outputOptions,
                            ContextCompat.getMainExecutor(context),
                            object : ImageCapture.OnImageSavedCallback {
                                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                                    isCapturing = false
                                    val bitmap = ImageUtils.decodeAndRotateBitmap(photoFile)
                                    if (bitmap != null) {
                                        onPhotoCaptured(bitmap)
                                    }
                                }

                                override fun onError(exception: ImageCaptureException) {
                                    isCapturing = false
                                }
                            },
                        )
                    },
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Icon(
                        imageVector = Icons.Default.Camera,
                        contentDescription = "Shutter",
                        tint = Color.Black,
                        modifier = Modifier.size(34.dp),
                    )
                }
            }

            // Gallery Picker Button (White Rounded Square)
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(Color.White.copy(alpha = 0.9f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                IconButton(onClick = onPickFromGallery) {
                    Icon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = "Gallery",
                        tint = Color.Black,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}