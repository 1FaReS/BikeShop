package com.fares.bikeshop.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fares.bikeshop.model.BikeShopViewModel

@Composable
fun BikeShopApp(viewModel: BikeShopViewModel = viewModel()) {
    val navController = rememberNavController()
    val state by viewModel.state
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route.orEmpty()
    val topLevelRoutes = BottomDestinations.map { it.route }.toSet()
    val showBottomBar = currentRoute in topLevelRoutes && currentRoute != "cart"

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        bottomBar = {
            if (showBottomBar) {
                BottomNavBar(
                    selectedRoute = currentRoute,
                    cartCount = state.itemCount,
                    onSelect = { destination ->
                        navController.navigate(destination.route) {
                            popUpTo("home") { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.fillMaxSize().padding(bottom = if (showBottomBar) padding.calculateBottomPadding() else 0.dp),
        ) {
            composable("home") {
                HomeScreen(
                    state = state,
                    onSearchChange = viewModel::updateSearch,
                    onCategorySelected = viewModel::selectCategory,
                    onProductSelected = { navController.navigate("product/$it") },
                    onFavorite = viewModel::toggleFavorite,
                    onCart = { navController.navigate("cart") },
                )
            }
            composable(
                route = "product/{productId}",
                arguments = listOf(navArgument("productId") { type = NavType.IntType }),
            ) { entry ->
                val productId = entry.arguments?.getInt("productId") ?: return@composable
                val product = state.products.firstOrNull { it.id == productId } ?: return@composable
                ProductScreen(
                    product = product,
                    isFavorite = product.id in state.favorites,
                    onBack = navController::popBackStack,
                    onFavorite = { viewModel.toggleFavorite(product.id) },
                    onAddToCart = {
                        viewModel.addToCart(product.id)
                        navController.navigate("cart")
                    },
                )
            }
            composable("cart") {
                CartScreen(
                    state = state,
                    onBack = navController::popBackStack,
                    onIncrement = viewModel::increment,
                    onDecrement = viewModel::decrement,
                    onPromoChange = viewModel::updatePromo,
                    onApplyPromo = viewModel::applyPromo,
                    onCheckout = { navController.navigate("checkout") },
                    onContinueShopping = {
                        navController.navigate("home") {
                            popUpTo("home") { inclusive = true }
                        }
                    },
                )
            }
            composable("checkout") {
                CheckoutScreen(
                    state = state,
                    onBack = navController::popBackStack,
                    onOrderPlaced = viewModel::placeOrder,
                    onDone = {
                        viewModel.clearOrderConfirmation()
                        navController.navigate("home") { popUpTo("home") { inclusive = true } }
                    },
                )
            }
            composable("explore") {
                ExploreScreen(state, onProductSelected = { navController.navigate("product/$it") })
            }
            composable("profile") { ProfileScreen() }
            composable("orders") { OrdersScreen(orders = state.completedOrders) }
        }
    }
}
