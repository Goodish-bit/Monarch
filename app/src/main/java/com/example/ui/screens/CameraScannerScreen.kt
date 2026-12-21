package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FlashOff
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.FlipCameraAndroid
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.chess.BoardTheme
import com.example.chess.Piece
import com.example.chess.PieceColor
import com.example.chess.PieceCustomization
import com.example.chess.PieceType
import com.example.data.BoardScanResult
import com.example.data.BoardScanUiState
import com.example.ui.components.ChessBoardView
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassPillButton
import com.example.ui.components.HorizontalEvalBar
import com.example.ui.components.drawChessPiece
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalGlassTokens
import com.example.util.PgnExporter
import com.example.util.getLocalAppCheckDebugToken

private const val TAG = "CameraScannerScreen"

@Composable
fun CameraScannerScreen(
    scanState: BoardScanUiState,
    boardTheme: BoardTheme,
    pieceCustomization: PieceCustomization,
    offlineMode: Boolean,
    onAnalyzePhoto: (Bitmap, PieceColor, Boolean) -> Unit,
    onResetScan: () -> Unit,
    onOpenInAnalysis: (String) -> Unit,
    onBack: () -> Unit,
    onNotify: (String) -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val glass = LocalGlassTokens.current
    var sideToMove by remember { mutableStateOf(PieceColor.WHITE) }
    var whiteAtBottom by remember { mutableStateOf(true) }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var torchEnabled by remember { mutableStateOf(false) }
    var showSetupDialog by remember { mutableStateOf(false) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val bitmap = decodeUriToBitmap(context, uri)
            if (bitmap != null) {
                capturedBitmap = bitmap
                onAnalyzePhoto(bitmap, sideToMove, whiteAtBottom)
            } else {
                onNotify("Could not load selected image.")
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }

    LaunchedEffect(torchEnabled, boundCamera) {
        runCatching { boundCamera?.cameraControl?.enableTorch(torchEnabled) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Minimalist top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            onResetScan()
                            onBack()
                        },
                        modifier = Modifier.testTag("camera_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Column {
                        Text(
                            text = "Board Scanner",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = if (sideToMove == PieceColor.WHITE) "Finding best move for White"
                            else "Finding best move for Black",
                            style = MaterialTheme.typography.labelSmall,
                            color = glass.subtleText
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (scanState is BoardScanUiState.Idle && hasCameraPermission) {
                        IconButton(
                            onClick = { torchEnabled = !torchEnabled },
                            modifier = Modifier.testTag("camera_torch_toggle")
                        ) {
                            Icon(
                                imageVector = if (torchEnabled) Icons.Outlined.FlashOn else Icons.Outlined.FlashOff,
                                contentDescription = if (torchEnabled) "Turn flash off" else "Turn flash on",
                                tint = if (torchEnabled) MaterialTheme.colorScheme.secondary else Color.White
                            )
                        }
                    }
                    IconButton(
                        onClick = { whiteAtBottom = !whiteAtBottom },
                        modifier = Modifier.testTag("camera_flip_orientation")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FlipCameraAndroid,
                            contentDescription = "Flip board orientation",
                            tint = if (whiteAtBottom) Color.White else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            when (scanState) {
                BoardScanUiState.Idle -> {
                    CameraIdleContent(
                        hasCameraPermission = hasCameraPermission,
                        sideToMove = sideToMove,
                        whiteAtBottom = whiteAtBottom,
                        offlineMode = offlineMode,
                        imageCapture = imageCapture,
                        onCameraBound = { boundCamera = it },
                        onSideChange = { sideToMove = it },
                        onOrientationToggle = { whiteAtBottom = !whiteAtBottom },
                        onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                        onCapture = {
                            if (offlineMode) {
                                showSetupDialog = true
                                return@CameraIdleContent
                            }
                            captureBitmapFromCamera(
                                context = context,
                                imageCapture = imageCapture,
                                onSuccess = { bmp ->
                                    torchEnabled = false
                                    capturedBitmap = bmp
                                    onAnalyzePhoto(bmp, sideToMove, whiteAtBottom)
                                },
                                onError = { msg -> onNotify(msg) }
                            )
                        },
                        onPickFromGallery = {
                            if (offlineMode) {
                                showSetupDialog = true
                                return@CameraIdleContent
                            }
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onOpenSetupGuide = { showSetupDialog = true }
                    )
                }

                BoardScanUiState.Analyzing -> {
                    AnalyzingScanContent(bitmap = capturedBitmap, sideToMove = sideToMove)
                }

                is BoardScanUiState.Success -> {
                    ScanResultContent(
                        result = scanState.result,
                        capturedBitmap = capturedBitmap,
                        boardTheme = boardTheme,
                        pieceCustomization = pieceCustomization,
                        onCopyFen = {
                            PgnExporter.copyToClipboard(context, "Monarch FEN", scanState.result.fen)
                            onNotify("FEN copied to clipboard.")
                        },
                        onOpenInAnalysis = {
                            onOpenInAnalysis(scanState.result.fen)
                        },
                        onScanAgain = {
                            capturedBitmap = null
                            onResetScan()
                        }
                    )
                }

                is BoardScanUiState.Error -> {
                    val isAppCheckError = scanState.message.contains("App Check", ignoreCase = true)
                    val localDebugToken = remember(isAppCheckError) {
                        if (isAppCheckError) getLocalAppCheckDebugToken(context) else null
                    }
                    ScanErrorContent(
                        message = scanState.message,
                        bitmap = capturedBitmap,
                        appCheckDebugToken = localDebugToken,
                        onCopyDebugToken = { token ->
                            PgnExporter.copyToClipboard(context, "App Check Debug Token", token)
                            onNotify("Debug token copied! Add it in Firebase App Check.")
                        },
                        onRetry = {
                            val bmp = capturedBitmap
                            if (bmp != null && !offlineMode) {
                                onAnalyzePhoto(bmp, sideToMove, whiteAtBottom)
                            } else {
                                capturedBitmap = null
                                onResetScan()
                            }
                        },
                        onScanAgain = {
                            capturedBitmap = null
                            onResetScan()
                        },
                        onPickAnother = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                }
            }
        }

        if (showSetupDialog) {
            OfflineScannerSetupDialog(
                onCopySecretName = {
                    PgnExporter.copyToClipboard(context, "Secret Name", "GOOGLE_SERVICES_JSON")
                    onNotify("Copied GOOGLE_SERVICES_JSON")
                },
                onDismiss = { showSetupDialog = false }
            )
        }
    }
}

@Composable
private fun CameraIdleContent(
    hasCameraPermission: Boolean,
    sideToMove: PieceColor,
    whiteAtBottom: Boolean,
    offlineMode: Boolean,
    imageCapture: ImageCapture,
    onCameraBound: (Camera?) -> Unit,
    onSideChange: (PieceColor) -> Unit,
    onOrientationToggle: () -> Unit,
    onRequestPermission: () -> Unit,
    onCapture: () -> Unit,
    onPickFromGallery: () -> Unit,
    onOpenSetupGuide: () -> Unit
) {
    val glass = LocalGlassTokens.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (offlineMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF16161B))
                    .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenSetupGuide)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Offline APK · Firebase setup needed",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "How to fix",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        // Square viewfinder with unobstructed orientation label above the board
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (hasCameraPermission) {
                Box(
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF16161B))
                        .border(1.dp, Color(0xFF26262E), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (whiteAtBottom) "Align 8×8 grid · White at bottom" else "Align 8×8 grid · Black at bottom",
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.subtleText
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF0E0E11))
                    .border(1.dp, Color(0xFF26262E), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (hasCameraPermission) {
                    CameraPreviewView(
                        imageCapture = imageCapture,
                        onCameraBound = onCameraBound,
                        modifier = Modifier.fillMaxSize()
                    )
                    BoardAlignmentGridOverlay(modifier = Modifier.fillMaxSize())
                } else {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CameraAlt,
                            contentDescription = null,
                            tint = glass.subtleText,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "Camera Access Needed",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = "Allow camera access to scan your physical chessboard, or choose a photo from your gallery.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.subtleText,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onRequestPermission,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Enable Camera")
                        }
                    }
                }
            }
        }

        // Minimalist bottom HUD controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassPillButton(
                    text = "White to move",
                    selected = sideToMove == PieceColor.WHITE,
                    onClick = { onSideChange(PieceColor.WHITE) },
                    modifier = Modifier.weight(1f)
                )
                GlassPillButton(
                    text = "Black to move",
                    selected = sideToMove == PieceColor.BLACK,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    onClick = { onSideChange(PieceColor.BLACK) },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Gallery Picker button
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onPickFromGallery)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("camera_gallery_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhotoLibrary,
                        contentDescription = "Pick chessboard photo",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("Gallery", style = MaterialTheme.typography.labelSmall, color = glass.subtleText)
                }

                // Minimalist shutter button
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .border(2.5.dp, Color.White, CircleShape)
                        .clickable(enabled = hasCameraPermission, onClick = onCapture)
                        .padding(6.dp)
                        .testTag("camera_capture_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(if (hasCameraPermission) Color.White else Color(0xFF3F3F46))
                    )
                }

                // Orientation toggle button
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOrientationToggle)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FlipCameraAndroid,
                        contentDescription = "Switch bottom color",
                        tint = if (whiteAtBottom) Color.White else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        if (whiteAtBottom) "W Bottom" else "B Bottom",
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.subtleText
                    )
                }
            }
        }
    }
}

@Composable
private fun CameraPreviewView(
    imageCapture: ImageCapture,
    onCameraBound: (Camera?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    DisposableEffect(lifecycleOwner) {
        val future = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        var providerRef: ProcessCameraProvider? = null
        future.addListener({
            runCatching {
                val provider = future.get()
                providerRef = provider
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                provider.unbindAll()
                val camera = provider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageCapture
                )
                onCameraBound(camera)
            }.onFailure { e ->
                Log.e(TAG, "Failed to bind CameraX preview", e)
            }
        }, executor)

        onDispose {
            onCameraBound(null)
            runCatching { providerRef?.unbindAll() }
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}

@Composable
private fun BoardAlignmentGridOverlay(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val pad = size.width * 0.06f
        val boardSize = size.width - pad * 2f
        val cell = boardSize / 8f
        val gridColor = Color.White.copy(alpha = 0.24f)
        val cornerColor = Color(0xFF22C55E)

        // Subtle 8x8 internal guide lines
        for (i in 1..7) {
            val offset = pad + i * cell
            drawLine(
                color = gridColor,
                start = Offset(offset, pad),
                end = Offset(offset, pad + boardSize),
                strokeWidth = 1.5f
            )
            drawLine(
                color = gridColor,
                start = Offset(pad, offset),
                end = Offset(pad + boardSize, offset),
                strokeWidth = 1.5f
            )
        }

        // Minimalist corner brackets
        val len = boardSize * 0.085f
        val stroke = 5f
        // Top-left
        drawLine(cornerColor, Offset(pad, pad), Offset(pad + len, pad), stroke)
        drawLine(cornerColor, Offset(pad, pad), Offset(pad, pad + len), stroke)
        // Top-right
        drawLine(cornerColor, Offset(pad + boardSize, pad), Offset(pad + boardSize - len, pad), stroke)
        drawLine(cornerColor, Offset(pad + boardSize, pad), Offset(pad + boardSize, pad + len), stroke)
        // Bottom-left
        drawLine(cornerColor, Offset(pad, pad + boardSize), Offset(pad + len, pad + boardSize), stroke)
        drawLine(cornerColor, Offset(pad, pad + boardSize), Offset(pad, pad + boardSize - len), stroke)
        // Bottom-right
        drawLine(cornerColor, Offset(pad + boardSize, pad + boardSize), Offset(pad + boardSize - len, pad + boardSize), stroke)
        drawLine(cornerColor, Offset(pad + boardSize, pad + boardSize), Offset(pad + boardSize, pad + boardSize - len), stroke)
    }
}

@Composable
private fun AnalyzingScanContent(bitmap: Bitmap?, sideToMove: PieceColor) {
    val glass = LocalGlassTokens.current
    val transition = rememberInfiniteTransition(label = "scanLine")
    val scanY by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Reverse),
        label = "scanY"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
        ) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Captured chessboard photo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.35f))
            )
            Canvas(modifier = Modifier.fillMaxSize()) {
                val y = size.height * scanY
                drawLine(
                    color = Color(0xFF22C55E),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 6f
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        CircularProgressIndicator(
            color = MaterialTheme.colorScheme.primary,
            strokeWidth = 2.5.dp,
            modifier = Modifier.size(32.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Reading chessboard…",
            style = MaterialTheme.typography.titleLarge,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Detecting pieces & calculating best move for ${if (sideToMove == PieceColor.WHITE) "White" else "Black"}.",
            style = MaterialTheme.typography.bodyMedium,
            color = glass.subtleText,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ScanResultContent(
    result: BoardScanResult,
    capturedBitmap: Bitmap?,
    boardTheme: BoardTheme,
    pieceCustomization: PieceCustomization,
    onCopyFen: () -> Unit,
    onOpenInAnalysis: () -> Unit,
    onScanAgain: () -> Unit
) {
    val glass = LocalGlassTokens.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Primary Recommended Move Card
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassBadge(
                        text = if (result.verifiedByEngine) "ENGINE VERIFIED" else "AI VISION",
                        color = if (result.verifiedByEngine) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                    )
                    GlassBadge(
                        text = "${result.confidence.uppercase()} CONFIDENCE",
                        color = when (result.confidence.lowercase()) {
                            "high" -> MaterialTheme.colorScheme.primary
                            "low" -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.secondary
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val movingPiece = result.recommendedMove?.from?.let { result.parsedBoard?.get(it) }
                        ?: Piece(PieceType.KNIGHT, result.sideToMove)
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                            .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(44.dp)) {
                            drawChessPiece(
                                piece = movingPiece,
                                s = size.minDimension,
                                customization = pieceCustomization
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Best Piece to Move",
                            style = MaterialTheme.typography.labelSmall,
                            color = glass.subtleText
                        )
                        Text(
                            text = result.bestPieceLabel,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${result.bestMoveSan}  (${result.fromAlgebraic} → ${result.toAlgebraic})",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Text(
                    text = result.reason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (result.boardNotes.isNotBlank()) {
                    Text(
                        text = result.boardNotes,
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.subtleText
                    )
                }
            }
        }

        // Interactive Recognized Board with Best Move Arrow
        if (result.parsedBoard != null) {
            result.engineEval?.let { eval ->
                HorizontalEvalBar(evaluation = eval)
            }
            ChessBoardView(
                board = result.parsedBoard,
                theme = boardTheme,
                selectedSquare = result.recommendedMove?.from,
                legalMoves = emptyList(),
                lastMove = null,
                pieceCustomization = pieceCustomization,
                bestMoveArrow = result.recommendedMove,
                flipped = result.sideToMove == PieceColor.BLACK,
                interactive = false,
                modifier = Modifier.fillMaxWidth()
            )
        } else if (capturedBitmap != null) {
            Image(
                bitmap = capturedBitmap.asImageBitmap(),
                contentDescription = "Scanned chessboard",
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
        }

        // Action row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onCopyFen,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).height(48.dp).testTag("scan_copy_fen_button")
            ) {
                Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Copy FEN")
            }
            Button(
                onClick = onOpenInAnalysis,
                enabled = result.parsedBoard != null,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).height(48.dp).testTag("scan_open_analysis_button")
            ) {
                Icon(Icons.Outlined.Analytics, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Analyze")
            }
        }

        OutlinedButton(
            onClick = onScanAgain,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("scan_again_button")
        ) {
            Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Scan Another Board")
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun ScanErrorContent(
    message: String,
    bitmap: Bitmap?,
    appCheckDebugToken: String? = null,
    onCopyDebugToken: (String) -> Unit = {},
    onRetry: () -> Unit,
    onScanAgain: () -> Unit,
    onPickAnother: () -> Unit
) {
    val glass = LocalGlassTokens.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Outlined.ErrorOutline,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Scan Failed",
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = glass.subtleText,
            textAlign = TextAlign.Center
        )
        if (!appCheckDebugToken.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF16161B))
                    .border(1.dp, Color(0xFF26262E), RoundedCornerShape(12.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                GlassBadge(text = "PHONE DEBUG TOKEN", color = MaterialTheme.colorScheme.secondary)
                Text(
                    text = "Register this phone's token in Firebase Console → App Check → Apps → Monarch (⋮) → Manage debug tokens, then tap Retry.",
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.subtleText,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = appCheckDebugToken,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                OutlinedButton(
                    onClick = { onCopyDebugToken(appCheckDebugToken) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("copy_debug_token_button")
                ) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy Debug Token")
                }
            }
        }
        Spacer(modifier = Modifier.height(22.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onScanAgain,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text("Retake")
            }
            if (bitmap != null) {
                Button(
                    onClick = onRetry,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("Retry")
                }
            } else {
                Button(
                    onClick = onPickAnother,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("Pick Photo")
                }
            }
        }
    }
}

private fun captureBitmapFromCamera(
    context: Context,
    imageCapture: ImageCapture,
    onSuccess: (Bitmap) -> Unit,
    onError: (String) -> Unit
) {
    val executor = ContextCompat.getMainExecutor(context)
    imageCapture.takePicture(
        executor,
        object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(image: ImageProxy) {
                try {
                    val base = image.toBitmap()
                    val rotation = image.imageInfo.rotationDegrees.toFloat()
                    val rotated = if (rotation != 0f) {
                        val matrix = Matrix().apply { postRotate(rotation) }
                        Bitmap.createBitmap(base, 0, 0, base.width, base.height, matrix, true)
                    } else base
                    onSuccess(rotated)
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to process captured frame", e)
                    onError("Failed to capture photo. Please try again.")
                } finally {
                    image.close()
                }
            }

            override fun onError(exception: ImageCaptureException) {
                Log.e(TAG, "Image capture failed", exception)
                onError(exception.localizedMessage ?: "Camera capture failed.")
            }
        }
    )
}

@Suppress("DEPRECATION")
private fun decodeUriToBitmap(context: Context, uri: Uri): Bitmap? {
    return runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.isMutableRequired = false
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        } else {
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
    }.onFailure { e ->
        Log.e(TAG, "Failed to decode gallery URI", e)
    }.getOrNull()
}

@Composable
private fun OfflineScannerSetupDialog(
    onCopySecretName: () -> Unit,
    onDismiss: () -> Unit
) {
    val glass = LocalGlassTokens.current
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF0E0E11))
                .border(1.dp, Color(0xFF26262E), RoundedCornerShape(16.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GlassBadge(text = "SETUP REQUIRED", color = MaterialTheme.colorScheme.secondary)
            Text(
                text = "Enable AI Board Scanner",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
            Text(
                text = "This APK was built on GitHub without google-services.json, so Firebase AI Logic is disabled.",
                style = MaterialTheme.typography.bodyMedium,
                color = glass.subtleText
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF16161B))
                    .border(1.dp, Color(0xFF26262E), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "1. Export your project from AI Studio (or download google-services.json from Firebase Console).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
                Text(
                    text = "2. On GitHub → Settings → Secrets and variables → Actions → New repository secret.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
                Text(
                    text = "3. Name it GOOGLE_SERVICES_JSON, paste the JSON contents, and re-run Build Android APK.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCopySecretName,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("Copy Name", maxLines = 1)
                }
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("Got it", maxLines = 1)
                }
            }
        }
    }
}

