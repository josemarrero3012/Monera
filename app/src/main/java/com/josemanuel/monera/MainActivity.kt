package com.josemanuel.monera

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        //Contenedor de la aplicación
        val app = application as MoneraApplication
        val factory = OperacionViewModelFactory(app.repositorio)

        setContent {
            MoneraTheme {
                val viewModel: OperacionViewModel = viewModel(factory = factory)
                // CORREGIDO: antes se llamaba directamente a PantallaPrincipal, así que
                // MoneraApp (con la barra superior, la inferior y la navegación) nunca se mostraba.
                MoneraApp(viewModel = viewModel)
            }
        }
    }
}

//Voy a montar la estructura principal de la interfaz que me recomendó la IA
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoneraApp(viewModel: OperacionViewModel) {

    //Nos permite cambiar de pantalla
    val navController = rememberNavController()

    // Observamos en tiempo real qué destino está activo en la pila de navegación.
    // Lo necesito antes de dibujar para saber qué título poner y qué pestaña marcar.
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = navBackStackEntry?.destination?.route

    //Con esta varible voy a conseguir que el título sea visible al cambiar entre pantallas y vaya cambiando
    val tituloPantalla = when (rutaActual) {
        Ruta.PerfilScreen.path -> "Perfil"
        Ruta.FormularioNuevaOperacionScreen.path -> "Nueva operación"
        Ruta.ListaOperacionesScreen.path -> "Mis operaciones"
        else -> "Detalle de operación"
    }

    //La lista de operaciones vendrá de Room a través del ViewModel, y collectAsStateWithLifecycle convierte el StateFlow en estado de Compose.

    val listaOperaciones by viewModel.listaOperaciones.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = tituloPantalla) }
            )
        },
        bottomBar = {
            NavigationBar {
                listOf(Ruta.PerfilScreen, Ruta.ListaOperacionesScreen, Ruta.FormularioNuevaOperacionScreen).forEach { ruta ->
                    NavigationBarItem(
                        selected = rutaActual == ruta.path,
                        // CORREGIDO: "icon" es un parámetro obligatorio de NavigationBarItem.
                        // Usamos el icono y el texto que ya definimos en la sealed class Ruta.
                        icon = { Icon(imageVector = ruta.icon, contentDescription = ruta.label) },
                        label = { Text(text = ruta.label) },
                        onClick = {
                            // Evita navegar a la pestaña en la que ya estamos.
                            if (rutaActual != ruta.path) {
                                navController.navigate(ruta.path) {
                                    // Vacía la pila hasta la pantalla inicial, guardando su estado.
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    // No apila copias de la misma pantalla.
                                    launchSingleTop = true
                                    // Recupera el estado (scroll, textos...) al volver.
                                    restoreState = true
                                }
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        // CORREGIDO: Scaffold necesita un último bloque "content" con lo que va en el centro.
        // innerPadding es el espacio que ocupan las barras; lo aplicamos para que el
        // contenido no quede tapado por la TopAppBar ni por la NavigationBar.
        NavHost(
            navController = navController,
            startDestination = Ruta.PerfilScreen.path,
            modifier = Modifier.padding(innerPadding)
        ) {

            // PANTALLA DE PERFIL: no recibe ViewModel, solo la lista para las estadísticas
            composable(Ruta.PerfilScreen.path) {
                // NUEVO: le pasamos la lista de operaciones para calcular las estadísticas.
                // listaOperaciones ya estaba declarada arriba (collectAsStateWithLifecycle)
                // pero no se usaba; ahora sí, sin crear otro ViewModel ni tocar el DAO.
                PerfilScreen(operaciones = listaOperaciones)
            }

            // Cada composable(ruta) indica qué pantalla se dibuja para esa ruta
            composable(Ruta.ListaOperacionesScreen.path) {
                PantallaPrincipal(
                    viewModel = viewModel,
                    // Aquí SÍ se navega: construimos "detalle/5" con el id que nos avisa la lista
                    onOperacionClick = { id ->
                        navController.navigate(Ruta.DetalleScreen.crearRuta(id))
                    },
                    // NUEVO: botón "Añadir operación" de la pantalla vacía.
                    // Vamos al formulario con LAS MISMAS opciones que la barra inferior, porque
                    // el formulario es una pestaña: así la pestaña "Nueva operación" queda
                    // marcada y no se apilan pantallas repetidas al ir y volver.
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
                FormularioNuevaOperacion(viewModel = viewModel)
            }

            // PANTALLA DE DETALLE: ruta con parámetro "detalle/{operacionId}"
            composable(
                route = Ruta.DetalleScreen.path,
                // Declaramos el parámetro: su nombre tiene que ser IGUAL que el de las llaves
                // de la ruta, y le decimos que es un número entero (IntType)
                arguments = listOf(navArgument("operacionId") { type = NavType.IntType })
            ) { backStackEntry ->
                // Sacamos el id de la ruta. Si por lo que sea no llega, usamos 0
                val id = backStackEntry.arguments?.getInt("operacionId") ?: 0

                // El ViewModel de detalle necesita el repositorio, que está en MoneraApplication
                val app = LocalContext.current.applicationContext as MoneraApplication
                val detalleViewModel: DetalleOperacionViewModel =
                    viewModel(factory = DetalleOperacionViewModelFactory(app.repositorio))

                DetalleOperacionScreen(
                    operacionId = id,
                    viewModel = detalleViewModel,
                    onVolver = { navController.popBackStack() }, // quita el detalle de la pila y vuelve a la lista
                    onEditar = { }                               // se conectará en la Parte 2 (Editar)
                )
            }
        }
    }
}