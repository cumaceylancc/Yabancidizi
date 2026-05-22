package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.theme.CinemaBlack
import com.example.ui.theme.CinemaDarkGray
import com.example.ui.theme.CinemaRed
import com.example.ui.theme.GhostText

@Composable
fun MainAppScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val currentScreen by viewModel.currentScreen.collectAsState()

    // Handle android physical back hardware keys elegantly for screen navigation backstack
    BackHandler(enabled = currentScreen != AppScreen.HOME) {
        viewModel.navigateBack()
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(CinemaBlack),
        bottomBar = {
            // Hide bottom navigation in details or playing panels
            if (currentScreen != AppScreen.DETAIL && currentScreen != AppScreen.PLAYER) {
                NavigationBar(
                    containerColor = CinemaDarkGray,
                    windowInsets = WindowInsets.navigationBars,
                    tonalElevation = 8.dp
                ) {
                    val items = listOf(
                        Triple(AppScreen.HOME, Icons.Default.Home, Icons.Outlined.Home to "Diziler"),
                        Triple(AppScreen.DISCOVER, Icons.Default.Search, Icons.Outlined.Search to "Keşfet"),
                        Triple(AppScreen.WATCHLIST, Icons.Default.Favorite, Icons.Outlined.FavoriteBorder to "Listem"),
                        Triple(AppScreen.CHAT, Icons.Default.AutoAwesome, Icons.Outlined.AutoAwesome to "Dizi AI")
                    )

                    items.forEach { (screen, iconFilled, outlinePair) ->
                        val isSelected = currentScreen == screen
                        val (iconOutlined, label) = outlinePair
                        
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { viewModel.navigateTo(screen) },
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) iconFilled else iconOutlined,
                                    contentDescription = label,
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = label, 
                                    fontSize = 11.sp, 
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White,
                                unselectedIconColor = GhostText,
                                selectedTextColor = Color.White,
                                unselectedTextColor = GhostText,
                                indicatorColor = CinemaRed
                            )
                        )
                    }
                }
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        // Beautiful crossfade animation when switching screens
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CinemaBlack)
                .padding(
                    bottom = if (currentScreen == AppScreen.DETAIL || currentScreen == AppScreen.PLAYER) 0.dp else innerPadding.calculateBottomPadding(),
                    top = if (currentScreen == AppScreen.DETAIL || currentScreen == AppScreen.PLAYER) 0.dp else innerPadding.calculateTopPadding()
                )
        ) {
            when (currentScreen) {
                AppScreen.HOME -> HomeScreen(viewModel = viewModel)
                AppScreen.DISCOVER -> DiscoverScreen(viewModel = viewModel)
                AppScreen.WATCHLIST -> WatchlistScreen(viewModel = viewModel)
                AppScreen.CHAT -> ChatScreen(viewModel = viewModel)
                AppScreen.DETAIL -> SeriesDetailScreen(viewModel = viewModel)
                AppScreen.PLAYER -> PlayerScreen(viewModel = viewModel)
            }
        }
    }
}
