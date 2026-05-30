package com.passwordmanager.domain.usecase

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class BackupUseCaseTest {

    @Test
    fun `restore failure message for invalid format should be readable`() {
        val message = restoreFailureMessage(BackupFormatException())

        assertEquals("备份文件格式无效，请选择应用导出的 .enc 文件", message)
        assertFalse(message.contains("Exception"))
        assertFalse(message.contains("\tat "))
    }

    @Test
    fun `restore failure message for wrong password should hide internal error`() {
        val message = restoreFailureMessage(
            BackupPasswordOrContentException(IllegalArgumentException("Unexpected JSON token at offset 0"))
        )

        assertEquals("备份密码不正确，或备份文件已损坏", message)
        assertFalse(message.contains("Unexpected JSON token"))
        assertFalse(message.contains("Exception"))
    }

    @Test
    fun `restore failure message for unknown error should be generic`() {
        val message = restoreFailureMessage(IllegalStateException("sensitive internal path /tmp/backup.enc"))

        assertEquals("恢复失败，请检查备份文件和密码后重试", message)
        assertFalse(message.contains("/tmp/backup.enc"))
        assertFalse(message.contains("IllegalStateException"))
    }
}
