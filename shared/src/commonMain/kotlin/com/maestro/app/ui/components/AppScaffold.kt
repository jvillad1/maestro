package com.maestro.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maestro.app.data.SessionManager
import kotlinx.datetime.LocalDate
import kotlinx.datetime.isoDayNumber
import com.maestro.app.dev.USE_MOCK
import com.maestro.app.navigation.LocalNavigate
import com.maestro.app.navigation.Screen
import com.maestro.app.theme.MaestroColors
import com.maestro.app.theme.frauncesFamily

data class NavTab(val screen: Screen, val label: String, val icon: ImageVector) {
    /** La pestaña de Estudiantes sigue marcada en el detalle de un estudiante. */
    fun isSelected(current: Screen): Boolean =
        current == screen || (screen == Screen.Students && current is Screen.StudentDetail)
}

val navTabs = listOf(
    NavTab(Screen.Dashboard,  "Inicio",      Icons.Default.Home),
    NavTab(Screen.Students,   "Estudiantes", Icons.Default.Person),
    NavTab(Screen.Classes,    "Clases",      Icons.Default.DateRange),
    NavTab(Screen.Finances,   "Finanzas",    Icons.Default.Payments),
    NavTab(Screen.Tasks,      "Tareas",      Icons.Default.CheckCircle),
    NavTab(Screen.Events,     "Agenda",      Icons.Default.Event),
    NavTab(Screen.Metronome,  "Metrónomo",   Icons.Default.MusicNote),
    NavTab(Screen.Guide,      "Guía",        Icons.Default.MenuBook),
)

// Five-line music staff — decorative gold divider
@Composable
fun Pentagram(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxWidth().height(14.dp)) {
        val color = Color(0xFFC9A84C).copy(alpha = 0.45f)
        listOf(0f, 3f, 6f, 9f, 12f).forEach { y ->
            drawLine(color, Offset(0f, y.dp.toPx()), Offset(size.width, y.dp.toPx()), 0.6.dp.toPx())
        }
    }
}

// Sidebar avatar with initials
@Composable
private fun InitialsAvatar(name: String, size: Int = 36, bgColor: Color = MaestroColors.Terra) {
    val initials = name.split(" ").take(2).mapNotNull { it.firstOrNull()?.uppercase() }.joinToString("")
    Box(
        modifier = Modifier.size(size.dp).background(bgColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(initials, color = MaestroColors.White, fontWeight = FontWeight.Bold, fontSize = (size * 0.38f).sp)
    }
}

@Composable
fun MaestroSidebar(
    currentScreen: Screen,
    userName: String = "",
    onLogout: () -> Unit = {}
) {
    val navigate = LocalNavigate.current
    Column(
        modifier = Modifier
            .width(248.dp)
            .fillMaxHeight()
            .background(MaestroColors.Cream)
    ) {
        Box(modifier = Modifier.fillMaxHeight().weight(1f)) {
            // Right border
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(MaestroColors.LightGold)
                    .align(Alignment.CenterEnd)
            )

            Column(modifier = Modifier.fillMaxSize()) {
                // Logo area
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(MaestroColors.Gold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("𝄞", fontSize = 20.sp, color = MaestroColors.Espresso)
                    }
                    Text(
                        "MAESTRO",
                        color = MaestroColors.Espresso,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.4.sp
                    )
                }

                // Pentagram divider
                Pentagram(modifier = Modifier.padding(horizontal = 20.dp))
                Spacer(Modifier.height(12.dp))

                // Nav items
                navTabs.forEach { tab ->
                    val selected = tab.isSelected(currentScreen)
                    SidebarNavItem(tab = tab, selected = selected) {
                        navigate(tab.screen)
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // User profile footer
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 0.dp),
                    color = MaestroColors.LightGold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val displayName = if (userName.isNotBlank()) userName else "Profesor"
                    InitialsAvatar(displayName, size = 36)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(displayName, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaestroColors.Espresso)
                        Text("Profesora · Piano", fontSize = 11.sp, color = MaestroColors.Muted)
                    }
                    IconButton(onClick = onLogout, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Cerrar sesión",
                            tint = MaestroColors.Muted, modifier = Modifier.size(18.dp))
                    }
                }

                if (USE_MOCK) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaestroColors.Terra.copy(alpha = 0.10f))
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "● MODO DEMO",
                            fontSize = 9.sp,
                            color = MaestroColors.Terra,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SidebarNavItem(tab: NavTab, selected: Boolean, onClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 1.dp)) {
        if (selected) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .matchParentSize()
                    .background(MaestroColors.Terra, RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp))
                    .align(Alignment.CenterStart)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (selected) MaestroColors.White else Color.Transparent,
                    RoundedCornerShape(10.dp)
                )
                .clickable { onClick() }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                tab.icon,
                contentDescription = tab.label,
                tint = if (selected) MaestroColors.Terra else MaestroColors.Muted,
                modifier = Modifier.size(18.dp)
            )
            Text(
                tab.label,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selected) MaestroColors.Espresso else MaestroColors.Muted
            )
            if (selected) {
                Spacer(Modifier.weight(1f))
                Text("·", fontSize = 16.sp, color = MaestroColors.Gold, fontStyle = FontStyle.Normal)
            }
        }
    }
}

// Expansive header — only Dashboard
@Composable
fun MaestroExpansiveHeader(
    userName: String,
    dateLabel: String,
    subtitle: String,
    onNewClass: () -> Unit,
    onToday: () -> Unit = {}
) {
    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaestroColors.Espresso)
        ) {
            // Decorative pentagram watermark
            Box(modifier = Modifier.align(Alignment.CenterEnd).padding(end = 20.dp, top = 20.dp)) {
                Canvas(modifier = Modifier.width(280.dp).height(60.dp)) {
                    val color = Color(0xFFC9A84C).copy(alpha = 0.10f)
                    listOf(0f, 10f, 20f, 30f, 40f).forEach { y ->
                        drawLine(color, Offset(0f, y.dp.toPx()), Offset(size.width, y.dp.toPx()), 0.8.dp.toPx())
                    }
                }
            }

            val compact = LocalWindowWidthClass.current == WindowWidthClass.Compact
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (compact) 16.dp else 28.dp, vertical = if (compact) 14.dp else 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Date line
                Text(
                    dateLabel.uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaestroColors.Gold,
                    letterSpacing = 1.4.sp
                )

                // Greeting + actions — side by side on desktop, stacked on phones
                val greeting: @Composable () -> Unit = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val firstName = userName.split(" ").firstOrNull()?.takeIf { it.isNotBlank() }
                        val fraunces = frauncesFamily()
                        Row {
                            Text(
                                if (firstName != null) "Hola, " else "Hola.",
                                fontFamily = fraunces,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Normal,
                                color = MaestroColors.White,
                                lineHeight = 34.sp
                            )
                            if (firstName != null) {
                                Text(
                                    "$firstName.",
                                    fontFamily = fraunces,
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Normal,
                                    fontStyle = FontStyle.Italic,
                                    color = MaestroColors.Gold,
                                    lineHeight = 34.sp
                                )
                            }
                        }
                        if (subtitle.isNotBlank()) {
                            Text(
                                subtitle,
                                fontSize = 13.sp,
                                color = MaestroColors.White.copy(alpha = 0.65f),
                                lineHeight = 18.sp
                            )
                        }
                    }

                }

                val actions: @Composable () -> Unit = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = onToday,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaestroColors.White),
                            border = ButtonDefaults.outlinedButtonBorder.copy(
                                brush = Brush.horizontalGradient(listOf(MaestroColors.White.copy(alpha = 0.3f), MaestroColors.White.copy(alpha = 0.3f)))
                            ),
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.Today, contentDescription = null,
                                modifier = Modifier.size(15.dp), tint = MaestroColors.White)
                            Spacer(Modifier.width(6.dp))
                            Text("Hoy", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaestroColors.White)
                        }

                        Button(
                            onClick = onNewClass,
                            colors = ButtonDefaults.buttonColors(containerColor = MaestroColors.Gold),
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null,
                                modifier = Modifier.size(15.dp), tint = MaestroColors.Espresso)
                            Spacer(Modifier.width(6.dp))
                            Text("Nueva clase", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaestroColors.Espresso)
                        }
                    }
                }

                if (compact) {
                    greeting()
                    actions()
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        greeting()
                        actions()
                    }
                }
            }
        }
        // Gold gradient hairline
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(MaestroColors.Gold, MaestroColors.LightGold, MaestroColors.Gold.copy(alpha = 0.3f))
                    )
                )
        )
    }
}

// Compact header — all other screens
@Composable
fun MaestroCompactHeader(
    pageTitle: String,
    breadcrumb: String = "",
    subtitle: String = ""
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaestroColors.Espresso)
                .padding(horizontal = 24.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Mini logo
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier.size(26.dp).background(MaestroColors.Gold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("𝄞", fontSize = 14.sp, color = MaestroColors.Espresso)
                }
                Text("MAESTRO", color = MaestroColors.Gold, fontSize = 11.sp,
                    fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            }

            // Vertical divider
            Box(modifier = Modifier.width(1.dp).height(22.dp).background(MaestroColors.Gold.copy(alpha = 0.4f)))

            // Breadcrumb + title
            Column {
                if (breadcrumb.isNotBlank()) {
                    Text(
                        breadcrumb.uppercase(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaestroColors.White.copy(alpha = 0.5f),
                        letterSpacing = 0.8.sp
                    )
                }
                if (pageTitle.isNotEmpty()) {
                    Text(pageTitle, color = MaestroColors.White, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                }
                if (subtitle.isNotBlank()) {
                    Text(subtitle, color = MaestroColors.White.copy(alpha = 0.6f), fontSize = 11.sp)
                }
            }
        }
        // Gold gradient hairline
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(MaestroColors.Gold, MaestroColors.LightGold, MaestroColors.Gold.copy(alpha = 0.3f))
                    )
                )
        )
    }
}

/** «LUNES · 8 DICIEMBRE» a partir de «2026-12-08». Una fecha que no se entiende da "". */
fun formatHeaderDate(isoDate: String): String {
    val date = runCatching { LocalDate.parse(isoDate) }.getOrNull() ?: return ""
    val dayNames = listOf("LUNES", "MARTES", "MIÉRCOLES", "JUEVES", "VIERNES", "SÁBADO", "DOMINGO")
    val monthNames = listOf("ENERO", "FEBRERO", "MARZO", "ABRIL", "MAYO", "JUNIO",
        "JULIO", "AGOSTO", "SEPTIEMBRE", "OCTUBRE", "NOVIEMBRE", "DICIEMBRE")
    // `isoDayNumber`: 1 = lunes … 7 = domingo.
    val dayName = dayNames[date.dayOfWeek.isoDayNumber - 1]
    val monthName = monthNames[date.monthNumber - 1]
    return "$dayName · ${date.dayOfMonth} $monthName"
}

@Composable
fun AppScaffold(
    currentScreen: Screen,
    pageTitle: String = "",
    breadcrumb: String = "",
    subtitle: String = "",
    userName: String = "",
    isDashboard: Boolean = false,
    dashboardHeader: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val navigate = LocalNavigate.current
    val onLogout: () -> Unit = {
        SessionManager.clear()
        navigate(Screen.Auth)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val widthClass = if (maxWidth < 840.dp) WindowWidthClass.Compact else WindowWidthClass.Expanded

        CompositionLocalProvider(LocalWindowWidthClass provides widthClass) {
            if (widthClass == WindowWidthClass.Compact) {
                Column(modifier = Modifier.fillMaxSize().background(MaestroColors.Cream)) {
                    Box(modifier = Modifier.statusBarsPadding())
                    if (dashboardHeader != null) {
                        dashboardHeader()
                    } else {
                        MaestroCompactHeader(pageTitle, breadcrumb, subtitle)
                    }
                    Box(modifier = Modifier.weight(1f)) { content() }
                    MaestroBottomBar(currentScreen, onLogout)
                }
            } else {
                Row(modifier = Modifier.fillMaxSize()) {
                    MaestroSidebar(currentScreen, userName, onLogout)

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(MaestroColors.Cream)
                    ) {
                        if (dashboardHeader != null) {
                            dashboardHeader()
                        } else {
                            MaestroCompactHeader(pageTitle, breadcrumb, subtitle)
                        }
                        Box(modifier = Modifier.weight(1f)) { content() }
                    }
                }
            }
        }
    }
}
