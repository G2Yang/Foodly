package com.example.foody.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.example.foody.ui.theme.FoodyTheme

@Composable
fun MyRecipesScreen() {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Tus recetas guardadas aquí.",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
            // Aquí iría tu UI real para mostrar las recetas guardadas
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MyRecipesScreenPreview() {
    FoodyTheme {
        MyRecipesScreen()
    }
}