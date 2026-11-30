package com.passwordmanager.presentation.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.passwordmanager.domain.model.CategoryDefaults
import com.passwordmanager.domain.model.CategoryDefinition
import com.passwordmanager.domain.model.PasswordEntry
import com.passwordmanager.presentation.components.AppFloatingActionButton
import com.passwordmanager.presentation.components.CategoryItem
import com.passwordmanager.presentation.components.CategoryTabs
import com.passwordmanager.presentation.components.ConfirmDialog
import com.passwordmanager.presentation.components.PasswordCard
import com.passwordmanager.presentation.components.PasswordCardData
import com.passwordmanager.presentation.components.SearchBar
import com.passwordmanager.presentation.theme.AppThemeColors
import com.passwordmanager.presentation.theme.toComposeColor
import kotlin.math.roundToInt

@Composable
fun PasswordListScreen(
    isDesktop: Boolean,
    windowWidth: Dp = 800.dp,
    entries: List<PasswordEntry> = emptyList(),
    categories: List<CategoryDefinition> = CategoryDefaults.definitions,
    onAddPassword: () -> Unit,
    onPasswordClick: (String) -> Unit,
    onCopyUsername: (String) -> Unit,
    onCopyPassword: (String) -> Unit,
    onScanPasswordQr: () -> Unit,
    onShowPasswordQr: (String) -> Unit,
    onDeletePassword: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = AppThemeColors.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("all") }
    var starredIds by remember { mutableStateOf(setOf<String>()) }
    var pendingDelete by remember { mutableStateOf<PasswordCardData?>(null) }

    val normalizedCategories = remember(categories) { CategoryDefaults.normalize(categories) }

    LaunchedEffect(normalizedCategories) {
        if (selectedCategory != "all" && normalizedCategories.none { it.id == selectedCategory }) {
            selectedCategory = "all"
        }
    }

    fun calculateStrength(password: String): Int {
        if (password.isEmpty()) return 0
        var score = 0
        if (password.length >= 8) score++
        if (password.length >= 12) score++
        if (password.any { it.isUpperCase() }) score++
        if (password.any { it.isDigit() }) score++
        if (password.any { !it.isLetterOrDigit() }) score++
        return score
    }

    // 将 PasswordEntry 转换为 PasswordCardData
    val passwords = remember(entries, normalizedCategories, starredIds) {
        entries.map { entry ->
            val category = normalizedCategories.firstOrNull { it.id == entry.category }
                ?: normalizedCategories.first { it.id == CategoryDefaults.OTHER_ID }
            PasswordCardData(
                id = entry.id,
                name = entry.title,
                platform = entry.url?.substringAfterLast("/")?.substringBefore(".") ?: entry.title,
                url = entry.url ?: "",
                username = entry.username,
                categoryId = entry.category,
                category = category,
                strength = calculateStrength(entry.encryptedPassword.toString()),
                starred = entry.id in starredIds
            )
        }
    }

    val categoryItems = remember(passwords, normalizedCategories) {
        listOf(CategoryItem("all", "全部", passwords.size)) +
            normalizedCategories.map { category ->
                CategoryItem(
                    id = category.id,
                    label = category.name,
                    count = passwords.count { it.categoryId == category.id },
                    color = category.colorHex.toComposeColor()
                )
            }
    }

    val filteredPasswords = passwords.filter { pw ->
        val matchesCategory = selectedCategory == "all" || pw.categoryId == selectedCategory
        val matchesSearch = searchQuery.isEmpty() ||
                pw.name.contains(searchQuery, ignoreCase = true) ||
                pw.platform.contains(searchQuery, ignoreCase = true) ||
                pw.username.contains(searchQuery, ignoreCase = true)
        matchesCategory && matchesSearch
    }.sortedByDescending { it.id in starredIds }

    // Calculate adaptive column width based on window width
    val minColumnWidth = if (isDesktop) 320.dp else 300.dp
    val horizontalPadding = if (isDesktop) 32.dp else 16.dp

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Sticky search bar + categories
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPadding)
                    .padding(top = 16.dp, bottom = 4.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onScanPasswordQr) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = "扫描密码二维码", tint = colors.fg2)
                    }
                    SearchBar(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                CategoryTabs(
                    categories = categoryItems,
                    selectedId = selectedCategory,
                    onSelect = { selectedCategory = it },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Password grid
            if (filteredPasswords.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (searchQuery.isNotEmpty()) "没有匹配的密码" else "此分类暂无密码",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.fg3,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minColumnWidth),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(
                        horizontal = horizontalPadding,
                        vertical = 12.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredPasswords, key = { it.id }) { pw ->
                        val cardData = pw.copy(starred = pw.id in starredIds)
                        val card: @Composable () -> Unit = {
                            PasswordCard(
                                data = cardData,
                                onClick = { onPasswordClick(pw.id) },
                                onCopyUsername = { onCopyUsername(pw.username) },
                                onCopyPassword = { onCopyPassword(pw.id) },
                                onShowPasswordQr = { onShowPasswordQr(pw.id) },
                                onToggleStar = {
                                    starredIds = if (pw.id in starredIds) {
                                        starredIds - pw.id
                                    } else {
                                        starredIds + pw.id
                                    }
                                }
                            )
                        }

                        if (isDesktop) {
                            card()
                        } else {
                            SwipeDeletePasswordCard(
                                data = cardData,
                                onDeleteRequest = { pendingDelete = it },
                                content = card
                            )
                        }
                    }
                }
            }
        }

        // FAB
        AppFloatingActionButton(
            icon = Icons.Default.Add,
            onClick = onAddPassword,
            contentDescription = "新增密码",
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(
                    end = if (isDesktop) 32.dp else 20.dp,
                    bottom = if (isDesktop) 24.dp else 16.dp
            )
        )
    }

    pendingDelete?.let { target ->
        ConfirmDialog(
            title = "删除密码",
            message = "确认删除「${target.name}」？此操作不可恢复。",
            confirmText = "删除",
            isDanger = true,
            onConfirm = {
                onDeletePassword(target.id)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@Composable
private fun SwipeDeletePasswordCard(
    data: PasswordCardData,
    onDeleteRequest: (PasswordCardData) -> Unit,
    content: @Composable () -> Unit
) {
    val colors = AppThemeColors.current
    val density = LocalDensity.current
    val thresholdPx = with(density) { 96.dp.toPx() }
    val maxOffsetPx = with(density) { 128.dp.toPx() }
    var offsetX by remember { mutableStateOf(0f) }
    val animatedOffset by animateFloatAsState(offsetX)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.danger)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize(),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(128.dp)
                    .clickable {
                        onDeleteRequest(data)
                        offsetX = 0f
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "删除",
                    style = MaterialTheme.typography.labelLarge,
                    color = androidx.compose.ui.graphics.Color.White
                )
            }
        }
        Box(
            modifier = Modifier
                .offset { IntOffset(animatedOffset.roundToInt(), 0) }
                .pointerInput(data.id) {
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
        ) {
            content()
        }
    }
}
