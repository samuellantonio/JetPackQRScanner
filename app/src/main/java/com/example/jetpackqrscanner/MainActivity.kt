package com.example.jetpackqrscanner
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions


val NvidiaBlack = Color(0xFF1B1B1B)
val NvidiaGreen = Color(0xFF00FF41)
val NvidiaGreenDark = Color(0xFF00E639)
val NvidiaDarkGray = Color(0xFF2D2D2D)

class MainActivity : ComponentActivity() {
    private val textResult = mutableStateOf("")
    private val barCodeLauncher = registerForActivityResult(ScanContract()) { result ->
        if (result.contents == null) {
            Toast.makeText(this, "Escaneo cancelado", Toast.LENGTH_LONG).show()
        } else {
            textResult.value = result.contents
        }
    }
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            showCamera()
        } else {
            Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_LONG).show()
        }
    }
    private fun showCamera() {
        val options = ScanOptions().apply {
            setDesiredBarcodeFormats(ScanOptions.QR_CODE)
            setPrompt("Escanea el código QR")
            setCameraId(0)
            setBeepEnabled(false)
            setOrientationLocked(false)
        }
        barCodeLauncher.launch(options)
    }
    private fun checkCameraPermission(context: Context) {
        when {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                showCamera()
            }
            shouldShowRequestPermissionRationale(android.Manifest.permission.CAMERA) -> {
                Toast.makeText(this, "Se necesita permiso de cámara", Toast.LENGTH_LONG).show()
            }
            else -> {
                requestPermissionLauncher.launch(android.Manifest.permission.CAMERA)
            }
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = NvidiaGreen,
                    background = NvidiaBlack,
                    surface = NvidiaDarkGray,
                    onPrimary = Color.Black,
                    onBackground = NvidiaGreen,
                    onSurface = NvidiaGreen
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    NvidiaBlack,
                                    Color(0xFF0A0A0A),
                                    NvidiaBlack
                                )
                            )
                        )
                ) {
                    Scaffold(
                        containerColor = Color.Transparent,
                        bottomBar = {
                            BottomAppBar(
                                containerColor = NvidiaDarkGray,
                                contentColor = NvidiaGreen
                            ) {
                                Text(
                                    "JetPackQRScanner",
                                    modifier = Modifier.padding(16.dp),
                                    color = NvidiaGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        floatingActionButton = {
                            FloatingActionButton(
                                onClick = {
                                    checkCameraPermission(this@MainActivity)
                                },
                                containerColor = NvidiaGreen,
                                contentColor = Color.Black,
                                modifier = Modifier.shadow(
                                    elevation = 20.dp,
                                    shape = RoundedCornerShape(16.dp),
                                    ambientColor = NvidiaGreen,
                                    spotColor = NvidiaGreen
                                )
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.qr_scan),
                                    contentDescription = "QR Scanner",
                                    tint = Color.Black
                                )
                            }
                        }
                    ) { innerPadding ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .padding(24.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            Card(
                                modifier = Modifier
                                    .padding(16.dp)
                                    .shadow(
                                        elevation = 30.dp,
                                        shape = RoundedCornerShape(20.dp),
                                        ambientColor = NvidiaGreen,
                                        spotColor = NvidiaGreen
                                    ),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = NvidiaDarkGray
                                ),
                                border = androidx.compose.foundation.BorderStroke(
                                    2.dp,
                                    NvidiaGreen
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.qr_scan),
                                        modifier = Modifier.size(120.dp),
                                        contentDescription = "QR Scanner"
                                    )

                                    Spacer(modifier = Modifier.height(24.dp))

                                    Text(
                                        text = if (textResult.value.isEmpty())
                                            "Presiona el botón para escanear QR"
                                        else
                                            "Resultado:",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = NvidiaGreen,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    if (textResult.value.isNotEmpty()) {
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = CardDefaults.cardColors(
                                                containerColor = NvidiaBlack
                                            ),
                                            border = androidx.compose.foundation.BorderStroke(
                                                1.dp,
                                                NvidiaGreenDark
                                            )
                                        ) {
                                            Text(
                                                text = textResult.value,
                                                modifier = Modifier.padding(16.dp),
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = NvidiaGreen
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}