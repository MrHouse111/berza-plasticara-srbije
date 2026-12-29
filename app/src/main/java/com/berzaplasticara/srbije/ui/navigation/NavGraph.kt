package com.berzaplasticara.srbije.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.berzaplasticara.srbije.data.model.ForumPost
import com.berzaplasticara.srbije.ui.screens.auth.AuthViewModel
import com.berzaplasticara.srbije.ui.screens.auth.LoginScreen
import com.berzaplasticara.srbije.ui.screens.auth.RegisterScreen
import com.berzaplasticara.srbije.ui.screens.chat.ChatDetailScreen
import com.berzaplasticara.srbije.ui.screens.chat.ChatListScreen
import com.berzaplasticara.srbije.ui.screens.chat.ChatViewModel
import com.berzaplasticara.srbije.ui.screens.favorites.FavoritesScreen
import com.berzaplasticara.srbije.ui.screens.favorites.FavoritesViewModel
import com.berzaplasticara.srbije.ui.screens.forum.CreateForumPostScreen
import com.berzaplasticara.srbije.ui.screens.forum.ForumDetailScreen
import com.berzaplasticara.srbije.ui.screens.forum.ForumListScreen
import com.berzaplasticara.srbije.ui.screens.forum.ForumViewModel
import com.berzaplasticara.srbije.ui.screens.home.HomeScreen
import com.berzaplasticara.srbije.ui.screens.home.HomeViewModel
import com.berzaplasticara.srbije.ui.screens.oglas.*
import com.berzaplasticara.srbije.ui.screens.profile.ProfileScreen
import com.berzaplasticara.srbije.ui.screens.profile.ReviewViewModel
import com.berzaplasticara.srbije.ui.screens.profile.UserReviewsScreen
import com.berzaplasticara.srbije.ui.theme.ThemeViewModel

sealed class BottomNavItem(val route: String, val title: String, val icon: ImageVector) {
    object Home : BottomNavItem("home", "Oglasi", Icons.AutoMirrored.Filled.List)
    object Forum : BottomNavItem("forum", "Forum", Icons.AutoMirrored.Filled.Comment)
    object Create : BottomNavItem("create", "Dodaj", Icons.Default.AddCircle)
    object Chat : BottomNavItem("chat", "Poruke", Icons.AutoMirrored.Filled.Message)
    object Profile : BottomNavItem("profile", "Profil", Icons.Default.Person)
}

@Composable
fun MainScreen(
    themeViewModel: ThemeViewModel = viewModel(),
    isDarkTheme: Boolean = false
) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomNavItems = listOf(
        BottomNavItem.Home,
        BottomNavItem.Forum,
        BottomNavItem.Create,
        BottomNavItem.Chat,
        BottomNavItem.Profile
    )

    val showBottomBar = currentRoute in bottomNavItems.map { it.route }

    var selectedForumPost by remember { mutableStateOf<ForumPost?>(null) }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.title) },
                            label = { Text(item.title, fontSize = 13.sp) },
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.Home.route,
            modifier = Modifier.padding(padding)
        ) {
            composable("login") {
                LoginScreen(
                    viewModel = authViewModel,
                    onLoginSuccess = {
                        navController.navigate(BottomNavItem.Home.route) {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate("register")
                    }
                )
            }

            composable("register") {
                RegisterScreen(
                    viewModel = authViewModel,
                    onRegisterSuccess = {
                        navController.navigate(BottomNavItem.Home.route) {
                            popUpTo("register") { inclusive = true }
                        }
                    },
                    onNavigateToLogin = {
                        navController.popBackStack()
                    }
                )
            }

            composable(BottomNavItem.Home.route) {
                val homeViewModel: HomeViewModel = viewModel()
                HomeScreen(
                    viewModel = homeViewModel,
                    onOglasClick = { id -> navController.navigate("oglas_detail/$id") },
                    onCreateOglasClick = {
                        if (authViewModel.isUserLoggedIn) {
                            navController.navigate(BottomNavItem.Create.route)
                        } else {
                            navController.navigate("login")
                        }
                    }
                )
            }

            composable(BottomNavItem.Forum.route) {
                val forumViewModel: ForumViewModel = viewModel()
                ForumListScreen(
                    viewModel = forumViewModel,
                    onPostClick = { post ->
                        selectedForumPost = post
                        navController.navigate("forum_detail")
                    },
                    onCreatePostClick = {
                        if (authViewModel.isUserLoggedIn) {
                            navController.navigate("create_forum_post")
                        } else {
                            navController.navigate("login")
                        }
                    }
                )
            }

            composable("create_forum_post") {
                val forumViewModel: ForumViewModel = viewModel()
                CreateForumPostScreen(
                    viewModel = forumViewModel,
                    onBackClick = { navController.popBackStack() },
                    onPostCreated = { navController.popBackStack() }
                )
            }

            composable("forum_detail") {
                val forumViewModel: ForumViewModel = viewModel()
                val post = selectedForumPost
                if (post != null) {
                    ForumDetailScreen(
                        post = post,
                        viewModel = forumViewModel,
                        onBackClick = { navController.popBackStack() },
                        onNavigateToLogin = { navController.navigate("login") }
                    )
                }
            }

            composable(BottomNavItem.Create.route) {
                if (!authViewModel.isUserLoggedIn) {
                    LoginScreen(
                        viewModel = authViewModel,
                        onLoginSuccess = {
                            navController.navigate(BottomNavItem.Create.route) {
                                popUpTo(BottomNavItem.Create.route) { inclusive = true }
                            }
                        },
                        onNavigateToRegister = { navController.navigate("register") }
                    )
                } else {
                    val createViewModel: CreateOglasViewModel = viewModel()
                    CreateOglasScreen(
                        viewModel = createViewModel,
                        onBackClick = { navController.popBackStack() },
                        onOglasCreated = {
                            navController.navigate(BottomNavItem.Home.route) {
                                popUpTo(BottomNavItem.Create.route) { inclusive = true }
                            }
                        }
                    )
                }
            }

            composable(BottomNavItem.Chat.route) {
                if (!authViewModel.isUserLoggedIn) {
                    LoginScreen(
                        viewModel = authViewModel,
                        onLoginSuccess = {
                            navController.navigate(BottomNavItem.Chat.route) {
                                popUpTo(BottomNavItem.Chat.route) { inclusive = true }
                            }
                        },
                        onNavigateToRegister = { navController.navigate("register") }
                    )
                } else {
                    val chatViewModel: ChatViewModel = viewModel()
                    ChatListScreen(
                        viewModel = chatViewModel,
                        onChatClick = { chatId, otherUserName ->
                            navController.navigate("chat_detail/$chatId/$otherUserName")
                        }
                    )
                }
            }

            composable(BottomNavItem.Profile.route) {
                ProfileScreen(
                    authViewModel = authViewModel,
                    themeViewModel = themeViewModel,
                    isDarkTheme = isDarkTheme,
                    onNavigateToLogin = { navController.navigate("login") },
                    onNavigateToFavorites = { navController.navigate("favorites") },
                    onNavigateToEditOglas = { id -> navController.navigate("edit_oglas/$id") },
                    onOglasClick = { id -> navController.navigate("oglas_detail/$id") },
                    onLogout = {
                        navController.navigate(BottomNavItem.Home.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            composable("favorites") {
                val favoritesViewModel: FavoritesViewModel = viewModel()
                FavoritesScreen(
                    viewModel = favoritesViewModel,
                    onBackClick = { navController.popBackStack() },
                    onOglasClick = { id -> navController.navigate("oglas_detail/$id") }
                )
            }

            composable(
                route = "edit_oglas/{oglasId}",
                arguments = listOf(navArgument("oglasId") { type = NavType.StringType })
            ) { entry ->
                val oglasId = entry.arguments?.getString("oglasId") ?: ""
                val editViewModel: EditOglasViewModel = viewModel()
                EditOglasScreen(
                    oglasId = oglasId,
                    viewModel = editViewModel,
                    onBackClick = { navController.popBackStack() },
                    onOglasUpdated = { navController.popBackStack() }
                )
            }

            composable(
                route = "oglas_detail/{oglasId}",
                arguments = listOf(navArgument("oglasId") { type = NavType.StringType })
            ) { entry ->
                val oglasId = entry.arguments?.getString("oglasId") ?: ""
                val detailViewModel: OglasDetailViewModel = viewModel()
                OglasDetailScreen(
                    oglasId = oglasId,
                    viewModel = detailViewModel,
                    onBackClick = { navController.popBackStack() },
                    onNavigateToChat = { chatId ->
                        navController.navigate("chat_detail/$chatId/Prodavac")
                    },
                    onNavigateToReviews = { targetUserId, userName ->
                        navController.navigate("reviews/$targetUserId/$userName")
                    },
                    onNavigateToLogin = { navController.navigate("login") }
                )
            }

            composable(
                route = "reviews/{targetUserId}/{userName}",
                arguments = listOf(
                    navArgument("targetUserId") { type = NavType.StringType },
                    navArgument("userName") { type = NavType.StringType }
                )
            ) { entry ->
                val targetUserId = entry.arguments?.getString("targetUserId") ?: ""
                val userName = entry.arguments?.getString("userName") ?: "Oglašivač"
                val reviewViewModel: ReviewViewModel = viewModel()
                UserReviewsScreen(
                    targetUserId = targetUserId,
                    userName = userName,
                    viewModel = reviewViewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(
                route = "chat_detail/{chatId}/{otherUserName}",
                arguments = listOf(
                    navArgument("chatId") { type = NavType.StringType },
                    navArgument("otherUserName") { type = NavType.StringType }
                )
            ) { entry ->
                val chatId = entry.arguments?.getString("chatId") ?: ""
                val otherUserName = entry.arguments?.getString("otherUserName") ?: "Korisnik"
                val chatViewModel: ChatViewModel = viewModel()
                ChatDetailScreen(
                    chatId = chatId,
                    otherUserName = otherUserName,
                    viewModel = chatViewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
