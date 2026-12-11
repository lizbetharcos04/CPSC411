package com.example.cpsc411

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.cpsc411.view.CreateAccountScreen
import com.example.cpsc411.view.HomeScreen
import com.example.cpsc411.view.LoginScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val navController = rememberNavController()
            NavHost(navController = navController, startDestination = "createAccount", builder = {
            composable("login", ) {
                LoginScreen(navController)
            }
            composable("home", ) {
                HomeScreen()
            }
            composable("createAccount", ) {
                CreateAccountScreen(navController)
            }
            } )
        }
    }
}

