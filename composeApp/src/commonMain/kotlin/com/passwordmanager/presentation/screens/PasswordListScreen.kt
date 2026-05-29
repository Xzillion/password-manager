package com.passwordmanager.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.passwordmanager.domain.model.Category
import com.passwordmanager.presentation.components.AppFloatingActionButton
import com.passwordmanager.presentation.components.CategoryItem
import com.passwordmanager.presentation.components.CategoryTabs
import com.passwordmanager.presentation.components.PasswordCard
import com.passwordmanager.presentation.components.PasswordCardData
import com.passwordmanager.presentation.components.SearchBar
import com.passwordmanager.presentation.theme.AppThemeColors
import com.passwordmanager.presentation.theme.color

@Composable
fun PasswordListScreen(
    isDesktop: Boolean,
    windowWidth: Dp = 800.dp,
    onAddPassword: () -> Unit,
    onPasswordClick: (String) -> Unit,
    onCopyUsername: (String) -> Unit,
    onCopyPassword: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppThemeColors.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("all") }
    var starredIds by remember { mutableStateOf(setOf("1", "2", "6")) } // Mock starred IDs

    // Mock data - in real app this would come from repository
    val mockPasswords = remember {
        listOf(
            PasswordCardData("1", "Google", "Gmail", "accounts.google.com", "zhangsan@gmail.com", Category.EMAIL, 4, true),
            PasswordCardData("2", "GitHub", "GitHub", "github.com", "zhangsan-dev", Category.OTHER, 5, true),
            PasswordCardData("3", "支付宝", "Alipay", "alipay.com", "138****8888", Category.BANKING, 4, false),
            PasswordCardData("4", "微信", "WeChat", "weixin.qq.com", "wechat_zhang", Category.SOCIAL, 3, false),
            PasswordCardData("5", "Netflix", "Netflix", "netflix.com", "movie@email.com", Category.OTHER, 4, false),
            PasswordCardData("6", "Apple ID", "Apple", "appleid.apple.com", "user@icloud.com", Category.OTHER, 5, true),
            PasswordCardData("7", "招商银行", "CMB", "cmbchina.com", "6225****1234", Category.BANKING, 4, false),
            PasswordCardData("8", "Twitter / X", "X", "x.com", "@zhangsan", Category.SOCIAL, 3, false),
            PasswordCardData("9", "Amazon", "Amazon", "amazon.com", "shopper@email.com", Category.CREDIT_CARD, 4, false),
            PasswordCardData("10", "Slack", "Slack", "app.slack.com", "work@company.com", Category.OTHER, 5, false),
        )
    }

    val categories = remember {
        listOf(
            CategoryItem("all", "全部", mockPasswords.size),
            CategoryItem("social", "社交", mockPasswords.count { it.category == Category.SOCIAL }, Category.SOCIAL.color()),
            CategoryItem("finance", "金融", mockPasswords.count { it.category == Category.BANKING }, Category.BANKING.color()),
            CategoryItem("shopping", "购物", mockPasswords.count { it.category == Category.CREDIT_CARD }, Category.CREDIT_CARD.color()),
            CategoryItem("email", "邮箱", mockPasswords.count { it.category == Category.EMAIL }, Category.EMAIL.color()),
            CategoryItem("dev", "开发", mockPasswords.count { it.category == Category.OTHER }, Category.OTHER.color()),
        )
    }

    val filteredPasswords = mockPasswords.filter { pw ->
        val matchesCategory = selectedCategory == "all" || when (selectedCategory) {
            "social" -> pw.category == Category.SOCIAL
            "finance" -> pw.category == Category.BANKING
            "shopping" -> pw.category == Category.CREDIT_CARD
            "email" -> pw.category == Category.EMAIL
            "dev" -> pw.category == Category.OTHER
            else -> true
        }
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
                SearchBar(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                CategoryTabs(
                    categories = categories,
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
                        PasswordCard(
                            data = pw.copy(starred = pw.id in starredIds),
                            onClick = { onPasswordClick(pw.id) },
                            onCopyUsername = { onCopyUsername(pw.username) },
                            onCopyPassword = { onCopyPassword(pw.username) }, // In real app, would copy actual password
                            onToggleStar = {
                                starredIds = if (pw.id in starredIds) {
                                    starredIds - pw.id
                                } else {
                                    starredIds + pw.id
                                }
                            }
                        )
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
}
