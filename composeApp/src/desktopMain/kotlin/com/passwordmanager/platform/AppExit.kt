package com.passwordmanager.platform

import kotlin.system.exitProcess

actual fun requestAppExit(): Boolean {
    exitProcess(0)
}
