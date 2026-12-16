package com.example.seruido.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.seruido.data.TipoRegistro
import com.example.seruido.ui.components.LogoSeruido
import com.example.seruido.ui.screens.AjustesScreen
import com.example.seruido.ui.screens.AnadirScreen
import com.example.seruido.ui.screens.EstadisticasScreen
import com.example.seruido.ui.screens.HistorialScreen
import com.example.seruido.ui.screens.InicioScreen
import com.example.seruido.ui.screens.LoginScreen
import com.example.seruido.ui.screens.MapaScreen
import com.example.seruido.ui.screens.MedirScreen
import com.example.seruido.ui.screens.SimuladorWapScreen
import com.example.seruido.ui.screens.XhtmlWebScreen
import com.example.seruido.ui.theme.SeruidoColores
import com.example.seruido.util.comoDb
import com.example.seruido.viewmodel.MedicionViewModel
import com.example.seruido.viewmodel.SeruidoViewModel
import kotlinx.coroutines.launch

@Composable
fun SeruidoApp(vm: SeruidoViewModel, medicionVm: MedicionViewModel) {
    val usuario by vm.usuario.collectAsState()
    val nombre = usuario
    if (nombre == null) {
        LoginScreen(alIniciar = { u, c -> vm.iniciarSesion(u, c) })
    } else {
        Principal(nombre, vm, medicionVm)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Principal(usuario: String, vm: SeruidoViewModel, medicionVm: MedicionViewModel) {
    val registros by vm.registros.collectAsState()
    val ajustes by vm.ajustes.collectAsState()
    var destino by rememberSaveable { mutableStateOf(Destino.INICIO) }
    val estadoMenu = rememberDrawerState(DrawerValue.Closed)
    val alcance = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    fun ir(nuevo: Destino) {
        destino = nuevo
        alcance.launch { estadoMenu.close() }
    }

    fun mensaje(texto: String) {
        alcance.launch { snackbar.showSnackbar(texto) }
    }

    BackHandler(enabled = estadoMenu.isOpen || destino != Destino.INICIO) {
        if (estadoMenu.isOpen) alcance.launch { estadoMenu.close() } else destino = Destino.INICIO
    }

    val coloresItem = NavigationDrawerItemDefaults.colors(
        selectedContainerColor = SeruidoColores.TarjetaClara,
        unselectedContainerColor = SeruidoColores.Tarjeta,
        selectedIconColor = SeruidoColores.Azul,
        unselectedIconColor = SeruidoColores.Gris,
        selectedTextColor = SeruidoColores.Blanco,
        unselectedTextColor = SeruidoColores.Gris
    )

    ModalNavigationDrawer(
        drawerState = estadoMenu,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = SeruidoColores.Tarjeta) {
                Row(
                    Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LogoSeruido(tamano = 44.dp)
                    Column(Modifier.padding(start = 12.dp)) {
                        Text("SERUIDO", color = SeruidoColores.Azul, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        Text(usuario, color = SeruidoColores.Gris, fontSize = 12.sp)
                    }
                }
                HorizontalDivider(color = SeruidoColores.TarjetaClara)
                Spacer(Modifier.height(8.dp))
                Destino.entries.forEach { item ->
                    NavigationDrawerItem(
                        label = { Text(item.titulo) },
                        icon = { Icon(item.icono, contentDescription = null) },
                        selected = item == destino,
                        onClick = { ir(item) },
                        colors = coloresItem,
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }
                HorizontalDivider(
                    color = SeruidoColores.TarjetaClara,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                NavigationDrawerItem(
                    label = { Text("Cerrar sesión") },
                    icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
                    selected = false,
                    onClick = {
                        medicionVm.detener()
                        vm.cerrarSesion()
                    },
                    colors = coloresItem,
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }
        }
    ) {
        Scaffold(
            containerColor = SeruidoColores.Fondo,
            snackbarHost = { SnackbarHost(snackbar) },
            topBar = {
                TopAppBar(
                    title = { Text(destino.titulo, fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = { alcance.launch { estadoMenu.open() } }) {
                            Icon(Icons.Filled.Menu, contentDescription = "Abrir menú")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = SeruidoColores.Fondo,
                        titleContentColor = SeruidoColores.Blanco,
                        navigationIconContentColor = SeruidoColores.Blanco
                    )
                )
            }
        ) { relleno ->
            Box(Modifier.padding(relleno)) {
                when (destino) {
                    Destino.INICIO -> InicioScreen(usuario, registros) { ir(it) }
                    Destino.MAPA -> MapaScreen(registros)
                    Destino.MEDIR -> MedirScreen(
                        medicionVm, ajustes.umbralDb, ajustes.alertasActivas
                    ) { zona, db, comentario, ubicacion ->
                        val alerta = vm.guardarRegistro(zona, db, comentario, TipoRegistro.MEDICION, ubicacion)
                        mensaje(
                            if (alerta) "⚠ Medición guardada: supera tu umbral de ${ajustes.umbralDb.comoDb()} dB"
                            else "Medición guardada en el historial"
                        )
                    }
                    Destino.ANADIR -> AnadirScreen { zona, db, comentario, ubicacion ->
                        val alerta = vm.guardarRegistro(zona, db, comentario, TipoRegistro.MANUAL, ubicacion)
                        mensaje(
                            if (alerta) "⚠ Registro guardado: supera tu umbral de ${ajustes.umbralDb.comoDb()} dB"
                            else "Registro guardado correctamente"
                        )
                    }
                    Destino.HISTORIAL -> HistorialScreen(registros) { id ->
                        vm.eliminarRegistro(id)
                        mensaje("Registro eliminado")
                    }
                    Destino.ESTADISTICAS -> EstadisticasScreen(registros, ajustes)
                    Destino.AJUSTES -> AjustesScreen(ajustes) { vm.actualizarAjustes(it) }
                    Destino.SIMULADOR_WAP -> SimuladorWapScreen()
                    Destino.XHTML_MP -> XhtmlWebScreen()
                }
            }
        }
    }
}
