package com.example.ui.screens

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.ColorMatrix as AndroidColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.view.ViewGroup
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.ui.theme.ArcticBorder
import com.example.ui.theme.ArcticCardElevated
import com.example.ui.theme.ArcticCardSurface
import com.example.ui.theme.ArcticMidnight
import com.example.ui.theme.AuroraContainer
import com.example.ui.theme.AuroraTeal
import com.example.ui.theme.CranberryRed
import com.example.ui.theme.FrostCream
import com.example.ui.theme.FrostSoft
import com.example.ui.theme.LanternGold
import com.example.ui.theme.LanternGoldContainer
import com.example.util.SoundEffectsManager
import java.io.File
import java.io.FileOutputStream
import kotlin.math.roundToInt

private const val TAG = "PhotoBooth"

enum class FestiveFilter(val label: String, val matrixValues: FloatArray?) {
    CLASSIC("Κλασικό", null),
    WARM_GOLD("Χρυσό Φως", floatArrayOf(
        1.12f, 0f, 0f, 0f, 18f,
        0f, 1.03f, 0f, 0f, 8f,
        0f, 0f, 0.86f, 0f, -8f,
        0f, 0f, 0f, 1f, 0f
    )),
    ARCTIC("Αρκτικό", floatArrayOf(
        0.88f, 0f, 0f, 0f, -6f,
        0f, 1.02f, 0f, 0f, 8f,
        0f, 0f, 1.18f, 0f, 22f,
        0f, 0f, 0f, 1f, 0f
    )),
    CRANBERRY("Γιορτινό", floatArrayOf(
        1.16f, 0f, 0f, 0f, 14f,
        0f, 0.90f, 0f, 0f, -6f,
        0f, 0f, 0.96f, 0f, 4f,
        0f, 0f, 0f, 1f, 0f
    )),
    VINTAGE("Νοσταλγία", floatArrayOf(
        0.393f, 0.769f, 0.189f, 0f, 0f,
        0.349f, 0.686f, 0.168f, 0f, 0f,
        0.272f, 0.534f, 0.131f, 0f, 0f,
        0f, 0f, 0f, 1f, 0f
    ))
}

enum class FestiveFrame(val label: String) {
    LIGHTS("Φωτάκια"),
    RIBBON("Κορδέλα"),
    GREETING("Χρόνια Πολλά!"),
    NONE("Χωρίς")
}

private data class PlacedSticker(
    val id: Int,
    val emoji: String,
    var xFraction: Float,
    var yFraction: Float
)

@Composable
fun PhotoBoothScreen(
    sound: SoundEffectsManager,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var useLiveCamera by remember { mutableStateOf(false) }
    var useFrontCamera by remember { mutableStateOf(true) }
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var selectedFilter by remember { mutableStateOf(FestiveFilter.CLASSIC) }
    var selectedFrame by remember { mutableStateOf(FestiveFrame.LIGHTS) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    val stickers = remember { mutableStateListOf<PlacedSticker>() }
    var nextStickerId by remember { mutableIntStateOf(0) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }

    val stickerChoices = remember {
        listOf("🎅", "🎄", "🦌", "⭐", "🎁", "❄️", "🔔", "🎀", "⛄", "✨")
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (granted) {
            selectedBitmap = null
            useLiveCamera = true
            sound.playTap()
        } else {
            statusMessage = "Χωρίς άδεια κάμερας, μπορείς να διαλέξεις φωτογραφία ή το εορταστικό φόντο!"
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val bmp = BitmapFactory.decodeStream(stream)
                    if (bmp != null) {
                        selectedBitmap = bmp
                        useLiveCamera = false
                        statusMessage = "Η φωτογραφία φορτώθηκε! Πρόσθεσε αυτοκόλλητα ✨"
                        sound.playSparkle()
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load picked photo", e)
                statusMessage = "Δεν ήταν δυνατό το άνοιγμα της φωτογραφίας."
            }
        }
    }

    fun getEffectiveBaseBitmap(): Bitmap {
        return selectedBitmap ?: BitmapFactory.decodeResource(context.resources, R.drawable.img_holiday_frame)
    }

    fun saveAndOrShare(share: Boolean) {
        val base = getEffectiveBaseBitmap()
        val composed = composeFestiveBitmap(base, selectedFilter, selectedFrame, stickers.toList())
        sound.playShutter()
        if (share) {
            try {
                val dir = File(context.cacheDir, "shared_photos").apply { mkdirs() }
                val outFile = File(dir, "santa_booth_${System.currentTimeMillis()}.jpg")
                FileOutputStream(outFile).use { out ->
                    composed.compress(Bitmap.CompressFormat.JPEG, 92, out)
                }
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/jpeg"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_TEXT, "Χρόνια Πολλά από τον Βόρειο Πόλο! 🎄🎅")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Κοινοποίηση φωτογραφίας"))
            } catch (e: Exception) {
                Log.e(TAG, "Share failed", e)
                statusMessage = "Σφάλμα κοινοποίησης: ${e.localizedMessage}"
            }
        } else {
            val ok = saveBitmapToGallery(context, composed)
            statusMessage = if (ok) "Αποθηκεύτηκε στη Συλλογή! 🎉" else "Αποτυχία αποθήκευσης."
            if (ok) sound.playVictory()
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Photo Booth 📸",
                        style = MaterialTheme.typography.headlineLarge,
                        color = FrostCream
                    )
                    Text(
                        text = "Βγάλε γιορτινή φωτογραφία με φίλτρα & αυτοκόλλητα!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = FrostSoft
                    )
                }
                if (stickers.isNotEmpty()) {
                    IconButton(onClick = {
                        stickers.clear()
                        sound.playTap()
                    }) {
                        Icon(Icons.Filled.Clear, contentDescription = "Καθαρισμός αυτοκόλλητων", tint = FrostSoft)
                    }
                }
            }
        }

        // Photo Stage
        item {
            val colorFilter = selectedFilter.matrixValues?.let { ColorFilter.colorMatrix(ColorMatrix(it)) }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 4.2f)
                    .clip(RoundedCornerShape(26.dp))
                    .background(ArcticCardSurface)
                    .border(2.dp, LanternGold.copy(alpha = 0.45f), RoundedCornerShape(26.dp))
            ) {
                val boxW = constraints.maxWidth.toFloat()
                val boxH = constraints.maxHeight.toFloat()
                val density = LocalDensity.current

                if (useLiveCamera && hasCameraPermission) {
                    CameraPreviewView(
                        lifecycleOwner = lifecycleOwner,
                        useFrontCamera = useFrontCamera,
                        onImageCaptureReady = { imageCapture = it },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    val bmp = selectedBitmap
                    if (bmp != null) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Επιλεγμένη φωτογραφία",
                            contentScale = ContentScale.Crop,
                            colorFilter = colorFilter,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.img_holiday_frame),
                            contentDescription = "Εορταστικό φόντο",
                            contentScale = ContentScale.Crop,
                            colorFilter = colorFilter,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // Frame Overlay
                FestiveFrameOverlay(frame = selectedFrame, modifier = Modifier.fillMaxSize())

                // Draggable stickers
                stickers.forEachIndexed { idx, sticker ->
                    val stickerPx = with(density) { 54.dp.toPx() }
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (sticker.xFraction * boxW - stickerPx / 2f).roundToInt(),
                                    (sticker.yFraction * boxH - stickerPx / 2f).roundToInt()
                                )
                            }
                            .size(54.dp)
                            .pointerInput(sticker.id) {
                                detectDragGestures { change, drag ->
                                    change.consume()
                                    val updated = stickers[idx].copy(
                                        xFraction = (stickers[idx].xFraction + drag.x / boxW).coerceIn(0.06f, 0.94f),
                                        yFraction = (stickers[idx].yFraction + drag.y / boxH).coerceIn(0.06f, 0.94f)
                                    )
                                    stickers[idx] = updated
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = sticker.emoji, fontSize = 42.sp)
                    }
                }

                // Camera flip button when live camera active
                if (useLiveCamera && hasCameraPermission) {
                    IconButton(
                        onClick = {
                            useFrontCamera = !useFrontCamera
                            sound.playTap()
                        },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .background(ArcticMidnight.copy(alpha = 0.7f), CircleShape)
                            .testTag("switch_camera_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Cameraswitch,
                            contentDescription = stringResource(R.string.cd_switch_camera),
                            tint = FrostCream
                        )
                    }
                }
            }
        }

        // Source Controls (Camera, Snap, Gallery)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        if (!hasCameraPermission) {
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        } else if (!useLiveCamera) {
                            selectedBitmap = null
                            useLiveCamera = true
                            sound.playTap()
                        } else {
                            val cap = imageCapture ?: return@Button
                            cap.takePicture(
                                ContextCompat.getMainExecutor(context),
                                object : ImageCapture.OnImageCapturedCallback() {
                                    override fun onCaptureSuccess(image: ImageProxy) {
                                        val bmp = image.toBitmap()
                                        val rot = image.imageInfo.rotationDegrees.toFloat()
                                        val rotated = if (rot != 0f) {
                                            val m = Matrix().apply {
                                                postRotate(rot)
                                                if (useFrontCamera) postScale(-1f, 1f)
                                            }
                                            Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, true)
                                        } else bmp
                                        selectedBitmap = rotated
                                        useLiveCamera = false
                                        image.close()
                                        sound.playShutter()
                                        statusMessage = "Τέλεια λήψη! Πρόσθεσε φίλτρα & αυτοκόλλητα ✨"
                                    }

                                    override fun onError(exc: ImageCaptureException) {
                                        Log.e(TAG, "Capture error", exc)
                                        statusMessage = "Σφάλμα κάμερας. Δοκίμασε επιλογή φωτογραφίας!"
                                    }
                                }
                            )
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (useLiveCamera) CranberryRed else LanternGold,
                        contentColor = if (useLiveCamera) FrostCream else ArcticMidnight
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("photo_camera_button")
                ) {
                    Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (useLiveCamera) "Λήψη!" else "Κάμερα")
                }

                Button(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ArcticCardElevated,
                        contentColor = FrostCream
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("photo_picker_button")
                ) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Συλλογή")
                }
            }
        }

        // Stickers Picker
        item {
            Text("Αυτοκόλλητα (σύρε πάνω στη φωτογραφία)", style = MaterialTheme.typography.titleSmall, color = FrostCream)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(stickerChoices) { emoji ->
                    Surface(
                        onClick = {
                            stickers.add(
                                PlacedSticker(
                                    id = nextStickerId++,
                                    emoji = emoji,
                                    xFraction = 0.35f + (nextStickerId % 4) * 0.1f,
                                    yFraction = 0.30f + (nextStickerId % 3) * 0.12f
                                )
                            )
                            sound.playTap()
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = ArcticCardSurface,
                        modifier = Modifier
                            .size(52.dp)
                            .border(1.dp, ArcticBorder, RoundedCornerShape(16.dp))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = emoji, fontSize = 26.sp)
                        }
                    }
                }
            }
        }

        // Filters Picker
        item {
            Text("Φίλτρα", style = MaterialTheme.typography.titleSmall, color = FrostCream)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(FestiveFilter.entries) { filter ->
                    val selected = filter == selectedFilter
                    Surface(
                        onClick = {
                            selectedFilter = filter
                            sound.playTap()
                        },
                        shape = RoundedCornerShape(50),
                        color = if (selected) LanternGold else ArcticCardSurface,
                        modifier = Modifier.border(1.dp, if (selected) LanternGold else ArcticBorder, RoundedCornerShape(50))
                    ) {
                        Text(
                            text = filter.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) ArcticMidnight else FrostCream,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }

        // Frames Picker
        item {
            Text("Κορνίζα", style = MaterialTheme.typography.titleSmall, color = FrostCream)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(FestiveFrame.entries) { frame ->
                    val selected = frame == selectedFrame
                    Surface(
                        onClick = {
                            selectedFrame = frame
                            sound.playTap()
                        },
                        shape = RoundedCornerShape(50),
                        color = if (selected) CranberryRed else ArcticCardSurface,
                        modifier = Modifier.border(1.dp, if (selected) CranberryRed else ArcticBorder, RoundedCornerShape(50))
                    ) {
                        Text(
                            text = frame.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = FrostCream,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }

        // Save / Share Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { saveAndOrShare(share = false) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AuroraTeal,
                        contentColor = ArcticMidnight
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("save_photo_button")
                ) {
                    Icon(Icons.Filled.SaveAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Αποθήκευση", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { saveAndOrShare(share = true) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LanternGold,
                        contentColor = ArcticMidnight
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("share_photo_button")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Κοινοποίηση", fontWeight = FontWeight.Bold)
                }
            }
        }

        statusMessage?.let { msg ->
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AuroraContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, AuroraTeal.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = FrostCream,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun CameraPreviewView(
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    useFrontCamera: Boolean,
    onImageCaptureReady: (ImageCapture) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val previewView = remember {
        PreviewView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    DisposableEffect(useFrontCamera) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        val listener = Runnable {
            try {
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                val capture = ImageCapture.Builder().build()
                onImageCaptureReady(capture)
                val selector = if (useFrontCamera) CameraSelector.DEFAULT_FRONT_CAMERA else CameraSelector.DEFAULT_BACK_CAMERA
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview, capture)
            } catch (e: Exception) {
                Log.e(TAG, "CameraX bind failed", e)
            }
        }
        cameraProviderFuture.addListener(listener, executor)
        onDispose {
            try {
                cameraProviderFuture.get().unbindAll()
            } catch (_: Exception) {
            }
        }
    }

    AndroidView(factory = { previewView }, modifier = modifier)
}

@Composable
private fun FestiveFrameOverlay(frame: FestiveFrame, modifier: Modifier = Modifier) {
    when (frame) {
        FestiveFrame.NONE -> Unit
        FestiveFrame.LIGHTS -> {
            Canvas(modifier = modifier) {
                val colors = listOf(LanternGold, CranberryRed, AuroraTeal, FrostCream)
                val countX = 8
                for (i in 0..countX) {
                    val x = size.width * (i.toFloat() / countX)
                    val c = colors[i % colors.size]
                    drawCircle(color = c.copy(alpha = 0.45f), radius = 14.dp.toPx(), center = Offset(x, 14.dp.toPx()))
                    drawCircle(color = c, radius = 6.dp.toPx(), center = Offset(x, 14.dp.toPx()))
                    drawCircle(color = c.copy(alpha = 0.45f), radius = 14.dp.toPx(), center = Offset(x, size.height - 14.dp.toPx()))
                    drawCircle(color = c, radius = 6.dp.toPx(), center = Offset(x, size.height - 14.dp.toPx()))
                }
            }
        }
        FestiveFrame.RIBBON -> {
            Canvas(modifier = modifier) {
                drawRect(
                    color = CranberryRed,
                    style = Stroke(width = 16.dp.toPx())
                )
                drawRect(
                    color = LanternGold,
                    style = Stroke(width = 3.dp.toPx())
                )
            }
        }
        FestiveFrame.GREETING -> {
            Box(modifier = modifier) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(listOf(Color.Transparent, ArcticMidnight.copy(alpha = 0.88f)))
                        )
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "✨ Καλά Χριστούγεννα! ✨",
                        style = MaterialTheme.typography.headlineMedium,
                        color = LanternGold
                    )
                }
            }
        }
    }
}

private fun composeFestiveBitmap(
    base: Bitmap,
    filter: FestiveFilter,
    frame: FestiveFrame,
    stickers: List<PlacedSticker>
): Bitmap {
    val size = 1080
    val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(out)

    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    filter.matrixValues?.let {
        paint.colorFilter = ColorMatrixColorFilter(AndroidColorMatrix(it))
    }

    // Center-crop base into square
    val scale = maxOf(size.toFloat() / base.width, size.toFloat() / base.height)
    val drawW = base.width * scale
    val drawH = base.height * scale
    val left = (size - drawW) / 2f
    val top = (size - drawH) / 2f
    canvas.drawBitmap(base, null, RectF(left, top, left + drawW, top + drawH), paint)

    // Draw frame
    when (frame) {
        FestiveFrame.LIGHTS -> {
            val lightColors = intArrayOf(
                AndroidColor.rgb(255, 209, 102),
                AndroidColor.rgb(224, 62, 82),
                AndroidColor.rgb(56, 211, 159),
                AndroidColor.WHITE
            )
            val lp = Paint(Paint.ANTI_ALIAS_FLAG)
            for (i in 0..8) {
                val x = size * (i / 8f)
                lp.color = lightColors[i % lightColors.size]
                canvas.drawCircle(x, 38f, 18f, lp)
                canvas.drawCircle(x, size - 38f, 18f, lp)
            }
        }
        FestiveFrame.RIBBON -> {
            val bp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 42f
                color = AndroidColor.rgb(224, 62, 82)
            }
            canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), bp)
            bp.strokeWidth = 8f
            bp.color = AndroidColor.rgb(255, 209, 102)
            canvas.drawRect(22f, 22f, size - 22f, size - 22f, bp)
        }
        FestiveFrame.GREETING -> {
            val bg = Paint().apply { color = AndroidColor.argb(190, 9, 22, 40) }
            canvas.drawRect(0f, size - 150f, size.toFloat(), size.toFloat(), bg)
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.rgb(255, 209, 102)
                textSize = 64f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            canvas.drawText("Καλά Χριστούγεννα!", size / 2f, size - 58f, tp)
        }
        FestiveFrame.NONE -> Unit
    }

    // Draw stickers
    val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 140f
        textAlign = Paint.Align.CENTER
    }
    for (s in stickers) {
        val x = s.xFraction * size
        val y = s.yFraction * size + 46f
        canvas.drawText(s.emoji, x, y, sp)
    }
    return out
}

private fun saveBitmapToGallery(context: Context, bitmap: Bitmap): Boolean {
    return try {
        val filename = "SantaBooth_${System.currentTimeMillis()}.jpg"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/SantaTracker")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: return false
        context.contentResolver.openOutputStream(uri)?.use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            context.contentResolver.update(uri, values, null, null)
        }
        true
    } catch (e: Exception) {
        Log.e(TAG, "Failed to save to MediaStore", e)
        false
    }
}
