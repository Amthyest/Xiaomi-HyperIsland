package com.aakash.Xiaomihyperisland.ui.screens.design

import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.view.View
import android.widget.FrameLayout
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.pm.PackageInfoCompat
import androidx.core.graphics.drawable.toBitmap
import com.aakash.Xiaomihyperisland.R
import com.aakash.Xiaomihyperisland.data.AppPreferences
import com.aakash.Xiaomihyperisland.data.widget.WidgetManager
import com.aakash.Xiaomihyperisland.models.WidgetSize
import com.aakash.Xiaomihyperisland.ui.components.EmptyState
import com.aakash.Xiaomihyperisland.ui.components.HyperHeaderActionButton
import com.aakash.Xiaomihyperisland.ui.theme.HyperIcons
import com.aakash.Xiaomihyperisland.ui.theme.HyperMonoTextStyle
import com.aakash.Xiaomihyperisland.ui.theme.HyperUiTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.core.content.edit

// --- DATA MODEL ---
data class SavedWidgetGroup(
    val packageName: String,
    val appName: String,
    val appIcon: Drawable?,
    val widgetIds: List<Int>,
    val isExpanded: Boolean = false
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SavedAppWidgetsScreen(
    onBack: () -> Unit,
    onEditWidget: (Int) -> Unit,
    onAddMore: () -> Unit,
    isDetailPane: Boolean = false
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val preferences = remember { AppPreferences(context.applicationContext) }

    val favorites by preferences.favoriteWidgetAppsFlow.collectAsState(initial = emptySet())
    val savedIds by preferences.savedWidgetIdsFlow.collectAsState(initial = null) // Reactive listening for newly added widgets!

    var allGroups by remember { mutableStateOf<List<SavedWidgetGroup>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    var tabIndex by remember { mutableIntStateOf(1) } // 0 = Favorites, 1 = All

    var showPermissionReminder by remember { mutableStateOf(false) }
    val refreshTrigger = remember { mutableIntStateOf(0) }

    val pullState = rememberPullToRefreshState()
    val isRefreshing = isLoading && allGroups.isNotEmpty()

    // App Update Permission Reminder Logic
    LaunchedEffect(Unit) {
        val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
        val currentVersion = PackageInfoCompat.getLongVersionCode(packageInfo).toInt()
        val sharedPrefs = context.getSharedPreferences("hyperbridge_internal", Context.MODE_PRIVATE)
        val lastVersion = sharedPrefs.getInt("last_seen_version", currentVersion)

        if (lastVersion in 1 until currentVersion) {
            showPermissionReminder = true
        }
        sharedPrefs.edit { putInt("last_seen_version", currentVersion) }
    }

    // Fetch Saved Widgets (Reacts to new widgets being added dynamically)
    LaunchedEffect(savedIds, refreshTrigger.intValue) {
        if (savedIds == null) return@LaunchedEffect

        isLoading = true
        withContext(Dispatchers.IO) {
            val groupsMap = mutableMapOf<String, MutableList<Int>>()
            savedIds!!.forEach { id ->
                val info = WidgetManager.getWidgetInfo(context, id)
                val pkg = info?.provider?.packageName ?: return@forEach
                groupsMap.getOrPut(pkg) { mutableListOf() }.add(id)
            }

            val uiGroups = groupsMap.map { (pkg, ids) ->
                val appName = try {
                    val appInfo = context.packageManager.getApplicationInfo(pkg, 0)
                    context.packageManager.getApplicationLabel(appInfo).toString()
                } catch (_: Exception) { pkg }

                val icon = try {
                    context.packageManager.getApplicationIcon(pkg)
                } catch (_: Exception) { null }

                SavedWidgetGroup(pkg, appName, icon, ids)
            }.sortedBy { it.appName }

            if (uiGroups.isEmpty()) delay(300)
            allGroups = uiGroups
        }
        isLoading = false
    }

    // Reactive Filtering (Favorites + Search)
    val displayedGroups = remember(allGroups, searchQuery, tabIndex, favorites) {
        var filtered = allGroups

        // Filter by Favorites
        if (tabIndex == 0) {
            filtered = filtered.filter { favorites.contains(it.packageName) }
        }

        // Filter by Search Query
        if (searchQuery.isNotEmpty()) {
            filtered = filtered.filter {
                it.appName.contains(searchQuery, ignoreCase = true)
            }.map {
                it.copy(isExpanded = true)
            }
        }

        filtered
    }

    if (showPermissionReminder) {
        AlertDialog(
            onDismissRequest = { showPermissionReminder = false },
            title = { Text(stringResource(R.string.permission_reminder_title)) },
            text = { Text(stringResource(R.string.permission_reminder_desc)) },
            confirmButton = {
                Button(onClick = { showPermissionReminder = false }) {
                    Text(stringResource(R.string.got_it))
                }
            }
        )
    }

    val containerColor = if (isDetailPane) {
        Color.Transparent
    } else {
        MaterialTheme.colorScheme.surface
    }

    Scaffold(
        contentWindowInsets = if (isDetailPane) WindowInsets(0, 0, 0, 0) else ScaffoldDefaults.contentWindowInsets,
        topBar = {
            TopAppBar(
                windowInsets = if (isDetailPane) WindowInsets(0, 0, 0, 0) else TopAppBarDefaults.windowInsets,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.saved_widgets_title), fontWeight = FontWeight.Bold)

                        // Beta Badge
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "BETA",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                },
                navigationIcon = {
                    HyperHeaderActionButton(
                        icon = HyperIcons.BackArrow,
                        contentDescription = stringResource(R.string.back),
                        onClick = onBack,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                },
                actions = {
                    if (allGroups.isNotEmpty()) {
                        HyperHeaderActionButton(
                            icon = HyperIcons.BlockOff,
                            contentDescription = stringResource(R.string.kill_all_widgets),
                            tint = HyperUiTheme.colors.red,
                            containerColor = HyperUiTheme.colors.alertContainer,
                            onClick = {
                                val intent = Intent(context, com.aakash.Xiaomihyperisland.service.WidgetOverlayService::class.java).apply {
                                    action = "ACTION_KILL_ALL_WIDGETS"
                                }
                                context.startService(intent)
                            },
                            modifier = Modifier.padding(end = 10.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = containerColor,
                    scrolledContainerColor = containerColor
                )
            )
        },
        floatingActionButtonPosition = FabPosition.Center,
        floatingActionButton = {
            // A full-width Box so the Toolbar can be centered and the FAB right-aligned
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
            ) {
                // Centered Filter Toolbar
                Box(modifier = Modifier.align(Alignment.Center)) {
                    HorizontalFloatingToolbar(
                        expanded = true,
                        content = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 4.dp)
                            ) {
                                TextButton(
                                    onClick = { tabIndex = 0 },
                                    colors = ButtonDefaults.textButtonColors(
                                        containerColor = if (tabIndex == 0) HyperUiTheme.colors.blue.copy(alpha = 0.14f) else Color.Transparent,
                                        contentColor = if (tabIndex == 0) HyperUiTheme.colors.blue else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                ) {
                                    Text(stringResource(R.string.favorites), fontWeight = FontWeight.SemiBold)
                                }

                                TextButton(
                                    onClick = { tabIndex = 1 },
                                    colors = ButtonDefaults.textButtonColors(
                                        containerColor = if (tabIndex == 1) HyperUiTheme.colors.blue.copy(alpha = 0.14f) else Color.Transparent,
                                        contentColor = if (tabIndex == 1) HyperUiTheme.colors.blue else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                ) {
                                    Text(stringResource(R.string.all), fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    )
                }

                // Add FAB aligned to the far right
                FloatingActionButton(
                    onClick = onAddMore,
                    modifier = Modifier.align(Alignment.CenterEnd),
                    shape = RoundedCornerShape(18.dp),
                    containerColor = HyperUiTheme.colors.blue,
                    contentColor = Color.White
                ) {
                    Icon(HyperIcons.Add, contentDescription = "Add Widget")
                }
            }
        },
        containerColor = containerColor
    ) { padding ->
        val colors = HyperUiTheme.colors
        Column(
            modifier = Modifier.padding(padding).fillMaxSize()
        ) {
            // SEARCH
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(0.8.dp, colors.divider.copy(alpha = if (colors.isDark) 0.55f else 0.75f))
                ) {
                    TextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(stringResource(R.string.search_apps_placeholder)) },
                        leadingIcon = { Icon(HyperIcons.Search, stringResource(R.string.search), modifier = Modifier.size(20.dp)) },
                        trailingIcon = if (searchQuery.isNotEmpty()) {
                            { IconButton(onClick = { searchQuery = "" }) { Icon(HyperIcons.Close, stringResource(R.string.close), modifier = Modifier.size(18.dp)) } }
                        } else null,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        colors = TextFieldDefaults.colors(
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent,
                            errorIndicatorColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        )
                    )
                }
            }

            // LIST
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = { refreshTrigger.intValue++ },
                    state = pullState,
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                    indicator = {
                        PullToRefreshDefaults.LoadingIndicator(
                            state = pullState,
                            isRefreshing = isRefreshing,
                            modifier = Modifier.align(Alignment.TopCenter),
                        )
                    }
                ) {
                    if (displayedGroups.isEmpty() && isLoading) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            LoadingIndicator()
                        }
                    } else if (displayedGroups.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            EmptyState(
                                title = stringResource(R.string.no_saved_widgets),
                                description = "",
                                icon = HyperIcons.WidgetBlocks
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 100.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(displayedGroups, key = { it.packageName }) { group ->
                                var expanded by remember(group.packageName, searchQuery) { mutableStateOf(group.isExpanded) }

                                Box(modifier = Modifier.animateItem()) {
                                    SavedGroupItem(
                                        group = group,
                                        isExpanded = expanded,
                                        onToggle = { expanded = !expanded },
                                        onEdit = onEditWidget,
                                        onDelete = { widgetId ->
                                            // 1. Instantly kill the active Island notification
                                            val killIntent = Intent(context, com.aakash.Xiaomihyperisland.service.WidgetOverlayService::class.java).apply {
                                                action = "ACTION_KILL_WIDGET"
                                                putExtra("WIDGET_ID", widgetId)
                                            }
                                            context.startService(killIntent)

                                            // 2. Remove from database and refresh UI
                                            scope.launch {
                                                preferences.removeWidgetId(widgetId)
                                                refreshTrigger.intValue++
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SavedGroupItem(
    group: SavedWidgetGroup,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onEdit: (Int) -> Unit,
    onDelete: (Int) -> Unit
) {
    val numWidget = pluralStringResource(R.plurals.widget_count_fmt, group.widgetIds.size, group.widgetIds.size)
    val colors = HyperUiTheme.colors

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isExpanded) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainer
        ),
        border = BorderStroke(0.8.dp, colors.divider.copy(alpha = if (colors.isDark) 0.55f else 0.75f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (group.appIcon != null) {
                    Image(
                        bitmap = group.appIcon.toBitmap().asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                } else {
                    Icon(HyperIcons.WidgetBlocks, null, modifier = Modifier.size(40.dp), tint = colors.blue)
                }

                Spacer(Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = group.appName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = numWidget,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Icon(
                    imageVector = if (isExpanded) HyperIcons.ExpandLess else HyperIcons.ExpandMore,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    expandFrom = Alignment.Top
                ) + fadeIn(),
                exit = shrinkVertically(
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    shrinkTowards = Alignment.Top
                ) + fadeOut()
            ) {
                Column {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    group.widgetIds.forEachIndexed { index, widgetId ->
                        if (index > 0) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f),
                                modifier = Modifier.padding(horizontal = 32.dp)
                            )
                        }
                        SavedWidgetChildItem(
                            widgetId = widgetId,
                            onEdit = { onEdit(widgetId) },
                            onDelete = { onDelete(widgetId) }
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
fun SavedWidgetChildItem(
    widgetId: Int,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val preferences = remember { AppPreferences(context.applicationContext) }

    val config by preferences.getWidgetConfigFlow(widgetId).collectAsState(initial = null)

    val viewHeightDp = when(config?.size) {
        WidgetSize.SMALL -> 100
        WidgetSize.MEDIUM -> 180
        WidgetSize.LARGE -> 280
        WidgetSize.XLARGE -> 380
        else -> 180
    }

    val containerHeight = viewHeightDp.dp + 40.dp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEdit() }
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.widget_id_fmt, widgetId),
                style = HyperMonoTextStyle,
                color = HyperUiTheme.colors.blue,
                fontWeight = FontWeight.Bold
            )

            Row {
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(HyperIcons.Delete, null, tint = HyperUiTheme.colors.red, modifier = Modifier.size(18.dp))
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(containerHeight)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                factory = { ctx ->
                    val wrapper = FrameLayout(ctx)
                    val hostView = WidgetManager.createPreview(ctx, widgetId)
                    if (hostView != null) {
                        val info = WidgetManager.getWidgetInfo(ctx, widgetId)
                        hostView.setAppWidget(widgetId, info)
                        wrapper.addView(hostView)

                        val density = ctx.resources.displayMetrics.density
                        val w = (300 * density).toInt()
                        val h = (viewHeightDp * density).toInt()

                        hostView.measure(
                            View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                            View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.AT_MOST)
                        )
                        hostView.layout(0, 0, hostView.measuredWidth, hostView.measuredHeight)
                    }
                    wrapper
                },
                modifier = Modifier.padding(16.dp).fillMaxSize()
            )
        }

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {
                val intent = Intent(context, com.aakash.Xiaomihyperisland.service.WidgetOverlayService::class.java).apply {
                    action = "ACTION_TEST_WIDGET"
                    putExtra("WIDGET_ID", widgetId)
                }
                context.startService(intent)
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.filledTonalButtonColors()
        ) {
            Icon(HyperIcons.Play, null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.show_on_island))
        }
    }
}