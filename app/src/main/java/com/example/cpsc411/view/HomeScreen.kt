package com.example.cpsc411.view

import android.Manifest
import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cpsc411.R
import com.example.cpsc411.ui.theme.Baloo
import com.example.cpsc411.ui.theme.CoffeeBrown
import com.example.cpsc411.ui.theme.CustomGrey
import com.example.cpsc411.viewmodel.CafeUiState
import com.example.cpsc411.viewmodel.CafeViewModel
import androidx.core.net.toUri
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale
import com.example.cpsc411.model.FavoriteCafe

@Composable
fun HomeScreen(viewModel: CafeViewModel = viewModel()) {
    val state = viewModel.uiState
    val context = LocalContext.current
    var showFavorites by remember { mutableStateOf(false) }
    val keyboard = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()
    var locating by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }

    val fetchLocation = {
        locating = true
        message = null
        val client = LocationServices.getFusedLocationProviderClient(context)

        @SuppressLint("MissingPermission")
        val task = client.getCurrentLocation(
            Priority.PRIORITY_BALANCED_POWER_ACCURACY,
            CancellationTokenSource().token
        )
        task.addOnSuccessListener { loc ->
            if (loc != null) {
                scope.launch {
                    val label = withContext(Dispatchers.IO) {
                        cityName(context, loc.latitude, loc.longitude)
                    } ?: "Current location"
                    viewModel.useLocation(loc.latitude, loc.longitude, label)
                    locating = false
                }
            } else {
                locating = false
                message = "Couldn't find your location. Check that location is on and try again."
            }
        }.addOnFailureListener {
            locating = false
            message = "Couldn't get your location."
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) fetchLocation() else message =
            "Location permission is needed to find cafes near you."
    }

    val onUseLocationClick = {
        val hasPermission =
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                    PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) ==
                    PackageManager.PERMISSION_GRANTED
        if (hasPermission) {
            fetchLocation()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(CoffeeBrown)
        ) {
            Text(
                text = "Find the nearest cafe near you!",
                fontSize = 27.sp,
                fontFamily = Baloo,
                color = Color.White,
                modifier = Modifier
                    .padding(start = 10.dp, top = 100.dp)
                    .fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }

        Box(
            modifier = Modifier
                .padding(top = 50.dp, start = 60.dp, end = 50.dp)
                .width(400.dp)
                .height(55.dp)
                .background(
                    CustomGrey,
                    shape = RoundedCornerShape(10.dp)
                )
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_1),
                contentDescription = "Magnifying glass",
                modifier = Modifier
                    .size(50.dp)
                    .padding(start = 20.dp)
                    .align(Alignment.CenterStart)
                    .clickable {

                    }
            )
            BasicTextField(
                value = viewModel.searchQuery,
                onValueChange = viewModel::onSearchChange,
                singleLine = true,
                textStyle = TextStyle(fontSize = 24.sp, fontFamily = Baloo, color = Color.Black),
                cursorBrush = SolidColor(CoffeeBrown),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    keyboard?.hide()
                    viewModel.submitSearch()
                }),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxWidth()
                    .padding(start = 48.dp, end = 48.dp),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (viewModel.searchQuery.isEmpty()) {
                            Text(
                                text = "Search cafes",
                                fontSize = 24.sp,
                                fontFamily = Baloo,
                                color = Color.Gray
                            )
                        }
                        innerTextField()
                    }
                }
            )
            if (viewModel.searchQuery.isNotEmpty()) {
                IconButton(
                    onClick = { viewModel.clearSearch() },
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_2),
                        contentDescription = "Clear search",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

        }
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 20.dp, start = 35.dp, end = 0.dp)
                    .weight(1.4f)

                    .height(55.dp)
                    .background(Color.White)
                    .border(1.dp, CoffeeBrown, shape = RoundedCornerShape(10.dp))
            ) {
                Text(
                    text = "Within 1 mi",
                    fontSize = 18.sp,
                    fontFamily = Baloo,
                    color = Color.Black,
                    modifier = Modifier
                        .padding(start = 20.dp, top = 12.dp)
                )
            }
            Box(
                modifier = Modifier
                    .padding(top = 20.dp, start = 0.dp, end = 35.dp)
                    .weight(1.4f)
                    .height(55.dp)
                    .background(CoffeeBrown, shape = RoundedCornerShape(10.dp))

            ) {
                Text(
                    text = "Use my location",
                    fontSize = 18.sp,
                    fontFamily = Baloo,
                    color = Color.White,
                    modifier = Modifier
                        .padding(start = 10.dp, top = 12.dp)
                )
                Image(
                    painter = painterResource(id = R.drawable.img_3),
                    contentDescription = "Location",
                    modifier = Modifier
                        .size(48.dp)
                        .padding(start = 18.dp, bottom = 3.dp, end = 3.dp)
                        .align(Alignment.CenterEnd)
                        .clickable(enabled = !locating) {
                            onUseLocationClick()
                        }
                )
            }
        }
        Text(
            text = "Fullerton, CA",
            fontSize = 20.sp,
            fontFamily = Baloo,
            color = CoffeeBrown,
            modifier = Modifier
                .padding(start = 35.dp, top = 20.dp)
        )
        Row(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = !showFavorites,
                onClick = { showFavorites = false },
                label = { Text("Nearby") })
            FilterChip(
                selected = showFavorites,
                onClick = { showFavorites = true },
                label = { Text("Favorites") })
        }
        if (showFavorites) {
            FavoritesList(
                favorites = viewModel.favorites,
                onRemove = viewModel::removeFavorite,
                modifier = Modifier.fillMaxWidth().weight(1f)
            )
        } else {
            when (state) {
                is CafeUiState.Loading -> Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = CoffeeBrown)
                }

                is CafeUiState.Error -> Column(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = state.message, fontFamily = Baloo)
                    Button(onClick = { viewModel.loadCafes() }) {
                        Text("Retry")
                    }
                }

                is CafeUiState.Success -> LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(30.dp)
                ) {
                    items(state.cafes, key = { it.id }) { cafe ->
                        val isFavorite = viewModel.favorites.any { it.id == cafe.id }
                        Card(
                            onClick = {
                                val mapsUri =
                                    "geo:${cafe.lat},${cafe.lon}?q=${cafe.lat},${cafe.lon}(${
                                        Uri.encode(
                                            cafe.name
                                        )
                                    })".toUri()
                                try {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, mapsUri))
                                } catch (e: ActivityNotFoundException) {
                                    val webUri =
                                        "https://www.google.com/maps/search/?api=1&query=${cafe.lat},${cafe.lon}".toUri()
                                    context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, CoffeeBrown)
                        ) {
                            Column(
                                modifier = Modifier.padding(
                                    horizontal = 14.dp,
                                    vertical = 25.dp
                                )
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = cafe.name,
                                        color = Color.Black,
                                        fontSize = 23.sp
                                    )
                                    IconButton(onClick = { viewModel.toggleFavorite(cafe) }) {
                                        Icon(
                                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                            contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
                                            tint = CoffeeBrown
                                        )
                                    }
                                    Text(
                                        text = "${cafe.distanceMiles} mi",
                                        color = CoffeeBrown,
                                        fontSize = 16.sp
                                    )
                                }
                                cafe.address?.let {
                                    Text(text = it, color = Color.Gray, fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
        fun openInMaps(context: Context, name: String, lat: Double, lon: Double) {
            val geo = "geo:$lat,$lon?q=$lat,$lon(${Uri.encode(name)})".toUri()
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, geo))
            } catch (e: ActivityNotFoundException) {
                context.startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        "https://www.google.com/maps/search/?api=1&query=$lat,$lon".toUri()
                    )
                )
            }
        }
    }
}
@Suppress("DEPRECATION")
private fun cityName(context: Context, lat: Double, lon: Double): String? = try {
    Geocoder(context, Locale.getDefault())
        .getFromLocation(lat, lon, 1)
        ?.firstOrNull()
        ?.let { listOfNotNull(it.locality, it.adminArea).joinToString(", ").ifBlank { null } }
} catch (e: Exception) {
    null
}


    fun openInMaps(context: Context, name: String, lat: Double, lon: Double) {
        val geo = "geo:$lat,$lon?q=$lat,$lon(${Uri.encode(name)})".toUri()
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, geo))
        } catch (e: ActivityNotFoundException) {
            context.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    "https://www.google.com/maps/search/?api=1&query=$lat,$lon".toUri()
                )
            )
        }
    }
    @Composable
    fun FavoritesList(
        favorites: List<FavoriteCafe>,
        onRemove: (String) -> Unit,
        modifier: Modifier = Modifier,

        ) {
        val context = LocalContext.current

        if (favorites.isEmpty()) {
            Box(modifier, contentAlignment = Alignment.Center) {
                Text(
                    text = "No favorites yet. Tap the heart on a cafe to save it.",
                    fontFamily = Baloo,
                    color = Color.Gray
                )
            }
            return
        }

        LazyColumn(
            modifier = modifier,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(favorites, key = { it.id }) { fav ->
                Card(
                    onClick = { openInMaps(context, fav.name, fav.lat, fav.lon) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, CoffeeBrown)
                ) {
                    Row(
                        modifier = Modifier.padding(start = 14.dp, top = 12.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(fav.name, fontFamily = Baloo, fontSize = 20.sp)
                            fav.address?.let { Text(it, color = Color.Gray, fontSize = 14.sp) }
                        }
                        IconButton(onClick = { onRemove(fav.id) }) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = "Remove from favorites",
                                tint = CoffeeBrown
                            )
                        }
                    }
                }
            }
        }
    }

