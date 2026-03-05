package com.example.drawingapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.drawingapp.screens.DrawingScreen
import com.example.drawingapp.screens.MainScreen
import com.example.drawingapp.screens.SplashScreen
import com.example.drawingapp.viewmodel.DrawingViewModel

@Composable
fun AppNavHost(navController: NavHostController, drawVM: DrawingViewModel)
{
    NavHost(navController=navController, startDestination="splash")
    {
        composable("splash") {
            SplashScreen(navController)
        }

        composable("main") {
            MainScreen(navController, drawVM)
        }

        composable("drawing") {
            DrawingScreen(navController, drawVM)
        }
    }
}