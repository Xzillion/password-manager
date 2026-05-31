package com.passwordmanager.presentation.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.passwordmanager.domain.model.CategoryDefaults
import com.passwordmanager.domain.model.CategoryDefinition
import com.passwordmanager.platform.platformNavigationBarPadding
import com.passwordmanager.platform.platformStatusBarPadding
import com.passwordmanager.presentation.components.AppFloatingActionButton
import com.passwordmanager.presentation.components.AppIcons
import com.passwordmanager.presentation.components.ConfirmDialog
import com.passwordmanager.presentation.theme.AppThemeColors
import com.passwordmanager.presentation.theme.toComposeColor
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

@Composable
fun CategoryManagerScreen(
    isDesktop: Boolean,
    categories: List<CategoryDefinition>,
    onAddCategory: suspend (name: String, icon: String) -> Unit,
    onUpdateCategory: suspend (id: String, name: String, icon: String) -> Unit,
    onDeleteCategory: suspend (id: String) -> Unit,
    onReorderCategories: suspend (orderedIds: List<String>) -> Unit,
    onMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppThemeColors.current
    val scope = rememberCoroutineScope()
    var normalized by remember(categories) { mutableStateOf(CategoryDefaults.normalize(categories)) }
    val latestNormalized by rememberUpdatedState(normalized)
    val lazyListState = rememberLazyListState()
    var reorderMoved by remember { mutableStateOf(false) }
    var showCategoryEditor by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<CategoryDefinition?>(null) }
    var deletingCategory by remember { mutableStateOf<CategoryDefinition?>(null) }

    fun reorderedCategories(
        categoriesToReorder: List<CategoryDefinition>,
        fromIndex: Int,
        toIndex: Int
    ): List<CategoryDefinition>? {
        if (
            toIndex !in categoriesToReorder.indices ||
            fromIndex !in categoriesToReorder.indices ||
            fromIndex == toIndex
        ) {
            return null
        }
        return categoriesToReorder.toMutableList().also { list ->
            val moved = list.removeAt(fromIndex)
            list.add(toIndex, moved)
        }
    }

    fun persistCategoryOrder(updated: List<CategoryDefinition>) {
        scope.launch {
            onReorderCategories(updated.map { it.id })
            onMessage("分类排序已更新")
        }
    }

    fun moveCategory(fromIndex: Int, toIndex: Int) {
        val updated = reorderedCategories(normalized, fromIndex, toIndex) ?: return
        normalized = updated
        persistCategoryOrder(updated)
    }

    fun moveCategoryById(categoryId: String, offset: Int) {
        val currentIndex = normalized.indexOfFirst { it.id == categoryId }
        if (currentIndex < 0) return
        moveCategory(currentIndex, (currentIndex + offset).coerceIn(0, normalized.lastIndex))
    }

    fun moveCategoryTo(categoryId: String, targetIndex: Int) {
        val currentIndex = normalized.indexOfFirst { it.id == categoryId }
        if (currentIndex < 0) return
        moveCategory(currentIndex, targetIndex.coerceIn(0, normalized.lastIndex))
    }

    fun finishReorder() {
        if (!reorderMoved) return
        reorderMoved = false
        persistCategoryOrder(latestNormalized)
    }

    val reorderableLazyListState = rememberReorderableLazyListState(lazyListState) { from, to ->
        val updated = reorderedCategories(normalized, from.index, to.index)
            ?: return@rememberReorderableLazyListState
        normalized = updated
        reorderMoved = true
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .platformStatusBarPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = if (isDesktop) 32.dp else 16.dp,
                        top = 20.dp,
                        end = if (isDesktop) 32.dp else 16.dp,
                        bottom = 12.dp
                    )
                    .height(48.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surface)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = AppIcons.ArrowBack,
                        contentDescription = "返回",
                        tint = colors.fg2,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Text(
                    text = "分类管理",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.fg,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = lazyListState,
                contentPadding = PaddingValues(
                    start = if (isDesktop) 32.dp else 16.dp,
                    end = if (isDesktop) 32.dp else 16.dp,
                    bottom = if (isDesktop) 96.dp else 128.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(
                    items = normalized,
                    key = { _, category -> category.id }
                ) { index, category ->
                    ReorderableItem(
                        state = reorderableLazyListState,
                        key = category.id
                    ) { isDragging ->
                        Box(
                            modifier = Modifier.shadow(
                                elevation = if (isDragging) 14.dp else 0.dp,
                                shape = RoundedCornerShape(14.dp),
                                clip = false
                            )
                        ) {
                            SwipeDeleteCategoryRow(
                                category = category,
                                canDelete = category.id != CategoryDefaults.OTHER_ID,
                                onDeleteRequest = { deletingCategory = category }
                            ) {
                                CategoryRow(
                                    category = category,
                                    index = index,
                                    lastIndex = normalized.lastIndex,
                                    isDragging = isDragging,
                                    dragHandleModifier = Modifier.draggableHandle(
                                        onDragStopped = { finishReorder() }
                                    ),
                                    onEdit = {
                                        editingCategory = category
                                        showCategoryEditor = true
                                    },
                                    onMoveBy = ::moveCategoryById,
                                    onMoveTo = ::moveCategoryTo
                                )
                            }
                        }
                    }
                }
            }
        }

        AppFloatingActionButton(
            icon = Icons.Default.Add,
            onClick = {
                editingCategory = null
                showCategoryEditor = true
            },
            contentDescription = "新增分类",
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .platformNavigationBarPadding()
                .padding(
                    end = if (isDesktop) 32.dp else 20.dp,
                    bottom = if (isDesktop) 32.dp else 24.dp
                )
        )

        if (showCategoryEditor) {
            val category = editingCategory
            CategoryEditDialog(
                title = if (category == null) "新增分类" else "编辑分类",
                initialName = category?.name.orEmpty(),
                initialIcon = category?.icon.orEmpty(),
                onDismiss = { showCategoryEditor = false },
                onConfirm = { name, icon ->
                    scope.launch {
                        if (category == null) {
                            onAddCategory(name, icon)
                            onMessage("分类已新增")
                        } else {
                            onUpdateCategory(category.id, name, icon)
                            onMessage("分类已更新")
                        }
                        showCategoryEditor = false
                    }
                },
                onMessage = onMessage
            )
        }

        deletingCategory?.let { category ->
            ConfirmDialog(
                title = "删除分类",
                message = "确认删除「${category.name}」？该分类下的密码会移动到「其他」。",
                confirmText = "删除",
                isDanger = true,
                onConfirm = {
                    scope.launch {
                        onDeleteCategory(category.id)
                        deletingCategory = null
                        onMessage("分类已删除")
                    }
                },
                onDismiss = { deletingCategory = null }
            )
        }
    }
}

@Composable
private fun SwipeDeleteCategoryRow(
    category: CategoryDefinition,
    canDelete: Boolean,
    onDeleteRequest: () -> Unit,
    content: @Composable () -> Unit
) {
    val colors = AppThemeColors.current
    val density = LocalDensity.current
    val thresholdPx = with(density) { 96.dp.toPx() }
    val maxOffsetPx = with(density) { 128.dp.toPx() }
    var offsetX by remember(category.id) { mutableStateOf(0f) }
    val animatedOffset by animateFloatAsState(offsetX)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (canDelete) colors.danger else colors.surface)
    ) {
        if (canDelete) {
            Box(
                modifier = Modifier.matchParentSize(),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(128.dp)
                        .clickable {
                            onDeleteRequest()
                            offsetX = 0f
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "删除",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .offset { IntOffset(animatedOffset.roundToInt(), 0) }
                .pointerInput(category.id, canDelete) {
                    if (canDelete) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                offsetX = if (offsetX >= thresholdPx) maxOffsetPx else 0f
                            },
                            onDragCancel = { offsetX = 0f },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                offsetX = (offsetX + dragAmount).coerceIn(0f, maxOffsetPx)
                            }
                        )
                    }
                }
        ) {
            content()
        }
    }
}

@Composable
private fun CategoryRow(
    category: CategoryDefinition,
    index: Int,
    lastIndex: Int,
    isDragging: Boolean,
    dragHandleModifier: Modifier,
    onEdit: () -> Unit,
    onMoveBy: (categoryId: String, offset: Int) -> Unit,
    onMoveTo: (categoryId: String, targetIndex: Int) -> Unit
) {
    val colors = AppThemeColors.current
    val latestMoveTo by rememberUpdatedState(onMoveTo)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (isDragging) colors.bgElevated else colors.surface)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .width(48.dp)
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (isDragging) colors.accentSubtle else colors.bgElevated)
                .then(dragHandleModifier),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "☰",
                style = MaterialTheme.typography.titleMedium,
                color = if (isDragging) colors.accent else colors.fg3
            )
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onEdit)
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(category.colorHex.toComposeColor()),
                contentAlignment = Alignment.Center
            ) {
                Text(category.icon, color = Color.White)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.fg
                )
                Text(
                    text = if (category.builtIn) "内置分类" else "自定义分类",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.fg3
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            CategoryAction(
                text = "置顶",
                enabled = index > 0,
                onClick = { latestMoveTo(category.id, 0) }
            )
            CategoryAction(
                text = "置底",
                enabled = index < lastIndex,
                onClick = { latestMoveTo(category.id, lastIndex) }
            )
        }
    }
}

@Composable
private fun CategoryAction(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    isDanger: Boolean = false
) {
    val colors = AppThemeColors.current
    val textColor = when {
        !enabled -> colors.fg3
        isDanger -> colors.danger
        else -> colors.fg2
    }
    val bgColor = if (enabled) colors.bgElevated else colors.surface

    Box(
        modifier = Modifier
            .height(30.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = textColor
        )
    }
}

private const val CATEGORY_NAME_MAX_LENGTH = 10
private val CATEGORY_ICON_OPTIONS = listOf(
    "", "🏷", "🔐", "🔑", "🌐",
    "💼", "🏦", "💳", "💰", "🧾",
    "📈", "📧", "💬", "👥", "📞",
    "📁", "🛒", "🎮", "🎬", "🎵",
    "📚", "🏠", "✈️", "🍔", "🎁",
    "⭐"
)

@Composable
private fun CategoryEditDialog(
    title: String,
    initialName: String,
    initialIcon: String,
    onDismiss: () -> Unit,
    onConfirm: (name: String, icon: String) -> Unit,
    onMessage: (String) -> Unit
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    var icon by remember(initialIcon) {
        mutableStateOf(initialIcon.takeIf { it in CATEGORY_ICON_OPTIONS }.orEmpty())
    }

    SettingsInputDialog(
        title = title,
        confirmText = "保存",
        onDismiss = onDismiss,
        onConfirm = {
            if (name.isBlank()) {
                onMessage("分类名称不能为空")
            } else if (name.length > CATEGORY_NAME_MAX_LENGTH) {
                onMessage("分类名称最多 10 个字符")
            } else {
                onConfirm(name.trim(), icon)
            }
        }
    ) {
        DialogTextField(
            label = "分类名称",
            value = name,
            onValueChange = { name = it.take(CATEGORY_NAME_MAX_LENGTH) }
        )
        CategoryIconPicker(selectedIcon = icon, onSelect = { icon = it })
    }
}

@Composable
private fun CategoryIconPicker(
    selectedIcon: String,
    onSelect: (String) -> Unit
) {
    val colors = AppThemeColors.current

    Text(
        text = "图标",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = colors.fg2
    )
    LazyVerticalGrid(
        columns = GridCells.Fixed(5),
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(CATEGORY_ICON_OPTIONS) { option ->
            val selected = option == selectedIcon
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) colors.accentSubtle else colors.surface)
                    .clickable { onSelect(option) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option.ifBlank { "无" },
                    style = if (option.isBlank()) {
                        MaterialTheme.typography.labelMedium
                    } else {
                        MaterialTheme.typography.titleMedium
                    },
                    fontWeight = if (option.isBlank()) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (option.isBlank()) colors.fg2 else colors.fg
                )
            }
        }
    }
}
