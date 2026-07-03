package com.rim.kmp.presentation.navigation

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.rim.kmp.domain.entity.Character
import com.rim.kmp.domain.entity.Episode
import com.rim.kmp.domain.entity.Location
import com.rim.kmp.presentation.ui.characters.CharacterDetailScreen
import com.rim.kmp.presentation.ui.episodes.EpisodeDetailScreen
import com.rim.kmp.presentation.ui.home.HomeScreen
import com.rim.kmp.presentation.ui.locations.LocationDetailScreen
import com.rim.kmp.presentation.ui.login.LoginScreen
import com.rim.kmp.presentation.ui.login.LoginViewModel
import org.koin.compose.viewmodel.koinViewModel
import kotlin.reflect.typeOf

@Composable
fun RimNavHost(
    hasToken: Boolean,
    onLogout: () -> Unit,
    onToggleTheme: () -> Unit,
    characterNavType: NavType<Character>,
    episodeNavType: NavType<Episode>,
    locationNavType: NavType<Location>,
) {
    val navController = rememberNavController()
    val startDestination = if (hasToken) HomeRoute else LoginRoute

    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = { slideInHorizontally(initialOffsetX = { it }) },
        exitTransition = { slideOutHorizontally(targetOffsetX = { -it }) },
        popEnterTransition = { slideInHorizontally(initialOffsetX = { -it }) },
        popExitTransition = { slideOutHorizontally(targetOffsetX = { it }) },
    ) {
        composable<LoginRoute> {
            val viewModel = koinViewModel<LoginViewModel>()
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = {
                    navController.navigate(HomeRoute) {
                        popUpTo<LoginRoute> { inclusive = true }
                    }
                },
            )
        }

        composable<HomeRoute> {
            HomeScreen(
                onCharacterClick = { character -> navController.navigate(CharacterDetailRoute(character)) },
                onEpisodeClick = { episode -> navController.navigate(EpisodeDetailRoute(episode)) },
                onLocationClick = { location -> navController.navigate(LocationDetailRoute(location)) },
                onLogout = {
                    onLogout()
                    navController.navigate(LoginRoute) {
                        popUpTo<HomeRoute> { inclusive = true }
                    }
                },
                onToggleTheme = onToggleTheme,
            )
        }

        composable<CharacterDetailRoute>(
            typeMap = mapOf(typeOf<Character>() to characterNavType),
        ) { backStackEntry ->
            val route = backStackEntry.toRoute<CharacterDetailRoute>()
            CharacterDetailScreen(character = route.character, onBack = { navController.popBackStack() })
        }

        composable<EpisodeDetailRoute>(
            typeMap = mapOf(typeOf<Episode>() to episodeNavType),
        ) { backStackEntry ->
            val route = backStackEntry.toRoute<EpisodeDetailRoute>()
            EpisodeDetailScreen(episode = route.episode, onBack = { navController.popBackStack() })
        }

        composable<LocationDetailRoute>(
            typeMap = mapOf(typeOf<Location>() to locationNavType),
        ) { backStackEntry ->
            val route = backStackEntry.toRoute<LocationDetailRoute>()
            LocationDetailScreen(location = route.location, onBack = { navController.popBackStack() })
        }
    }
}