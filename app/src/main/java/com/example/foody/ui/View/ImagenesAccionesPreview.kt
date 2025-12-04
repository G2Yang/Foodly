package com.example.foody.ui.View

import android.content.Context
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.rememberAsyncImagePainter
import com.example.foody.Model.RecetaModel
import com.example.foody.UTILS.DataBase.RecetaDAO
import com.example.foody.ui.screens.analizarImagen
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun ImagenPreviewConAcciones(
    context: Context,
    uri: Uri,
    generativeModel: GenerativeModel,
    coroutineScope: CoroutineScope,
    onImagenBorrada: () -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var recetaGenerada by remember { mutableStateOf(RecetaModel()) }

    Spacer(modifier = Modifier.height(16.dp))

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "URI de imagen tomada: $uri",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Image(
            painter = rememberAsyncImagePainter(uri),
            contentDescription = "Imagen capturada",
            modifier = Modifier
                .size(150.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.wrapContentWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    try {
                        context.contentResolver.delete(uri, null, null)
                        onImagenBorrada()
                        Toast.makeText(context, "Imagen eliminada exitosamente.", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Log.e("CameraPreview", "Error al eliminar imagen: ${e.message}", e)
                        Toast.makeText(context, "Error al eliminar la imagen.", Toast.LENGTH_SHORT).show()
                    }
                },
                contentPadding = PaddingValues(12.dp),
                modifier = Modifier.padding(end = 8.dp)
            ) {
                Icon(Icons.Filled.Delete, contentDescription = "Borrar Imagen")
                Text("Borrar")
            }

            Button(
                onClick = {
                    coroutineScope.launch {
                        analizarImagen(
                            context = context,
                            uri = uri,
                            generativeModel = generativeModel,
                            onResultado = {
                                message = it
                                showDialog = true
                            },
                            onRecetaGenerated ={
                                recetaGenerada = it
                            },
                            onError = {
                                Toast.makeText(context, it, Toast.LENGTH_LONG).show()
                            }
                        )
                    }
                },
                contentPadding = PaddingValues(12.dp)
            ) {
                Icon(Icons.Filled.Search, contentDescription = "Analizar Imagen")
                Text("Analizar")
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Resultado del análisis") },
            text = { Text(message) },
            confirmButton = {
                Button(onClick = { showDialog = false }) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                Button(onClick = {
                    val receta = recetaGenerada;
                    val dbReceta = RecetaDAO(context);

                    dbReceta.insertar(receta.nombre.toString(), receta.ingredientes, receta.descripcion.toString(), receta.pasos)

                    showDialog = false
                }) {
                    Text("Guardar")
                }
            }
        )
    }
}