package com.example.foody

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.foody.ui.theme.FoodyTheme

// Importaciones de tus pantallas desde el paquete ui.screens
import com.example.foody.ui.screens.DetectIngredientsScreen
import com.example.foody.ui.screens.MyRecipesScreen
import com.example.foody.ui.screens.SearchRecipesScreen

// Importaciones de navegación
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

// Importa AppScreens desde su ubicación
import com.example.foody.NAVIGATION.AppScreens

// Define tus colores personalizados aquí o en ui.theme.Theme.kt
val GoldColor = Color(0xFFFFD700)
val RedAccentColor = Color(0xFFEF5350)
val TealAccentColor = Color(0xFF26A69A)
val BlueAccentColor = Color(0xFF42A5F5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FoodyTheme {
                val navController = rememberNavController() // Crea y recuerda el NavController

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = AppScreens.HOME_SCREEN,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(AppScreens.HOME_SCREEN) {
                            HomeScreenContent(navController = navController)
                        }
                        composable(AppScreens.DETECT_INGREDIENTS_SCREEN) {
                            DetectIngredientsScreen()
                        }
                        composable(AppScreens.MY_RECIPES_SCREEN) {
                            MyRecipesScreen()
                        }
                        /*
                        composable(AppScreens.SEARCH_RECIPES_SCREEN) {
                            SearchRecipesScreen()
                        }
                         */
                    }
                }
            }
        }
    }
}

@Composable
fun HomeScreenContent(navController: NavController, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF0F0F0)) // Color de fondo claro
            .padding(16.dp)
    ) {
        // Tarjeta Superior: Toma una foto para recetas personalizadas
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_star),
                    contentDescription = "Estrellas",
                    modifier = Modifier.size(60.dp),
                    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(GoldColor)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Toma una foto de tus ingredientes y obtén recetas personalizadas al instante",
                    fontSize = 16.sp,
                    color = Color.Black,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }

        // Tarjeta: Detectar Ingredientes
        menuItemCard(
            iconRes = R.drawable.ic_camera,
            iconTint = RedAccentColor,
            title = "Detectar Ingredientes",
            description = "Toma una foto para buscar",
            onClick = {
                navController.navigate(AppScreens.DETECT_INGREDIENTS_SCREEN)
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Tarjeta: Mis Recetas
        menuItemCard(
            iconRes = R.drawable.ic_utensils,
            iconTint = TealAccentColor,
            title = "Mis Recetas",
            description = "Ve todas las recetas que has guardado",
            onClick = {
                navController.navigate(AppScreens.MY_RECIPES_SCREEN)
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Tarjeta: Buscar Recetas
        /*
        menuItemCard(
            iconRes = R.drawable.ic_search,
            iconTint = BlueAccentColor,
            title = "Buscar Recetas",
            description = "Busca recetas por ingredientes específicos",
            onClick = {
                navController.navigate(AppScreens.SEARCH_RECIPES_SCREEN)
            }
        )
        */
    }
}

// MenuItemCard se mantiene igual
@Composable
fun menuItemCard(
    iconRes: Int,
    iconTint: Color,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(iconTint)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )
            }
            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = "Flecha derecha",
                modifier = Modifier.size(24.dp),
                tint = Color.DarkGray
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    FoodyTheme {
        // En el preview, pasamos un rememberNavController() simulado
        HomeScreenContent(navController = rememberNavController())
    }
}