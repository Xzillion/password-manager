package com.passwordmanager

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.os.ParcelFileDescriptor
import android.view.WindowManager
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import com.passwordmanager.platform.ScreenCaptureProtection
import java.io.File
import java.io.FileInputStream
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AndroidFeatureFlowTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val automation = instrumentation.uiAutomation
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @BeforeTest
    fun setUp() {
        ScreenCaptureProtection.setAllowScreenshotsForAutomation(true)
        clearAppData()
        startApp()
    }

    @Test
    fun passwordManagerCoreMobileFlowWorksOnAndroid() {
        waitForText("首次使用，请设置 6 位 PIN 码")
        enterPin()
        waitForText("搜索密码...")

        openSettingsAndConfigureAutoLock()
        addCategory()
        addPasswordWithBottomSheetCategory()
        verifyEditingPasswordCategoryUpdatesTabsImmediately()
        verifyCardActionsDoNotOpenEditor()
        verifyEditDialogPasswordVisibilityAndDeleteConfirmation()
        verifyBackupExportAndImport()
        verifySwipeDeleteRequiresConfirmation()
        verifyGeneratorProducesPassword()
    }

    @Test
    fun oneMinuteIdleAutoLockReturnsToUnlockScreen() {
        waitForText("首次使用，请设置 6 位 PIN 码")
        enterPin()
        waitForText("搜索密码...")

        Thread.sleep(65_000L)

        waitForText("输入 PIN 码解锁", timeoutMs = 10_000L)
    }

    @Test
    fun screenCaptureProtectionFollowsPasswordTabOnAndroid() {
        ScreenCaptureProtection.setAllowScreenshotsForAutomation(false)
        startApp()
        waitForText("首次使用，请设置 6 位 PIN 码")
        enterPin()
        waitForText("搜索密码...")

        try {
            assertSecureWindowFlag(true)
            openSettingsTab()
            assertSecureWindowFlag(false)
            openPasswordsTab()
            assertSecureWindowFlag(true)
        } finally {
            ScreenCaptureProtection.setAllowScreenshotsForAutomation(true)
        }
    }

    private fun openSettingsAndConfigureAutoLock() {
        openSettingsTab()
        clickText("自动锁定")
        waitForText("5 分钟")
        waitForText("10 分钟")
        waitForText("30 分钟")
        waitForText("自定义时长（分钟）")
        clickText("5 分钟")
        waitUntilGone("自定义时长（分钟）")
        waitForText("5 分钟")
    }

    private fun addCategory() {
        clickText("管理")
        waitForText("分类管理")
        clickDescription("新增分类")
        waitForText("新增分类")
        clickText("分类名称")
        inputText("custom_cat")
        pressBack()
        clickText("保存")
        waitForText("custom_cat")
        clickDescription("返回")
        waitUntilGone("custom_cat")
    }

    private fun addPasswordWithBottomSheetCategory() {
        openPasswordsTab()
        clickDescription("新增密码")
        waitForText("新增密码")

        clickText("其他")
        waitForText("选择分类")
        clickText("custom_cat")
        waitUntilGone("选择分类")

        clickText("如：Google")
        inputText("android_item")
        clickText("如：Gmail")
        inputText("AndroidSite")
        clickText("输入用户名或邮箱")
        inputText("user_android")
        clickText("输入密码")
        inputText("pass1234")
        pressBack()
        clickText("保存")

        waitForText("android_item")
        waitForText("user_android")
        waitForText("custom_cat 1")
    }

    private fun verifyEditingPasswordCategoryUpdatesTabsImmediately() {
        clickText("android_item")
        waitForText("编辑密码")
        clickText("custom_cat")
        waitForText("选择分类")
        clickDescription("选择分类 其他")
        waitUntilGone("选择分类")
        clickText("保存")
        waitUntilGone("编辑密码")

        waitForText("其他 1")
        waitUntil { !hasText("custom_cat 1") }
        waitForText("android_item")
    }

    private fun verifyCardActionsDoNotOpenEditor() {
        clickDescription("复制用户名")
        waitForText("android_item")
        assertFalse(hasText("编辑密码"), "点击复制用户名不应打开编辑弹窗")

        clickDescription("复制密码")
        waitForText("android_item")
        assertFalse(hasText("编辑密码"), "点击复制密码不应打开编辑弹窗")

        clickDescription("收藏")
        waitForText("android_item")
        waitForDescription("取消收藏")
        assertFalse(hasText("编辑密码"), "点击收藏不应打开编辑弹窗")
    }

    private fun verifyEditDialogPasswordVisibilityAndDeleteConfirmation() {
        clickText("android_item")
        waitForText("编辑密码")
        waitForText("••••••••")
        clickDescription("切换可见性")
        waitForText("pass1234")

        clickText("删除")
        waitForText("删除密码")
        waitForText("确认删除「android_item」？此操作不可恢复。")
        clickText("取消")
        waitUntilGone("删除密码")
        startApp()
        waitForLaunchAndUnlockIfNeeded()
        waitForText("搜索密码...")
        waitForText("android_item")
    }

    private fun verifySwipeDeleteRequiresConfirmation() {
        openPasswordsTab()
        waitForText("android_item")

        val itemBounds = waitForText("android_item").bounds()
        swipe(itemBounds.centerX(), itemBounds.centerY(), itemBounds.centerX() + 420, itemBounds.centerY())
        waitForText("删除")
        assertTrue(hasText("android_item"), "右滑后记录仍应存在")

        clickText("删除")
        waitForText("删除密码")
        waitForText("确认删除「android_item」？此操作不可恢复。")
        clickText("删除")
        waitForText("此分类暂无密码")
        assertFalse(hasText("android_item"), "确认删除后记录应消失")
    }

    private fun verifyBackupExportAndImport() {
        openSettingsTab()
        clickText("导出")
        waitForText("导出密码")
        clickText("备份密码")
        inputText("backup123")
        clickText("确认备份密码")
        inputText("backup123")
        pressBack()
        clickText("导出")

        waitUntil(timeoutMs = 10_000L) { backupFiles().isNotEmpty() }

        val backupFileName = backupFiles().first().name
        clickText("导入")
        waitForText("导入密码")
        waitForText(backupFileName)
        clickText("备份密码")
        inputText("backup123")
        pressBack()
        clickText("导入")
        waitUntilGone(backupFileName, timeoutMs = 10_000L)
    }

    private fun verifyGeneratorProducesPassword() {
        openGeneratorTab()
        clickText("重新生成")
        waitUntil {
            allText().any { text ->
                text.length >= 12 && text.any(Char::isLetter) && text.any(Char::isDigit)
            }
        }
        clickText("复制")
    }

    private fun enterPin() {
        repeat(6) {
            clickText("1")
            Thread.sleep(250L)
        }
    }

    private fun startApp() {
        val intent = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        context.startActivity(intent)
    }

    private fun clearAppData() {
        context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        clearDatabaseTables()
        File(context.filesDir, "backups").deleteRecursively()
    }

    private fun clearDatabaseTables() {
        val db = context.openOrCreateDatabase("passwords.db", Context.MODE_PRIVATE, null)
        try {
            db.execSQL("DELETE FROM password_entries")
            db.execSQL("DELETE FROM app_config")
        } catch (_: Exception) {
            // The schema is created by SQLDelight on first app start.
        } finally {
            db.close()
        }
    }

    private fun backupFiles(): List<File> {
        return File(context.filesDir, "backups")
            .listFiles { file -> file.isFile && file.name.endsWith(".enc") }
            ?.toList()
            .orEmpty()
    }

    private fun clickText(text: String) {
        performClick(waitForText(text))
    }

    private fun clickDescription(description: String) {
        performClick(waitForDescription(description))
    }

    private fun openPasswordsTab() {
        unlockIfNeeded()
        if (!hasText("搜索密码...")) {
            clickDescription("密码库")
        }
        waitForText("搜索密码...")
    }

    private fun unlockIfNeeded() {
        if (hasText("输入 PIN 码解锁")) {
            enterPin()
        }
    }

    private fun waitForLaunchAndUnlockIfNeeded() {
        waitUntil { hasText("搜索密码...") || hasText("输入 PIN 码解锁") }
        unlockIfNeeded()
    }

    private fun openSettingsTab() {
        if (!hasText("搜索密码...")) {
            openPasswordsTab()
        }
        clickDescription("设置")
        waitForText("自动锁定")
    }

    private fun openGeneratorTab() {
        if (!hasText("搜索密码...")) {
            openPasswordsTab()
        }
        clickDescription("生成工具")
        waitForText("密码生成器")
    }

    private fun performClick(node: AccessibilityNodeInfo) {
        val target = node.clickTargetNode()
        if (!target.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
            tap(target.bounds())
        } else {
            instrumentation.waitForIdleSync()
            Thread.sleep(250L)
        }
    }

    private fun tap(bounds: Rect) {
        tap(bounds.centerX(), bounds.centerY())
    }

    private fun tap(x: Int, y: Int) {
        shell("input tap $x $y")
        instrumentation.waitForIdleSync()
        Thread.sleep(250L)
    }

    private fun swipe(startX: Int, startY: Int, endX: Int, endY: Int) {
        shell("input swipe $startX $startY $endX $endY 500")
        instrumentation.waitForIdleSync()
        Thread.sleep(600L)
    }

    private fun inputText(text: String) {
        shell("input text ${text.replace(" ", "%s")}")
        instrumentation.waitForIdleSync()
        Thread.sleep(250L)
    }

    private fun pressBack() {
        shell("input keyevent KEYCODE_BACK")
        instrumentation.waitForIdleSync()
        Thread.sleep(250L)
    }

    private fun waitForText(text: String, timeoutMs: Long = 8_000L): AccessibilityNodeInfo {
        return waitForNode("text \"$text\"", timeoutMs) { node -> node.text?.toString() == text }
    }

    private fun waitForDescription(description: String, timeoutMs: Long = 8_000L): AccessibilityNodeInfo {
        return waitForNode("description \"$description\"", timeoutMs) {
            node -> node.contentDescription?.toString() == description
        }
    }

    private fun waitUntilGone(text: String, timeoutMs: Long = 8_000L) {
        try {
            waitUntil(timeoutMs) { !hasText(text) }
        } catch (error: AssertionError) {
            throw AssertionError("Timed out waiting for text \"$text\" to disappear. Visible text: ${allText()}", error)
        }
    }

    private fun waitUntil(timeoutMs: Long = 8_000L, condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + timeoutMs
        var lastError: Throwable? = null
        while (System.currentTimeMillis() < deadline) {
            try {
                if (condition()) return
            } catch (t: Throwable) {
                lastError = t
            }
            Thread.sleep(200L)
        }
        throw AssertionError("Timed out waiting for condition", lastError)
    }

    private fun waitForNode(
        label: String,
        timeoutMs: Long,
        predicate: (AccessibilityNodeInfo) -> Boolean
    ): AccessibilityNodeInfo {
        var found: AccessibilityNodeInfo? = null
        try {
            waitUntil(timeoutMs) {
                found = findNode(predicate)
                found != null
            }
        } catch (error: AssertionError) {
            throw AssertionError("Timed out waiting for $label. Visible text: ${allText()}", error)
        }
        return found ?: throw AssertionError("Node not found")
    }

    private fun hasText(text: String): Boolean = findNode { it.text?.toString() == text } != null

    private fun allText(): List<String> {
        val result = mutableListOf<String>()
        traverse(root()) { node ->
            node.text?.toString()?.takeIf { it.isNotBlank() }?.let(result::add)
        }
        return result
    }

    private fun findNode(predicate: (AccessibilityNodeInfo) -> Boolean): AccessibilityNodeInfo? {
        var result: AccessibilityNodeInfo? = null
        traverse(root()) { node ->
            if (result == null && predicate(node)) {
                result = AccessibilityNodeInfo.obtain(node)
            }
        }
        return result
    }

    private fun traverse(node: AccessibilityNodeInfo?, visit: (AccessibilityNodeInfo) -> Unit) {
        if (node == null) return
        visit(node)
        for (index in 0 until node.childCount) {
            traverse(node.getChild(index), visit)
        }
    }

    private fun root(): AccessibilityNodeInfo? {
        instrumentation.waitForIdleSync()
        return automation.rootInActiveWindow
    }

    private fun AccessibilityNodeInfo.bounds(): Rect {
        val rect = Rect()
        getBoundsInScreen(rect)
        return rect
    }

    private fun AccessibilityNodeInfo.clickTargetNode(): AccessibilityNodeInfo {
        var target: AccessibilityNodeInfo = this
        var parent = target.parent
        while (parent != null) {
            if (parent.isClickable) {
                target = parent
                break
            }
            parent = parent.parent
        }
        return target
    }

    private fun shell(command: String) {
        val fd = automation.executeShellCommand(command)
        try {
            FileInputStream(fd.fileDescriptor).use { stream ->
                val buffer = ByteArray(1024)
                while (stream.read(buffer) != -1) {
                    // Drain command output so executeShellCommand has completed.
                }
            }
        } finally {
            fd.closeQuietly()
        }
    }

    private fun assertSecureWindowFlag(expected: Boolean) {
        val activity = currentActivity()
        val hasSecureFlag = activity.window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE != 0
        assertEquals(expected, hasSecureFlag, "FLAG_SECURE 状态不符合预期")
    }

    private fun currentActivity(): Activity {
        var resumedActivity: Activity? = null
        instrumentation.runOnMainSync {
            resumedActivity = ActivityLifecycleMonitorRegistry.getInstance()
                .getActivitiesInStage(Stage.RESUMED)
                .firstOrNull()
        }
        return resumedActivity ?: throw AssertionError("没有找到 RESUMED Activity")
    }

    private fun ParcelFileDescriptor.closeQuietly() {
        try {
            close()
        } catch (_: Exception) {
        }
    }
}
