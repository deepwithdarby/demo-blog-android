package com.chronicle.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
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
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.chronicle.demo.model.ReaderFontSize
import com.chronicle.demo.ui.BlogUiState
import com.chronicle.demo.ui.BlogViewModel
import com.chronicle.demo.ui.components.DoubleRuleDivider
import com.chronicle.demo.ui.screens.ArticleDetailScreen
import com.chronicle.demo.ui.screens.BookmarksScreen
import com.chronicle.demo.ui.screens.HomeScreen
import com.chronicle.demo.ui.screens.PageDetailScreen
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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DemoBlogTheme {
                DemoBlogRoot()
            }
        }
    }
}

@Composable
private fun DemoBlogRoot(viewModel: BlogViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val bookmarkedIds by viewModel.bookmarkedIds.collectAsState()
    val vintagePhotos by viewModel.vintagePhotos.collectAsState()
    val fontSize by viewModel.fontSize.collectAsState()

    val navController = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // Auto-refresh whenever user returns to the app if cache is stale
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
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = NewspaperColors.PaperAlt,
                drawerShape = RectangleShape,
                modifier = Modifier
                    .width(292.dp)
                    .fillMaxHeight()
                    .safeDrawingPadding()
            ) {
                EditorialDrawerContent(
                    uiState = uiState,
                    bookmarkCount = bookmarkedIds.size,
                    vintagePhotos = vintagePhotos,
                    fontSize = fontSize,
                    onHomeClick = {
                        scope.launch { drawerState.close() }
                        viewModel.selectCategory(null)
                        navController.navigate("home") {
                            popUpTo("home") { inclusive = true }
                        }
                    },
                    onBookmarksClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate("bookmarks")
                    },
                    onPageClick = { pageId ->
                        scope.launch { drawerState.close() }
                        navController.navigate("page/${encode(pageId)}")
                    },
                    onCategoryClick = { cat ->
                        scope.launch { drawerState.close() }
                        viewModel.selectCategory(cat)
                        navController.navigate("home") {
                            popUpTo("home") { inclusive = true }
                        }
                    },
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
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier
                .fillMaxSize()
                .background(NewspaperColors.PaperBg)
                .safeDrawingPadding()
        ) {
            composable("home") {
                HomeScreen(
                    uiState = uiState,
                    bookmarkedIds = bookmarkedIds,
                    vintagePhotos = vintagePhotos,
                    onMenuClick = { scope.launch { drawerState.open() } },
                    onSearchToggle = viewModel::toggleSearch,
                    onSearchQueryChange = viewModel::updateSearchQuery,
                    onCategorySelected = viewModel::selectCategory,
                    onPostClick = { post ->
                        navController.navigate("post/${encode(post.id)}")
                    },
                    onToggleBookmark = viewModel::toggleBookmark,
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

            composable("bookmarks") {
                val savedPosts = uiState.posts.filter { it.id in bookmarkedIds }
                BookmarksScreen(
                    posts = savedPosts,
                    onBack = { navController.popBackStack() },
                    onPostClick = { post ->
                        navController.navigate("post/${encode(post.id)}")
                    },
                    onRemoveBookmark = viewModel::toggleBookmark
                )
            }
        }
    }
}

@Composable
private fun EditorialDrawerContent(
    uiState: BlogUiState,
    bookmarkCount: Int,
    vintagePhotos: Boolean,
    fontSize: ReaderFontSize,
    onHomeClick: () -> Unit,
    onBookmarksClick: () -> Unit,
    onPageClick: (String) -> Unit,
    onCategoryClick: (String?) -> Unit,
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
            text = "THE DAILY CHRONICLE",
            fontFamily = OswaldFamily,
            fontSize = 11.sp,
            letterSpacing = 2.sp,
            color = NewspaperColors.InkMuted
        )
        Text(
            text = uiState.blogTitle.uppercase(Locale.US),
            fontFamily = CinzelFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            color = NewspaperColors.InkDark
        )
        Spacer(modifier = Modifier.height(10.dp))
        DoubleRuleDivider()
        Spacer(modifier = Modifier.height(14.dp))

        // Pages section (Home + dynamic Blogger pages + Saved)
        DrawerSectionLabel("PAGES")
        DrawerItemRow(label = "Front Page (Home)", onClick = onHomeClick)
        uiState.pages.forEach { page ->
            DrawerItemRow(
                label = page.title.replaceFirstChar { it.uppercase(Locale.US) },
                onClick = { onPageClick(page.id) }
            )
        }
        DrawerItemRow(
            label = "Saved Clippings",
            trailing = bookmarkCount.toString(),
            onClick = onBookmarksClick
        )

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = NewspaperColors.RuleLight, thickness = 0.8.dp)
        Spacer(modifier = Modifier.height(16.dp))

        // Categories (matches Blogger left sidebar widget)
        DrawerSectionLabel("CATEGORIES")
        DrawerItemRow(
            label = "All Dispatches",
            trailing = uiState.posts.size.toString(),
            onClick = { onCategoryClick(null) }
        )
        uiState.categories.forEach { cat ->
            DrawerItemRow(
                label = cat.name,
                trailing = cat.count.toString(),
                onClick = { onCategoryClick(cat.name) }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = NewspaperColors.RuleLight, thickness = 0.8.dp)
        Spacer(modifier = Modifier.height(16.dp))

        // Edition Preferences
        DrawerSectionLabel("EDITION PREFERENCES")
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
                fontSize = 16.sp,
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

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Reading Text Size",
            fontFamily = EbGaramondFamily,
            fontSize = 15.sp,
            color = NewspaperColors.InkMuted
        )
        Spacer(modifier = Modifier.height(6.dp))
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
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))
        DoubleRuleDivider()
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = uiState.lastSyncedLabel,
            fontFamily = EbGaramondFamily,
            fontStyle = FontStyle.Italic,
            fontSize = 13.sp,
            color = NewspaperColors.InkMuted
        )
        Spacer(modifier = Modifier.height(8.dp))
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

@Composable
private fun DrawerSectionLabel(text: String) {
    Text(
        text = text,
        fontFamily = OswaldFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.5.sp,
        letterSpacing = 1.8.sp,
        color = NewspaperColors.Accent,
        modifier = Modifier.padding(bottom = 6.dp)
    )
}

@Composable
private fun DrawerItemRow(
    label: String,
    trailing: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontFamily = EbGaramondFamily,
            fontSize = 17.5.sp,
            color = NewspaperColors.InkDark
        )
        if (trailing != null) {
            Text(
                text = trailing,
                fontFamily = OswaldFamily,
                fontSize = 11.5.sp,
                color = NewspaperColors.InkMuted,
                modifier = Modifier
                    .border(0.8.dp, NewspaperColors.RuleLight, RectangleShape)
                    .padding(horizontal = 6.dp, vertical = 1.dp)
            )
        }
    }
}

private fun encode(value: String): String =
    URLEncoder.encode(value, StandardCharsets.UTF_8.toString())

private fun decode(value: String): String =
    URLDecoder.decode(value, StandardCharsets.UTF_8.toString())
