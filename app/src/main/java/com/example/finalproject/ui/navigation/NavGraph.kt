package com.example.finalproject.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.finalproject.data.model.Transaction
import com.example.finalproject.data.remote.ApiClient
import com.example.finalproject.ui.components.WearIqSnackbarHost
import com.example.finalproject.ui.screens.ai_insight.AiInsightScreen
import com.example.finalproject.ui.screens.auth.AuthScreen
import com.example.finalproject.ui.screens.catalog.CatalogScreen
import com.example.finalproject.ui.screens.dashboard.DashboardScreen
import com.example.finalproject.ui.screens.pos.PosScreen
import com.example.finalproject.ui.screens.receipt.ReceiptScreen
import com.example.finalproject.ui.screens.report.SalesReportScreen
import com.example.finalproject.ui.screens.restock.RestockScreen
import com.example.finalproject.ui.screens.transaction.TransactionHistoryScreen
import com.example.finalproject.ui.screens.users.UserManagementScreen
import com.example.finalproject.ui.theme.SunsetCoral
import com.example.finalproject.ui.theme.SunsetPeach
import com.example.finalproject.ui.theme.TextMuted
import com.example.finalproject.ui.theme.TextPrimary
import com.example.finalproject.ui.theme.TwilightNavy

@Composable
fun WearIqNavGraph(
    navController: NavHostController,
    startDestination: String = Screen.Auth.route,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tokenManager = ApiClient.getTokenManager(context)
    val userRole by tokenManager.userRoleFlow.collectAsState(initial = null)
    val isOwner = userRole.equals("OWNER", ignoreCase = true)
    val rootSnackbarHostState = remember { SnackbarHostState() }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    LaunchedEffect(tokenManager) {
        tokenManager.sessionExpiredEvent.collect {
            if (navController.currentDestination?.route != Screen.Auth.route) {
                navController.navigate(Screen.Auth.route) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
            rootSnackbarHostState.showSnackbar("Sesi Anda telah berakhir, silakan masuk kembali.")
        }
    }

    var currentReceiptTransaction by remember {
        mutableStateOf<Transaction?>(null)
    }

    val isTopLevelRoute = currentRoute in listOf(
        Screen.Dashboard.route,
        Screen.Pos.route,
        Screen.Catalog.route,
        Screen.AiInsight.route
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TwilightNavy)
    ) {
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier
                .fillMaxSize()
                .background(TwilightNavy),
            enterTransition = {
                fadeIn(animationSpec = tween(240)) +
                        scaleIn(initialScale = 0.97f, animationSpec = tween(240)) +
                        slideInVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            initialOffsetY = { it / 24 }
                        )
            },
            exitTransition = { fadeOut(animationSpec = tween(140)) },
            popEnterTransition = { fadeIn(animationSpec = tween(220)) },
            popExitTransition = { fadeOut(animationSpec = tween(140)) }
        ) {
            composable(
                route = Screen.Auth.route,
                enterTransition = {
                    fadeIn(tween(380, easing = FastOutSlowInEasing)) +
                        scaleIn(initialScale = 0.96f, animationSpec = tween(380))
                },
                exitTransition = {
                    fadeOut(tween(260, easing = FastOutSlowInEasing)) +
                        scaleOut(targetScale = 1.03f, animationSpec = tween(260))
                }
            ) {
                AuthScreen(
                    onLoginSuccess = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Auth.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(
                route = Screen.Dashboard.route,
                enterTransition = {
                    if (initialState.destination.route == Screen.Auth.route) {
                        fadeIn(tween(420, easing = FastOutSlowInEasing)) +
                            scaleIn(initialScale = 0.94f, animationSpec = tween(420)) +
                            slideInVertically(
                                animationSpec = tween(420, easing = FastOutSlowInEasing),
                                initialOffsetY = { it / 16 }
                            )
                    } else {
                        fadeIn(tween(240)) +
                            scaleIn(initialScale = 0.97f, animationSpec = tween(240)) +
                            slideInVertically(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                ),
                                initialOffsetY = { it / 24 }
                            )
                    }
                }
            ) {
                DashboardScreen(
                    onNavigateToCatalog = {
                        navController.navigate(Screen.Catalog.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavigateToPos = {
                        navController.navigate(Screen.Pos.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavigateToRestock = { navController.navigate(Screen.Restock.route) },
                    onNavigateToAiInsight = {
                        if (isOwner) {
                            navController.navigate(Screen.AiInsight.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    onLogout = {
                        navController.navigate(Screen.Auth.route) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onNavigateToHistory = {
                        navController.navigate(Screen.TransactionHistory.route)
                    },
                    onNavigateToUsers = { navController.navigate(Screen.UserManagement.route) },
                    onNavigateToSalesReport = {
                        if (isOwner) {
                            navController.navigate(Screen.SalesReport.route)
                        }
                    }
                )
            }

            composable(Screen.Pos.route) {
                PosScreen(
                    onNavigateToHistory = {
                        navController.navigate(Screen.TransactionHistory.route)
                    },
                    onNavigateToReceipt = { transaction ->
                        currentReceiptTransaction = transaction
                        navController.navigate(Screen.Receipt.route)
                    }
                )
            }

            composable(Screen.Catalog.route) {
                CatalogScreen()
            }

            composable(Screen.Restock.route) {
                RestockScreen(onBack = { navController.popBackStack() })
            }

            composable(Screen.AiInsight.route) {
                AiInsightScreen()
            }

            composable(Screen.TransactionHistory.route) {
                TransactionHistoryScreen(
                    onBack = { navController.popBackStack() },
                    onSelectTransaction = { transaction ->
                        currentReceiptTransaction = transaction
                        navController.navigate(Screen.Receipt.route)
                    },
                    onNavigateToSalesReport = {
                        if (isOwner) {
                            navController.navigate(Screen.SalesReport.route)
                        }
                    }
                )
            }

            composable(Screen.UserManagement.route) {
                LaunchedEffect(userRole) {
                    if (userRole != null && !isOwner) {
                        navController.popBackStack()
                    }
                }
                if (isOwner) {
                    UserManagementScreen(onBack = { navController.popBackStack() })
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(TwilightNavy),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (userRole == null) "Memeriksa hak akses..." else "Akses ditolak. Fitur khusus Owner.",
                            color = TextPrimary,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            composable(Screen.SalesReport.route) {
                LaunchedEffect(userRole) {
                    if (userRole != null && !isOwner) {
                        navController.popBackStack()
                    }
                }
                if (isOwner) {
                    SalesReportScreen(onBack = { navController.popBackStack() })
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(TwilightNavy),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (userRole == null) "Memeriksa hak akses..." else "Akses ditolak. Fitur khusus Owner.",
                            color = TextPrimary,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            composable(Screen.Receipt.route) {
                ReceiptScreen(
                    transaction = currentReceiptTransaction ?: Transaction(),
                    onBack = { navController.popBackStack() }
                )
            }
        }

        // Floating Detached Glass Bottom Navigation Dock Persisten dengan Fade/Slide Entrance
        AnimatedVisibility(
            visible = isTopLevelRoute,
            enter = fadeIn(tween(340, easing = FastOutSlowInEasing)) +
                slideInVertically(
                    animationSpec = tween(360, easing = FastOutSlowInEasing),
                    initialOffsetY = { it / 2 }
                ),
            exit = fadeOut(tween(180)) +
                slideOutVertically(
                    animationSpec = tween(180),
                    targetOffsetY = { it / 2 }
                ),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            UixiqbalFloatingPillDock(
                currentRoute = currentRoute,
                isOwner = isOwner,
                onSelectRoute = { targetRoute ->
                    if (currentRoute != targetRoute) {
                        navController.navigate(targetRoute) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }

        WearIqSnackbarHost(
            hostState = rootSnackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
        )
    }
}

@Composable
private fun UixiqbalFloatingPillDock(
    currentRoute: String?,
    isOwner: Boolean,
    onSelectRoute: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val navItems = remember(isOwner) {
        buildList {
            add(NavItem(Screen.Dashboard.route, "Beranda", Icons.Outlined.Home, Icons.Rounded.Home))
            add(NavItem(Screen.Pos.route, "Kasir", Icons.Outlined.PointOfSale, Icons.Rounded.PointOfSale))
            add(NavItem(Screen.Catalog.route, "Katalog", Icons.Outlined.ShoppingBag, Icons.Rounded.ShoppingBag))
            if (isOwner) {
                add(NavItem(Screen.AiInsight.route, "AI Insights", Icons.Outlined.AutoAwesome, Icons.Rounded.AutoAwesome))
            }
        }
    }

    val dockShape = RoundedCornerShape(28.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 20.dp,
                    shape = dockShape,
                    ambientColor = Color.Black.copy(alpha = 0.65f),
                    spotColor = Color.Black.copy(alpha = 0.72f)
                )
                .clip(dockShape)
                .background(Color(0xF80A1522))
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color(0x26FFFFFF),
                            Color(0x00FFFFFF)
                        )
                    ),
                    shape = dockShape
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                navItems.forEach { item ->
                    val isSelected = currentRoute == item.route
                    val contentColor by animateColorAsState(
                        targetValue = if (isSelected) SunsetPeach else TextMuted,
                        animationSpec = tween(200),
                        label = "dockColor"
                    )
                    val iconOffsetY by animateDpAsState(
                        targetValue = if (isSelected) (-2).dp else 0.dp,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "dockIconBounce"
                    )
                    val activePillAlpha by animateFloatAsState(
                        targetValue = if (isSelected) 1f else 0f,
                        animationSpec = tween(200),
                        label = "dockPillAlpha"
                    )
                    val interactionSource = remember { MutableInteractionSource() }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color(0x1FFF6B4A).copy(alpha = 0.12f * activePillAlpha))
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = { onSelectRoute(item.route) }
                            )
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label,
                                tint = contentColor,
                                modifier = Modifier
                                    .size(22.dp)
                                    .offset(y = iconOffsetY)
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = item.label,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = contentColor,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .then(
                                        if (isSelected) {
                                            Modifier
                                                .shadow(
                                                    elevation = 8.dp,
                                                    shape = CircleShape,
                                                    ambientColor = SunsetCoral,
                                                    spotColor = SunsetCoral
                                                )
                                                .clip(CircleShape)
                                                .background(SunsetCoral)
                                        } else {
                                            Modifier
                                        }
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class NavItem(
    val route: String,
    val label: String,
    val unselectedIcon: ImageVector,
    val selectedIcon: ImageVector
)
