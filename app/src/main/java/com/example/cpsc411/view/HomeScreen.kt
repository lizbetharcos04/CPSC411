package com.example.cpsc411.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cpsc411.viewmodel.HomeViewModel

@Composable
fun HomeScreen(viewModel: HomeViewModel = viewModel()) {
    val userData by viewModel.userData.observeAsState()

    LaunchedEffect(Unit) { viewModel.getUserData() }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text("Welcome, ${userData?.name ?: "..."}")
    }
}