package com.example.gemsmines

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.rememberAsyncImagePainter
import java.io.File
import kotlin.math.abs
import kotlin.random.Random

class MainActivity : ComponentActivity() {

    private var cameraImageUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            GemsMinesApp(
                createCameraUri = {
                    cameraImageUri = createImageUri()
                    cameraImageUri!!
                },
                getCameraUri = {
                    cameraImageUri
                }
            )
        }
    }

    private fun createImageUri(): Uri {
        val imageFile = File(cacheDir, "camera_image_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(
            this,
            "${packageName}.fileprovider",
            imageFile
        )
    }
}

@Composable
fun GemsMinesApp(
    createCameraUri: () -> Uri,
    getCameraUri: () -> Uri?
) {
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var selectedCells by remember { mutableStateOf<List<Int>>(emptyList()) }
    var bombs by remember { mutableIntStateOf(2) }
    var picks by remember { mutableIntStateOf(12) }

    val totalCells = 25
    val maxBombs = 23
    val maxPicks = (totalCells - bombs).coerceAtLeast(1)

    if (picks > maxPicks) {
        picks = maxPicks
    }

    val probability = calculateSuccessProbability(
        totalCells = totalCells,
        bombs = bombs,
        picks = picks
    )

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            imageUri = uri
            selectedCells = emptyList()
        }
    }

    val screenshotPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            imageUri = uri
            selectedCells = emptyList()
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        if (success) {
            imageUri = getCameraUri()
            selectedCells = emptyList()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted: Boolean ->
        if (granted) {
            val uri = createCameraUri()
            cameraLauncher.launch(uri)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1E2E))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Gems Mines Predictor",
            color = Color.White,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "25 casillas | $bombs bombas | $picks propuestas",
            color = Color.LightGray
        )

        Text(
            text = "Probabilidad teórica ≈ ${"%.2f".format(probability * 100)}%",
            color = Color.Cyan
        )

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .size(330.dp)
                .background(Color(0xFF102A44), RoundedCornerShape(12.dp))
                .border(2.dp, Color(0xFF2F6F9F), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (imageUri != null) {
                Image(
                    painter = rememberAsyncImagePainter(imageUri),
                    contentDescription = "Imagen del tablero",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(
                    text = "Cargue imagen, captura o cámara",
                    color = Color.Gray
                )
            }

            GridOverlay(selectedCells)
        }

        Spacer(modifier = Modifier.height(12.dp))

        ControlPanel(
            bombs = bombs,
            maxBombs = maxBombs,
            picks = picks,
            maxPicks = maxPicks,
            onBombsChange = { value ->
                bombs = value.coerceIn(2, maxBombs)
                if (picks > totalCells - bombs) {
                    picks = totalCells - bombs
                }
                selectedCells = emptyList()
            },
            onPicksChange = { value ->
                picks = value.coerceIn(1, totalCells - bombs)
                selectedCells = emptyList()
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Button(onClick = { galleryPicker.launch("image/*") }) {
                Text("Galería")
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(onClick = { screenshotPicker.launch("image/*") }) {
                Text("Captura")
            }

            Spacer(modifier = Modifier.width(8.dp))

            CameraButton(
                createCameraUri = createCameraUri,
                cameraLauncher = cameraLauncher,
                cameraPermissionLauncher = cameraPermissionLauncher
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                selectedCells = generateRecommendedCells(
                    totalCells = totalCells,
                    gridSize = 5,
                    picks = picks
                )
            }
        ) {
            Text("Generar casillas")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { selectedCells = emptyList() },
            colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray)
        ) {
            Text("Limpiar")
        }
    }
}

@Composable
fun ControlPanel(
    bombs: Int,
    maxBombs: Int,
    picks: Int,
    maxPicks: Int,
    onBombsChange: (Int) -> Unit,
    onPicksChange: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = "Número de bombas: $bombs", color = Color.White)
        Slider(
            value = bombs.toFloat(),
            onValueChange = { onBombsChange(it.toInt()) },
            valueRange = 2f..maxBombs.toFloat(),
            steps = (maxBombs - 3).coerceAtLeast(0)
        )

        Text(text = "Casillas a proponer: $picks", color = Color.White)
        Slider(
            value = picks.toFloat(),
            onValueChange = { onPicksChange(it.toInt()) },
            valueRange = 1f..maxPicks.toFloat(),
            steps = (maxPicks - 2).coerceAtLeast(0)
        )
    }
}

@Composable
fun CameraButton(
    createCameraUri: () -> Uri,
    cameraLauncher: ActivityResultLauncher<Uri>,
    cameraPermissionLauncher: ActivityResultLauncher<String>
) {
    val context = LocalContext.current

    Button(
        onClick = {
            val permission = Manifest.permission.CAMERA
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                permission
            ) == PackageManager.PERMISSION_GRANTED

            if (hasPermission) {
                val uri = createCameraUri()
                cameraLauncher.launch(uri)
            } else {
                cameraPermissionLauncher.launch(permission)
            }
        }
    ) {
        Text("Cámara")
    }
}

@Composable
fun GridOverlay(selectedCells: List<Int>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        for (row in 0 until 5) {
            Row(modifier = Modifier.weight(1f)) {
                for (col in 0 until 5) {
                    val index = row * 5 + col
                    val selected = selectedCells.contains(index)

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(2.dp)
                            .background(
                                color = if (selected) Color(0x9900E5FF) else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .border(
                                width = if (selected) 3.dp else 1.dp,
                                color = if (selected) Color.Yellow else Color(0x552F6F9F),
                                shape = RoundedCornerShape(8.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Text(text = "${index + 1}", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

fun calculateSuccessProbability(
    totalCells: Int,
    bombs: Int,
    picks: Int
): Double {
    if (bombs >= totalCells) return 0.0
    if (picks <= 0) return 1.0
    if (picks > totalCells - bombs) return 0.0

    var probability = 1.0
    val safeCells = totalCells - bombs

    for (i in 0 until picks) {
        probability *= (safeCells - i).toDouble() / (totalCells - i).toDouble()
    }

    return probability
}

fun generateRecommendedCells(
    totalCells: Int,
    gridSize: Int,
    picks: Int
): List<Int> {
    val selected = mutableListOf<Int>()
    val available = (0 until totalCells).toMutableList()

    while (selected.size < picks && available.isNotEmpty()) {
        val bestCell = available.maxByOrNull { cell ->
            distanceScore(cell = cell, selected = selected, gridSize = gridSize)
        } ?: break

        selected.add(bestCell)
        available.remove(bestCell)
    }

    return selected.sorted()
}

fun distanceScore(
    cell: Int,
    selected: List<Int>,
    gridSize: Int
): Int {
    if (selected.isEmpty()) {
        return Random.nextInt(1, 10)
    }

    val row = cell / gridSize
    val col = cell % gridSize

    return selected.sumOf { selectedCell ->
        val selectedRow = selectedCell / gridSize
        val selectedCol = selectedCell % gridSize
        abs(row - selectedRow) + abs(col - selectedCol)
    }
}
