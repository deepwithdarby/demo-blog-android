package com.chronicle.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.chronicle.demo.model.ReaderFontSize
import com.chronicle.demo.ui.BlogUiState
import com.chronicle.demo.ui.BlogViewModel
import com.chronicle.demo.ui.components.DoubleRuleDivider
import com.chronicle.demo.ui.screens.AboutScreen
import com.chronicle.demo.ui.screens.ArticleDetailScreen
import com.chronicle.demo.ui.screens.BookmarksScreen
import com.chronicle.demo.ui.screens.HomeScreen
import com.chronicle.demo.ui.screens.PageDetailScreen
import com.chronicle.demo.ui.screens.SearchScreen
import com.chronicle.demo.ui.screens.TopicsScreen
import com.chronicle.demo.ui.theme.CinzelFamily
import com.chronicle.demo.ui.theme.DemoBlogTheme
import com.chronicle.demo.ui.theme.EbGaramondFamily
import com.chronicle.demo.ui.theme.NewspaperColors
import com.chronicle.demo.ui.theme.OswaldFamily
import kotlinx.coroutines.launch
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.Locale

private data class BottomTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
)

private val bottomTabs = listOf(
    BottomTab("home", "HOME", Icons.Outlined.Home, Icons.Filled.Home),
    BottomTab("topics", "TOPICS", Icons.Outlined.Category, Icons.Outlined.Category),
    BottomTab("search", "SEARCH", Icons.Outlined.Search, Icons.Outlined.Search),
    BottomTab("saved", "SAVED", Icons.Outlined.BookmarkBorder, Icons.Filled.Bookmark),
    BottomTab("about", "ABOUT", Icons.Outlined.Info, Icons.Filled.Info)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: BlogViewModel = viewModel()
            val darkMode by viewModel.darkMode.collectAsState()
            DemoBlogTheme(darkMode = darkMode) {
                DemoBlogRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun DemoBlogRoot(viewModel: BlogViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val bookmarkedIds by viewModel.bookmarkedIds.collectAsState()
    val vintagePhotos by viewModel.vintagePhotos.collectAsState()
    val darkMode by viewModel.darkMode.collectAsState()
    val isGridView by viewModel.isGridView.collectAsState()
    val sortOrder by viewModel.sortOrder.collectAsState()
    val fontSize by viewModel.fontSize.collectAsState()

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "home"
    val isTopLevelTab = bottomTabs.any { it.route == currentRoute }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshIfStale()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = isTopLevelTab,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = NewspaperColors.PaperAlt,
                drawerShape = RectangleShape,
                modifier = Modifier
                    .width(284.dp)
                    .fillMaxHeight()
                    .safeDrawingPadding()
            ) {
                PreferencesDrawerContent(
                    uiState = uiState,
                    darkMode = darkMode,
                    vintagePhotos = vintagePhotos,
                    fontSize = fontSize,
                    onToggleDarkMode = viewModel::setDarkMode,
                    onToggleVintage = viewModel::setVintagePhotos,
                    onFontSizeSelected = viewModel::setFontSize,
                    onSyncNow = {
                        scope.launch { drawerState.close() }
                        viewModel.refresh(isUserInitiated = true)
                    }
                )
            }
        }
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(NewspaperColors.PaperBg)
                .safeDrawingPadding(),
            containerColor = NewspaperColors.PaperBg,
            topBar = {
                if (isTopLevelTab) {
                    EditorialTopAppBar(
                        blogTitle = uiState.blogTitle,
                        onPreferencesClick = { scope.launch { drawerState.open() } }
                    )
                }
            },
            bottomBar = {
                if (isTopLevelTab) {
                    EditorialBottomBar(
                        currentRoute = currentRoute,
                        onTabSelected = { route ->
                            navController.navigate(route) {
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
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = "home",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                composable("home") {
                    HomeScreen(
                        uiState = uiState,
                        bookmarkedIds = bookmarkedIds,
                        vintagePhotos = vintagePhotos,
                        isGridView = isGridView,
                        sortOrder = sortOrder,
                        onToggleGridView = viewModel::setGridView,
                        onSortOrderChange = viewModel::setSortOrder,
                        onPostClick = { post ->
                            navController.navigate("post/${encode(post.id)}")
                        },
                        onToggleBookmark = viewModel::toggleBookmark,
                        onRefresh = { viewModel.refresh(isUserInitiated = true) }
                    )
                }

                composable("topics") {
                    TopicsScreen(
                        uiState = uiState,
                        bookmarkedIds = bookmarkedIds,
                        vintagePhotos = vintagePhotos,
                        isGridView = isGridView,
                        onToggleGridView = viewModel::setGridView,
                        onPostClick = { post ->
                            navController.navigate("post/${encode(post.id)}")
                        },
                        onToggleBookmark = viewModel::toggleBookmark
                    )
                }

                composable("search") {
                    SearchScreen(
                        uiState = uiState,
                        bookmarkedIds = bookmarkedIds,
                        onPostClick = { post ->
                            navController.navigate("post/${encode(post.id)}")
                        },
                        onToggleBookmark = viewModel::toggleBookmark
                    )
                }

                composable("saved") {
                    val savedPosts = uiState.posts.filter { it.id in bookmarkedIds }
                    BookmarksScreen(
                        posts = savedPosts,
                        onBack = null,
                        onPostClick = { post ->
                            navController.navigate("post/${encode(post.id)}")
                        },
                        onRemoveBookmark = viewModel::toggleBookmark
                    )
                }

                composable("about") {
                    AboutScreen(
                        uiState = uiState,
                        fontSize = fontSize,
                        vintagePhotos = vintagePhotos,
                        onPostClick = { post ->
                            navController.navigate("post/${encode(post.id)}")
                        },
                        onRefresh = { viewModel.refresh(isUserInitiated = true) }
                    )
                }

                composable(
                    route = "post/{postId}",
                    arguments = listOf(navArgument("postId") { type = NavType.StringType })
                ) { entry ->
                    val postId = decode(entry.arguments?.getString("postId").orEmpty())
                    val post = viewModel.findPostById(postId)
                    if (post != null) {
                        val related = uiState.posts
                            .filter { it.id != post.id }
                            .sortedByDescending { other ->
                                other.labels.count { lbl -> post.labels.any { it.equals(lbl, true) } }
                            }
                            .take(3)
                        ArticleDetailScreen(
                            post = post,
                            relatedPosts = related,
                            isBookmarked = post.id in bookmarkedIds,
                            fontSize = fontSize,
                            vintagePhotos = vintagePhotos,
                            onBack = { navController.popBackStack() },
                            onToggleBookmark = { viewModel.toggleBookmark(post.id) },
                            onRelatedClick = { rel ->
                                navController.navigate("post/${encode(rel.id)}")
                            }
                        )
                    }
                }

                composable(
                    route = "page/{pageId}",
                    arguments = listOf(navArgument("pageId") { type = NavType.StringType })
                ) { entry ->
                    val pageId = decode(entry.arguments?.getString("pageId").orEmpty())
                    val page = viewModel.findPageById(pageId)
                    if (page != null) {
                        PageDetailScreen(
                            page = page,
                            fontSize = fontSize,
                            vintagePhotos = vintagePhotos,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorialTopAppBar(
    blogTitle: String,
    onPreferencesClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(NewspaperColors.PaperAlt)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "❝❞",
                    fontSize = 18.sp,
                    color = NewspaperColors.InkDark
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = blogTitle,
                    fontFamily = CinzelFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    letterSpacing = 0.6.sp,
                    color = NewspaperColors.InkDark
                )
            }
            IconButton(
                onClick = onPreferencesClick,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = "Edition Preferences",
                    tint = NewspaperColors.InkDark,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        HorizontalDivider(color = NewspaperColors.RuleColor, thickness = 1.dp)
    }
}

@Composable
private fun EditorialBottomBar(
    currentRoute: String,
    onTabSelected: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(NewspaperColors.PaperAlt)
    ) {
        HorizontalDivider(color = NewspaperColors.RuleColor, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            bottomTabs.forEach { tab ->
                val selected = currentRoute == tab.route
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onTabSelected(tab.route) }
                        .padding(vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (selected) NewspaperColors.InkDark.copy(alpha = 0.14f)
                                else NewspaperColors.PaperAlt
                            )
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.icon,
                            contentDescription = tab.label,
                            tint = if (selected) NewspaperColors.InkDark else NewspaperColors.InkMuted,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tab.label,
                        fontFamily = OswaldFamily,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp,
                        maxLines = 1,
                        softWrap = false,
                        color = if (selected) NewspaperColors.InkDark else NewspaperColors.InkMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun PreferencesDrawerContent(
    uiState: BlogUiState,
    darkMode: Boolean,
    vintagePhotos: Boolean,
    fontSize: ReaderFontSize,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleVintage: (Boolean) -> Unit,
    onFontSizeSelected: (ReaderFontSize) -> Unit,
    onSyncNow: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 22.dp)
    ) {
        Text(
            text = "EDITION PREFERENCES",
            fontFamily = OswaldFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            letterSpacing = 2.sp,
            color = NewspaperColors.Accent
        )
        Spacer(modifier = Modifier.height(8.dp))
        DoubleRuleDivider()
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Dark Mode",
                fontFamily = EbGaramondFamily,
                fontSize = 16.5.sp,
                color = NewspaperColors.InkDark
            )
            Switch(
                checked = darkMode,
                onCheckedChange = onToggleDarkMode,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = NewspaperColors.PaperAlt,
                    checkedTrackColor = NewspaperColors.Accent,
                    uncheckedThumbColor = NewspaperColors.InkMuted,
                    uncheckedTrackColor = NewspaperColors.PaperBg
                )
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Vintage Print Photos",
                fontFamily = EbGaramondFamily,
                fontSize = 16.5.sp,
                color = NewspaperColors.InkDark
            )
            Switch(
                checked = vintagePhotos,
                onCheckedChange = onToggleVintage,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = NewspaperColors.PaperAlt,
                    checkedTrackColor = NewspaperColors.InkDark,
                    uncheckedThumbColor = NewspaperColors.InkMuted,
                    uncheckedTrackColor = NewspaperColors.PaperBg
                )
            )
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Reading Text Size",
            fontFamily = EbGaramondFamily,
            fontSize = 15.5.sp,
            color = NewspaperColors.InkMuted
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ReaderFontSize.entries.forEach { option ->
                val selected = fontSize == option
                Text(
                    text = option.label.uppercase(Locale.US),
                    fontFamily = OswaldFamily,
                    fontSize = 11.sp,
                    letterSpacing = 1.2.sp,
                    color = if (selected) NewspaperColors.PaperBg else NewspaperColors.InkDark,
                    modifier = Modifier
                        .background(if (selected) NewspaperColors.InkDark else NewspaperColors.PaperBg)
                        .border(1.dp, NewspaperColors.RuleColor, RectangleShape)
                        .clickable { onFontSizeSelected(option) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        DoubleRuleDivider()
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = uiState.lastSyncedLabel,
            fontFamily = EbGaramondFamily,
            fontStyle = FontStyle.Italic,
            fontSize = 13.5.sp,
            color = NewspaperColors.InkMuted
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "SYNC LATEST EDITION NOW",
            fontFamily = OswaldFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.5.sp,
            letterSpacing = 1.5.sp,
            color = NewspaperColors.PaperBg,
            modifier = Modifier
                .background(NewspaperColors.Accent)
                .clickable(onClick = onSyncNow)
                .padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

private fun encode(value: String): String =
    URLEncoder.encode(value, StandardCharsets.UTF_8.toString())

private fun decode(value: String): String =
    URLDecoder.decode(value, StandardCharsets.UTF_8.toString())
