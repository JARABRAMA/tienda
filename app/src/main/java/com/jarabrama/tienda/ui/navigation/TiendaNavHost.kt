package com.jarabrama.tienda.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.jarabrama.tienda.R
import com.jarabrama.tienda.ui.screens.FiadosScreen
import com.jarabrama.tienda.ui.screens.InicioScreen
import com.jarabrama.tienda.ui.screens.InventarioScreen
import com.jarabrama.tienda.ui.screens.LoginScreen
import com.jarabrama.tienda.ui.screens.NewProductScreen
import com.jarabrama.tienda.ui.screens.ProductDetailScreen
import com.jarabrama.tienda.ui.screens.ReportesScreen
import com.jarabrama.tienda.ui.screens.VentasScreen
import com.jarabrama.tienda.ui.viemodels.InventarioViewModel
import com.jarabrama.tienda.ui.viemodels.LoginViewModel
import com.jarabrama.tienda.ui.viemodels.NewProductViewModel
import com.jarabrama.tienda.ui.viemodels.ProductDetailViewModel
import com.jarabrama.tienda.ui.events.InventarioEvent
import kotlinx.coroutines.launch

private const val INVENTORY_REFRESH_KEY = "inventory_refresh"

object Routes {
    const val LOGIN = "login"
    const val INICIO = "inicio"
    const val INVENTARIO = "inventario"
    const val NUEVO_PRODUCTO = "nuevo_producto"
    const val PRODUCT_DETAIL = "product_detail/{productId}"
    const val VENTAS = "ventas"
    const val FIADOS = "fiados"
    const val REPORTES = "reportes"

    fun productDetail(productId: String): String = "product_detail/$productId"
}

enum class BottomDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    Inicio(Routes.INICIO, "Inicio", Icons.Filled.Home),
    Inventario(Routes.INVENTARIO, "Inventario", Icons.AutoMirrored.Filled.List),
    Ventas(Routes.VENTAS, "Ventas", Icons.Filled.ShoppingCart),
    Fiados(Routes.FIADOS, "Fiados", Icons.Filled.Person),
    Reportes(Routes.REPORTES, "Reportes", Icons.Filled.Info),
}

@Composable
fun TiendaNavHost(
    navController: NavHostController = rememberNavController(),
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = BottomDestination.entries.any { it.route == currentRoute }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val productCreatedMessage = stringResource(R.string.product_created)
    val addNewBatchLabel = stringResource(R.string.add_new_batch)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                BottomBar(
                    currentRoute = currentRoute,
                    onDestinationSelected = { destination ->
                        navController.navigate(destination.route) {
                            popUpTo(Routes.INICIO) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.LOGIN,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Routes.LOGIN) {
                val viewModel: LoginViewModel = hiltViewModel()
                val state by viewModel.state.collectAsStateWithLifecycle()


                LoginScreen(
                    onLoginSuccess = {
                        navController.navigate(Routes.INICIO) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    state = state,
                    onEvent = viewModel::onEvent
                )
            }
            composable(Routes.INICIO) { InicioScreen() }
            composable(Routes.INVENTARIO) { backStackEntry ->
                val viewModel: InventarioViewModel = hiltViewModel()
                val state by viewModel.state.collectAsStateWithLifecycle()
                val shouldRefresh by backStackEntry.savedStateHandle
                    .getStateFlow(INVENTORY_REFRESH_KEY, false)
                    .collectAsStateWithLifecycle()

                LaunchedEffect(shouldRefresh) {
                    if (shouldRefresh) {
                        viewModel.onEvent(InventarioEvent.OnRefresh)
                        backStackEntry.savedStateHandle[INVENTORY_REFRESH_KEY] = false
                    }
                }

                InventarioScreen(
                    onNewProductClick = { navController.navigate(Routes.NUEVO_PRODUCTO) },
                    onProductClick = { product ->
                        product.id?.toString()?.let { id ->
                            navController.navigate(Routes.productDetail(id))
                        }
                    },
                    state = state,
                    onEvent = viewModel::onEvent,
                )
            }
            composable(Routes.NUEVO_PRODUCTO) {
                val viewModel: NewProductViewModel = hiltViewModel()
                val state by viewModel.state.collectAsStateWithLifecycle()
                NewProductScreen(
                    state = state,
                    onEvent = viewModel::onEvent,
                    onBack = { navController.popBackStack() },
                    onSaveSuccess = { productId ->
                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set(INVENTORY_REFRESH_KEY, true)
                        navController.popBackStack()
                        coroutineScope.launch {
                            val result = snackbarHostState.showSnackbar(
                                message = productCreatedMessage,
                                actionLabel = addNewBatchLabel,
                                duration = SnackbarDuration.Long,
                            )
                            if (result == SnackbarResult.ActionPerformed) {
                                navController.navigate(Routes.productDetail(productId.toString()))
                            }
                        }
                    },
                )
            }
            composable(
                route = Routes.PRODUCT_DETAIL,
                arguments = listOf(navArgument("productId") { type = NavType.StringType }),
            ) {
                val viewModel: ProductDetailViewModel = hiltViewModel()
                val state by viewModel.state.collectAsStateWithLifecycle()
                ProductDetailScreen(
                    state = state,
                    onBack = { navController.popBackStack() },
                    onBatchSaved = {
                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set(INVENTORY_REFRESH_KEY, true)
                        navController.popBackStack()
                    },
                    onEvent = viewModel::onEvent,
                )
            }
            composable(Routes.VENTAS) { VentasScreen() }
            composable(Routes.FIADOS) { FiadosScreen() }
            composable(Routes.REPORTES) { ReportesScreen() }
        }
    }
}

@Composable
private fun BottomBar(
    currentRoute: String?,
    onDestinationSelected: (BottomDestination) -> Unit,
) {
    NavigationBar {
        BottomDestination.entries.forEach { destination ->
            NavigationBarItem(
                selected = currentRoute == destination.route,
                onClick = { onDestinationSelected(destination) },
                icon = { Icon(destination.icon, contentDescription = destination.label) },
                label = { Text(destination.label) },
            )
        }
    }
}
