package com.example.altin_kaynak

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List as ListIcon
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.navArgument
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.altin_kaynak.ui.screens.ChatScreen
import com.example.altin_kaynak.ui.screens.DailyWordsScreen
import com.example.altin_kaynak.ui.screens.TenseDetailScreen
import com.example.altin_kaynak.ui.screens.TensesScreen
import com.example.altin_kaynak.ui.screens.HomeScreen
import com.example.altin_kaynak.ui.screens.NewsScreen
import com.example.altin_kaynak.ui.screens.PricesScreen
import com.example.altin_kaynak.ui.screens.SavingsScreen
import com.example.altin_kaynak.ui.screens.SettingsScreen
import com.example.altin_kaynak.ui.theme.Altin_kaynakTheme
import com.example.altin_kaynak.ui.theme.AppSettings
import com.example.altin_kaynak.ui.theme.AppSettingsStore
import com.example.altin_kaynak.ui.theme.DisplayModeScaler
import com.example.altin_kaynak.ui.theme.ThemeMode

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Prices : Screen("prices", "Fiyatlar", Icons.Default.List)
    object Savings : Screen("savings", "Birikimim", Icons.Default.Star)
    object Chat : Screen("chat", "AI", Icons.Default.Face)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var settings by remember { mutableStateOf(AppSettingsStore.load(this)) }
            val darkTheme = when (settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            // Durum çubuğu ve alt çubuk simgelerinin rengini seçilen temaya uydur
            DisposableEffect(darkTheme) {
                val style = SystemBarStyle.auto(
                    android.graphics.Color.TRANSPARENT,
                    android.graphics.Color.TRANSPARENT
                ) { darkTheme }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
                onDispose { }
            }
            Altin_kaynakTheme(darkTheme = darkTheme) {
                DisplayModeScaler(settings.displayMode) {
                    MainApp(
                        settings = settings,
                        onSaveSettings = { newSettings ->
                            settings = newSettings
                            AppSettingsStore.save(this, newSettings)
                        }
                    )
                }
            }
        }
    }
}

// Uygulamanın en üst seviye ekranları
object AppRoutes {
    const val HOME = "home"
    const val ECONOMY = "economy"
    const val NEWS = "news"
    const val ENGLISH = "english"
    const val SETTINGS = "settings"
}

@Composable
fun MainApp(
    settings: AppSettings,
    onSaveSettings: (AppSettings) -> Unit
) {
    val appNavController = rememberNavController()

    NavHost(navController = appNavController, startDestination = AppRoutes.HOME) {
        composable(AppRoutes.HOME) {
            HomeScreen(
                onEconomyClick = { appNavController.navigate(AppRoutes.ECONOMY) },
                onNewsClick = { appNavController.navigate(AppRoutes.NEWS) },
                onEnglishClick = { appNavController.navigate(AppRoutes.ENGLISH) },
                onSettingsClick = { appNavController.navigate(AppRoutes.SETTINGS) }
            )
        }
        composable(AppRoutes.SETTINGS) {
            SettingsScreen(
                settings = settings,
                onSave = onSaveSettings,
                onBack = { appNavController.popBackStack(AppRoutes.HOME, inclusive = false) }
            )
        }
        composable(AppRoutes.ECONOMY) {
            EconomyApp(onHomeClick = { appNavController.popBackStack(AppRoutes.HOME, inclusive = false) })
        }
        composable(AppRoutes.NEWS) { NewsScreen(onBack = { appNavController.popBackStack() }) }
        composable(AppRoutes.ENGLISH) {
            EnglishApp(onHomeClick = { appNavController.popBackStack(AppRoutes.HOME, inclusive = false) })
        }
    }
}

// Ekonomi bölümü: Altınkaynak uygulaması (Fiyatlar + Birikimim)
@Composable
fun EconomyApp(onHomeClick: () -> Unit) {
    val navController = rememberNavController()
    val screens = listOf(Screen.Prices, Screen.Savings, Screen.Chat)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Ana Sayfa") },
                    label = { Text("Ana Sayfa") },
                    selected = false,
                    onClick = onHomeClick
                )
                screens.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = currentRoute == screen.route,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.startDestinationId)
                                launchSingleTop = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Prices.route,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            composable(Screen.Prices.route) { PricesScreen() }
            composable(Screen.Savings.route) { SavingsScreen() }
            composable(Screen.Chat.route) { ChatScreen() }
        }
    }
}

// İngilizce bölümü: Günlük kelimeler + Tense'ler
@Composable
fun EnglishApp(onHomeClick: () -> Unit) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route.orEmpty()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, contentDescription = "Ana Sayfa") },
                    label = { Text("Ana Sayfa") },
                    selected = false,
                    onClick = onHomeClick
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.DateRange, contentDescription = "Kelimeler") },
                    label = { Text("Kelimeler") },
                    selected = currentRoute == "words",
                    onClick = {
                        navController.navigate("words") {
                            popUpTo(navController.graph.startDestinationId)
                            launchSingleTop = true
                        }
                    }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.AutoMirrored.Filled.ListIcon, contentDescription = "Tense'ler") },
                    label = { Text("Tense'ler") },
                    selected = currentRoute.startsWith("tense"),
                    onClick = {
                        navController.navigate("tenses") {
                            popUpTo(navController.graph.startDestinationId)
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "words",
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            composable("words") { DailyWordsScreen() }
            composable("tenses") {
                TensesScreen(onTenseClick = { index -> navController.navigate("tense/$index") })
            }
            composable(
                "tense/{index}",
                arguments = listOf(navArgument("index") { type = NavType.IntType })
            ) { entry ->
                TenseDetailScreen(
                    index = entry.arguments?.getInt("index") ?: 0,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
