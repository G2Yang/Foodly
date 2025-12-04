package com.example.foody.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageCapture
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.ImageLoader
import coil3.request.ErrorResult
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import com.example.foody.Model.RecetaModel
import com.example.foody.UTILS.AI.AiModelProvider
import com.example.foody.UTILS.Camera.CameraPermissionUtils
import com.example.foody.UTILS.parsearRespuestaJson
import com.example.foody.ui.View.CameraPreview
import com.example.foody.UTILS.PermisionRequest.PermissionRequestView
import com.example.foody.ui.theme.FoodyTheme
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content


// Variable para guardar la URI de la imagen tomada
var imagenTomada: Uri? by mutableStateOf(null)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun DetectIngredientsScreen() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val requiredPermissions = remember { CameraPermissionUtils.getRequiredPermissions() }
    val permissionState = rememberMultiplePermissionsState(requiredPermissions)
    val cameraInitialized = remember { mutableStateOf(false) }
    val imageCapture = remember { ImageCapture.Builder().build() }
    val generativeModel = remember { AiModelProvider.getModel() }


    val requestPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions.all { it.value }) {
            cameraInitialized.value = false
        } else {
            Toast.makeText(context, "Permisos de cámara no otorgados.", Toast.LENGTH_SHORT).show()
        }
    }


    // Lanza petición si aún no están dados los permisos
    LaunchedEffect(Unit) {
        if (!permissionState.allPermissionsGranted) {
            requestPermissionLauncher.launch(requiredPermissions.toTypedArray())
        }
    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detectar Ingredientes", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF0F0F0))
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (permissionState.allPermissionsGranted) {
                CameraPreview(
                    context = context,
                    lifecycleOwner = lifecycleOwner,
                    imageCapture = imageCapture,
                    cameraInitialized = cameraInitialized,
                    imagenTomada = imagenTomada,
                    generativeModel = generativeModel,
                    coroutineScope = coroutineScope,
                    onImagenBorrada = { imagenTomada = null }
                )
            } else {
                PermissionRequestView {
                    requestPermissionLauncher.launch(requiredPermissions.toTypedArray())
                }
            }


            ///////////////////////////////////////////////////
            // Opcional: Mostrar la URI de la imagen tomada o la imagen misma


        }
    }
}

// Función para tomar la foto


private suspend fun uriToBitmap(context: Context, uri: Uri): Bitmap? {
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source)
        } else {
            val loader = ImageLoader(context)
            val request = ImageRequest.Builder(context)
                .data(uri)
                .allowHardware(false) // Deshabilita los bitmaps de hardware para mayor consistencia
                .build()

            val result = loader.execute(request)

            if (result is SuccessResult) {
                // Usamos Coil para obtener el bitmap
                result.image.toBitmap()
            } else if (result is ErrorResult) {
                // Manejar explícitamente los errores de carga de Coil
                Log.e(
                    TAG,
                    "Error de Coil al cargar la URI: ${result.throwable.message}",
                    result.throwable
                )
                null
            } else {
                // Otro tipo de resultado inesperado
                Log.e(TAG, "Resultado de Coil inesperado al cargar la URI: $result")
                null
            }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Error general al convertir URI a Bitmap: ${e.message}", e)
        null
    }
}

private const val TAG = "DetectarIngredientesCompose"


fun generarPromptParaIngredientes(): String = """
    Mira la imagen que te paso. Solo analiza imágenes de ingredientes (por ejemplo, una foto de la nevera con alimentos sueltos o sobras visibles).
    Si la imagen contiene ingredientes identificables, devuelve un JSON con este formato:

    {
      "receta": "Nombre o breve descripción de una receta posible usando los ingredientes detectados.",
      "ingredientes": ["ingrediente1", "ingrediente2", "..."],
      "pasos": ["paso 1", "paso 2", "..."]
    }
    
     Si no es posible generar una receta, devuelve:
     
     {
        "mensaje": "Faltan ingredientes"
     }

    - No incluyas elementos que no se puedan identificar claramente como ingredientes.
    - Usa términos genéricos como “pan”.
    - Ejemplos válidos: tomate, albóndigas, pan, arroz cocido, huevo, etc.

    Si no hay ingredientes identificables, devuelve solo este JSON:

    {
      "mensaje": "La imagen no contiene ingredientes identificables"
    }
""".trimIndent()

suspend fun analizarImagen(
    context: Context,
    uri: Uri,
    generativeModel: GenerativeModel,
    onResultado: (String) -> Unit,
    onRecetaGenerated: (RecetaModel) -> Unit,
    onError: (String) -> Unit
) {
    try {
        val bitmap = uriToBitmap(context, uri)
        if (bitmap != null) {
            val input = content {
                image(bitmap)
                text(generarPromptParaIngredientes())
            }
            val response = generativeModel.generateContent(input)
            val rawText = response.text ?: ""

            val limpio = rawText
                .replace("```json", "")
                .replace("```", "")
                .trim()


            val respuesta = parsearRespuestaJson(limpio)

            if (respuesta != null) {

                if (respuesta.nombre != null && respuesta.ingredientes != null && respuesta.pasos != null) {
                    val nombre = respuesta.nombre ?: "No se encontró receta."
                    val ingredientes = respuesta.ingredientes ?: listOf("Nada")
                    val pasos = respuesta.pasos ?: listOf("No se encontraron pasos")

                    val resu = RecetaModel(
                        nombre = nombre,
                        ingredientes = ingredientes,
                        pasos = pasos
                    )
                    onRecetaGenerated(resu)
                } else {
                    val erMensaje = respuesta.errorMsg ?: "error desconocido"
                    onError("Error: " + erMensaje)
                }

            } else {
                onResultado("❗ No se pudo interpretar la respuesta del modelo como JSON.")
                Log.e("ERROR PRODUCIODO", rawText.toString())
            }
        } else {
            onError("No se pudo cargar la imagen para el análisis.")
        }
    } catch (e: Exception) {
        Log.e("ImagenAI", "Error al analizar la imagen: ${e.message}", e)
        onError("Error al analizar la imagen: ${e.message}")
    }
}


@Composable
fun DetectIngredientsScreenPreview() {
    FoodyTheme {
        DetectIngredientsScreen()
    }
}