package com.josemanuel.monera

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.josemanuel.monera.ui.navigation.Ruta
import com.josemanuel.monera.ui.screens.DetalleOperacionScreen
import com.josemanuel.monera.ui.screens.FormularioNuevaOperacion
import com.josemanuel.monera.ui.screens.PantallaPrincipal
import com.josemanuel.monera.ui.screens.PerfilScreen
import com.josemanuel.monera.ui.theme.MoneraTheme
import com.josemanuel.monera.viewmodel.DetalleOperacionViewModel
import com.josemanuel.monera.viewmodel.DetalleOperacionViewModelFactory
import com.josemanuel.monera.viewmodel.OperacionViewModel
import com.josemanuel.monera.viewmodel.OperacionViewModelFactory
import kotlinx.coroutines.launch
import com.josemanuel.monera.ui.screens.MercadoScreen
import com.josemanuel.monera.viewmodel.MercadoViewModel
import com.josemanuel.monera.viewmodel.MercadoViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        val app = application as MoneraApplication
        val factory = OperacionViewModelFactory(app.repositorio)

        setContent {
            MoneraTheme {
                val viewModel: OperacionViewModel = viewModel(factory = factory)
                MoneraApp(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoneraApp(viewModel: OperacionViewModel) {

    val navController = rememberNavController()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = navBackStackEntry?.destination?.route

    val tituloPantalla = when (rutaActual) {
        Ruta.PerfilScreen.path -> "Mi perfil"
        Ruta.FormularioNuevaOperacionScreen.path -> "Nueva operación"
        Ruta.ListaOperacionesScreen.path -> "Mis operaciones"
        Ruta.MercadoScreen.path -> "Mercado"
        else -> "Detalle"
    }

    val enDetalle = rutaActual == Ruta.DetalleScreen.path

    val listaOperaciones by viewModel.listaOperaciones.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(text = tituloPantalla) },
                navigationIcon = {
                    if (enDetalle) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver"
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                listOf(Ruta.PerfilScreen, Ruta.MercadoScreen, Ruta.ListaOperacionesScreen, Ruta.FormularioNuevaOperacionScreen).forEach { ruta ->
                    NavigationBarItem(
                        selected = rutaActual == ruta.path ||
                            (enDetalle && ruta == Ruta.ListaOperacionesScreen),
                        icon = { Icon(imageVector = ruta.icon, contentDescription = ruta.label) },
                        label = { Text(text = ruta.label) },
                        onClick = {
                            if (rutaActual != ruta.path) {
                                navController.navigate(ruta.path) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            NavHost(
                navController = navController,
                startDestination = Ruta.PerfilScreen.path,
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
            ) {

                composable(Ruta.PerfilScreen.path) {
                    PerfilScreen(operaciones = listaOperaciones)
                }

                composable(Ruta.ListaOperacionesScreen.path) {
                    PantallaPrincipal(
                        viewModel = viewModel,
                        onOperacionClick = { id ->
                            navController.navigate(Ruta.DetalleScreen.crearRuta(id))
                        },
                        onNuevaOperacionClick = {
                            navController.navigate(Ruta.FormularioNuevaOperacionScreen.path) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
                composable(Ruta.FormularioNuevaOperacionScreen.path) {
                    FormularioNuevaOperacion(
                        viewModel = viewModel,
                        onMensaje = { texto ->
                            scope.launch { snackbarHostState.showSnackbar(texto) }
                        }
                    )
                }

                composable(
                    route = Ruta.DetalleScreen.path,
                    arguments = listOf(navArgument("operacionId") { type = NavType.IntType })
                ) { backStackEntry ->
                    val id = backStackEntry.arguments?.getInt("operacionId") ?: 0

                    val app = LocalContext.current.applicationContext as MoneraApplication
                    val detalleViewModel: DetalleOperacionViewModel =
                        viewModel(factory = DetalleOperacionViewModelFactory(app.repositorio))

                    DetalleOperacionScreen(
                        operacionId = id,
                        viewModel = detalleViewModel,
                        onVolver = { navController.popBackStack() },
                        onEditar = { }
                    )
                }

                composable(Ruta.MercadoScreen.path) {
                    val app = LocalContext.current.applicationContext as MoneraApplication
                    val mercadoViewModel: MercadoViewModel =
                        viewModel(factory = MercadoViewModelFactory(app.mercadoRepositorio))

                    MercadoScreen(viewModel = mercadoViewModel)
                }
            }
        }
    }
}
