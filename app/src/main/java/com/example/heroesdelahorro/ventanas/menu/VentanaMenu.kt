// app/src/main/java/com/example/heroesdelahorro/ventanas/menu/VentanaMenu.kt
package com.example.heroesdelahorro.ventanas.menu
import androidx.compose.ui.unit.sp

import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.ui.text.style.TextAlign
import kotlin.math.min
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration

import com.example.heroesdelahorro.pasillos.AppRuta
import com.example.heroesdelahorro.ventanas.tareas.VentanaTareas
import com.example.heroesdelahorro.ventanas.calendario.VentanaCalendario
import com.example.heroesdelahorro.ventanas.perfil.VentanaPerfil
import com.example.heroesdelahorro.ventanas.tienda.VentanaTienda
import com.example.heroesdelahorro.ventanas.quiz.VentanaQuiz
import com.example.heroesdelahorro.memoria.repositorio.AuthRepo
import com.example.heroesdelahorro.memoria.repositorio.FirestoreRepo

/* ===== Paleta coherente con login ===== */
private val BlueStart = Color(0xFF0A77FF)
private val BlueEnd   = Color(0xFF0CB2FF)
private val White     = Color.White
private val TextOnBlue= Color.White
private val TextDark  = Color(0xFF1F2937)

/* Limitar ancho útil (S25 Ultra vs emulador) */
private val MaxPhoneContentWidth = 430.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VentanaMenuConDrawer(
    nav: NavHostController,
    content: @Composable () -> Unit
) {
    // Responsivo por lado corto
    val cfg = LocalConfiguration.current
    val minSide = min(cfg.screenWidthDp, cfg.screenHeightDp).coerceAtLeast(360)
    val scale = (minSide / 411f)
    fun Int.s() = (this * scale).dp
    fun Float.s() = (this * scale).dp


    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val halfWidth = (cfg.screenWidthDp * 0.5f).dp


    // ========= Firestore (misma fuente que Perfil) =========
    val auth = remember { AuthRepo() }
    val uid = auth.uid ?: FirebaseAuth.getInstance().currentUser?.uid




    if (uid == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Text("Cargando usuario...", color = TextDark)
        }
        return
    }

    val walletRepo = remember(uid) { FirestoreRepo(uid) }

    var coins by remember { mutableStateOf(0) }
    var lives by remember { mutableStateOf(0) }
    var debt  by remember { mutableStateOf(0) }

    DisposableEffect(uid) {
        val reg: ListenerRegistration = walletRepo.listenWallet { w ->
            coins = w.coins
            lives = w.lives
            debt  = w.debt
        }
        onDispose { reg.remove() }
    }

    val coinsDisplay = coins - debt  // 👈 igual que coinsNet en Perfil

    // Nombre del usuario para mostrar en la barra azul
    val currentUser = FirebaseAuth.getInstance().currentUser
    val displayName = currentUser?.displayName
        ?: currentUser?.email
        ?: "Héroe del Ahorro"

    // Ruta actual para remarcar seleccionados y ocultar TopBar en Perfil
    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showTopBar = currentRoute != AppRuta.Perfil.ruta

    val nameFontSize = when {
        displayName.length <= 14 -> (25 * scale).sp   // corto → grande
        displayName.length <= 22 -> (20 * scale).sp   // medio → mediano
        else -> (16 * scale).sp                       // muy largo → más chico
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = true,
        scrimColor = Color.Black.copy(alpha = 0.35f),
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier
                    .width(halfWidth)
                    .fillMaxHeight(),
                drawerContainerColor = Color.Transparent,
                drawerContentColor = Color.Unspecified
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(BlueStart, BlueEnd)))
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    DrawerSimple(
                        nav = nav,
                        currentRoute = currentRoute,
                        onClose = { scope.launch { drawerState.close() } },
                        scale = scale
                    )
                }
            }
        }
    ) {
        Scaffold(
            contentWindowInsets = WindowInsets(0),
            topBar = {
                if (showTopBar) {
                    TopBlueBar(
                        scale = scale,
                        userName = displayName,
                        coins = coinsDisplay,
                        lives = lives,
                        onProfileClick = { nav.navigate(AppRuta.Perfil.ruta) }, // 👈 icono usuario
                        onMenuClick = { scope.launch { drawerState.open() } }     // 👈 icono menú
                    )
                }
            },
            bottomBar = {
                BottomBlueBar(
                    scale = scale,
                    nav = nav,
                    onMenuClick = { scope.launch { drawerState.open() } }
                )
            },
            containerColor = White
        ) { inner ->
            Box(
                Modifier
                    .padding(inner)
                    .let {
                        if (showTopBar)
                            it.windowInsetsPadding(WindowInsets.safeDrawing)
                        else
                            it.windowInsetsPadding(
                                WindowInsets.safeDrawing.only(
                                    WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
                                )
                            )
                    }
                    .background(White)
                    .fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    Modifier
                        .fillMaxHeight()
                        .widthIn(max = MaxPhoneContentWidth)
                        .fillMaxWidth()
                ) {
                    content()
                }
            }
        }
    }
}


/* ------------------ Drawer simple ------------------ */
@Composable
private fun DrawerSimple(
    nav: NavHostController,
    currentRoute: String?,
    onClose: () -> Unit,
    scale: Float
) {
    fun Int.s() = (this * scale).dp

    val userName = FirebaseAuth.getInstance().currentUser?.displayName ?: "Héroe del Ahorro"

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.s())
    ) {
        Text(
            text = "HÉROES DEL AHORRO",
            color = TextOnBlue,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (18 * scale).sp,
            modifier = Modifier.padding(bottom = 10.s(), start = 4.s(), end = 4.s(), top = 6.s())
        )

        Surface(
            shape = RoundedCornerShape(22.s()),
            color = White,
            tonalElevation = 0.dp,
            shadowElevation = 6.s(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                Modifier
                    .padding(horizontal = 16.s(), vertical = 14.s()),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(56.s())
                        .clip(CircleShape)
                        .background(Color(0xFFEAF2FF)),
                    contentAlignment = Alignment.Center
                ) { Text("🙂", fontSize = (28 * scale).sp) }

                Spacer(Modifier.width(12.s()))
                Text(userName, color = TextDark, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(14.s()))

        DrawerItemSelectable(
            icon = android.R.drawable.ic_menu_agenda,
            title = "Tareas",
            selected = currentRoute == AppRuta.Tareas.ruta
        ) { onClose(); nav.navigate(AppRuta.Tareas.ruta) }

        DrawerItemSelectable(
            icon = android.R.drawable.ic_menu_today,
            title = "Calendario",
            selected = currentRoute == AppRuta.Calendario.ruta
        ) { onClose(); nav.navigate(AppRuta.Calendario.ruta) }

        DrawerItemSelectable(
            icon = android.R.drawable.ic_menu_myplaces,
            title = "Mi Perfil",
            selected = currentRoute == AppRuta.Perfil.ruta
        ) { onClose(); nav.navigate(AppRuta.Perfil.ruta) }

        DrawerItemSelectable(
            icon = android.R.drawable.ic_menu_sort_by_size,
            title = "Categoría",
            selected = currentRoute == AppRuta.NuevaCategoria.ruta
        ) { onClose(); nav.navigate(AppRuta.NuevaCategoria.ruta) }

        DrawerItemSelectable(
            icon = android.R.drawable.ic_menu_view,
            title = "Tienda",
            selected = currentRoute == AppRuta.Tienda.ruta
        ) { onClose(); nav.navigate(AppRuta.Tienda.ruta) }

        DrawerItemSelectable(
            icon = android.R.drawable.ic_menu_help,
            title = "Quiz",
            selected = currentRoute == AppRuta.Quiz.ruta
        ) { onClose(); nav.navigate(AppRuta.Quiz.ruta) }

        Spacer(Modifier.height(8.s()))
    }
}

@Composable
private fun DrawerItemSelectable(
    icon: Int,
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bg   = if (selected) Color.White else Color.Transparent
    val tint = if (selected) BlueStart else TextOnBlue

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(painter = painterResource(icon), contentDescription = title, tint = tint)
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            color = tint,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}
/* ------------------ TOP BAR AZUL ARRIBA ------------------ */

@Composable
private fun TopBlueBar(
    scale: Float,
    userName: String,
    coins: Int,
    lives: Int,
    onProfileClick: () -> Unit,
    onMenuClick: () -> Unit
) {
    fun Int.s() = (this * scale).dp
    fun Float.s() = (this * scale).dp

    // Nombre en MAYÚSCULAS
    val displayName = userName.uppercase()

    // 👇 Empezamos con letra GRANDE y la vamos achicando hasta que quepa
    var nameFontSize by remember(displayName) { mutableStateOf(28f * scale) } // tamaño inicial grande
    val minFontSize = 12f * scale                                             // mínimo permitido

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(BlueStart, BlueEnd)))
    ) {
        Row(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.statusBars)
                .fillMaxWidth()
                .padding(horizontal = 16.s(), vertical = 10.s()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 👤 IZQUIERDA: avatar + nombre (con MÁS espacio para el texto)
            Row(
                modifier = Modifier.weight(1.8f), // 👈 le damos MÁS ancho al bloque del nombre
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(
                    modifier = Modifier
                        .width(45.s())
                        .height(45.s())
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.37f))
                        .clickable { onProfileClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(android.R.drawable.ic_menu_myplaces),
                        contentDescription = "Perfil",
                        tint = TextOnBlue,
                        modifier = Modifier.size(31.s())
                    )
                }

                Spacer(Modifier.width(8.s()))

                Column(
                    modifier = Modifier
                        .padding(top = 4.s())
                        .fillMaxWidth(),                 // 👈 usa TODO el ancho disponible
                    horizontalAlignment = Alignment.Start
                ) {
                    // 🔤 NOMBRE AUTO-AJUSTABLE A TODO ESE ESPACIO
                    Text(
                        text = displayName,
                        color = TextOnBlue,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = nameFontSize.sp,
                        maxLines = 1,
                        softWrap = false,
                        onTextLayout = { result ->
                            // Si se sale del ancho, bajamos un poco el tamaño
                            if (result.didOverflowWidth && nameFontSize > minFontSize) {
                                nameFontSize -= 1f
                            }
                        }
                    )
                    Text(
                        text = "HÉROE DEL AHORRO",
                        color = TextOnBlue.copy(alpha = 0.85f),
                        fontSize = (11 * scale).sp,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            // 🧊 Espacio que empuja todo lo demás a la derecha (un poco menor ahora)
            Spacer(modifier = Modifier.weight(0.7f))

            // 👉 DERECHA: VIDAS + MONEDAS + MENÚ PEGADOS
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                // 💖 Vidas
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        lives.toString(),
                        color = TextOnBlue,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.width(4.s()))
                    Text("❤", color = TextOnBlue, fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.width(12.s()))

                // 🪙 Monedas
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        coins.toString(),
                        color = TextOnBlue,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.width(4.s()))
                    Text("🪙", color = TextOnBlue, fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.width(8.s()))

                // ☰ Botón de menú
                Box(
                    modifier = Modifier
                        .width(50.s())
                        .height(45.s())
                        .clip(RoundedCornerShape(12.s()))
                        .background(Color.White.copy(alpha = 0.37f))
                        .clickable { onMenuClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "☰",
                        color = TextOnBlue,
                        fontSize = (26 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/* ------------------ BOTTOM BAR AZUL ------------------ */
@Composable
private fun BottomBlueBar(
    scale: Float,
    nav: NavHostController,
    onMenuClick: () -> Unit
) {
    val backStack = nav.currentBackStackEntryAsState()
    val currentRoute = backStack.value?.destination?.route
    fun Int.s() = (this * scale).dp

    Row(
        modifier = Modifier
            .background(Brush.verticalGradient(listOf(BlueStart, BlueEnd)))
            .windowInsetsPadding(WindowInsets.navigationBars)
            .fillMaxWidth()
            .padding(vertical = 12.s(), horizontal = 24.s()),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val selTareas = currentRoute == AppRuta.Tareas.ruta
        BottomItemBlue(
            icon = android.R.drawable.ic_menu_agenda,
            label = "Tareas",
            selected = selTareas
        ) {
            nav.navigate(AppRuta.Tareas.ruta) {
                launchSingleTop = true
                restoreState = true
                popUpTo(AppRuta.Tareas.ruta) { inclusive = false }
            }
        }

        val selCal = currentRoute == AppRuta.Calendario.ruta
        BottomItemBlue(
            icon = android.R.drawable.ic_menu_today,
            label = "Calendario",
            selected = selCal
        ) {
            nav.navigate(AppRuta.Calendario.ruta) {
                launchSingleTop = true
                restoreState = true
                popUpTo(AppRuta.Tareas.ruta) { inclusive = false }
            }
        }
    }
}

@Composable
private fun BottomItemBlue(
    icon: Int,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bg = if (selected) Color.White.copy(alpha = 0.18f) else Color.Transparent
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(bg)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Icon(painter = painterResource(icon), contentDescription = label, tint = TextOnBlue)
        Spacer(Modifier.width(8.dp))
        Text(label, color = TextOnBlue, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
    }
}

/* ------------------ RootScreen ------------------ */
@Composable
fun RootScreen(nav: NavHostController) {
    VentanaMenuConDrawer(nav = nav) {
        NavHost(
            navController = nav,
            startDestination = AppRuta.Tareas.ruta
        ) {
            composable(AppRuta.Tareas.ruta)        { VentanaTareas(nav) }
            composable(AppRuta.Perfil.ruta)        { VentanaPerfil(nav = nav) }
            composable(AppRuta.Tienda.ruta)        { VentanaTienda(nav = nav) }
            composable(AppRuta.Calendario.ruta)    { VentanaCalendario(nav = nav) }
            composable(AppRuta.NuevaCategoria.ruta){ Text("Pantalla Nueva Categoría aún en versión BETA") }
            composable(AppRuta.Quiz.ruta)          { VentanaQuiz(nav) }
        }
    }
}
