import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.sqldelight)
}

kotlin {
    jvmToolchain(17)

    androidTarget {
        compilations.all {
            kotlinOptions {
                jvmTarget = "17"
            }
        }
    }
    
    jvm("desktop")
    
    listOf(iosX64(), iosArm64(), iosSimulatorArm64()).forEach {
        it.compilations {
            val main by getting {
                dependencies {
                    implementation(libs.sqldelight.driver.native)
                }
            }
        }
        it.binaries.framework {
            baseName = "composeApp"
        }
    }

    sourceSets {
        val iosMain by creating {
            dependsOn(commonMain.get())
        }
        val iosX64Main by getting
        val iosArm64Main by getting
        val iosSimulatorArm64Main by getting
        iosX64Main.dependsOn(iosMain)
        iosArm64Main.dependsOn(iosMain)
        iosSimulatorArm64Main.dependsOn(iosMain)

        val commonMain by getting {
            dependencies {
                implementation(compose.runtime)
                implementation(compose.foundation)
                implementation(compose.material3)
                implementation(compose.materialIconsExtended)
                implementation(compose.ui)
                implementation(compose.components.resources)

                implementation(libs.kotlinx.coroutines.core)
                implementation(libs.kotlinx.serialization.json)
                implementation(libs.kotlinx.datetime)
                implementation(libs.koin.core)
                implementation(libs.koin.compose)
                implementation(libs.sqldelight.coroutines)
                implementation(libs.napier)
                implementation(libs.reorderable)
                implementation(libs.qrcode)
                implementation(libs.lifecycle.compose)
            }
        }

        val commonTest by getting {
            dependencies {
                implementation(kotlin("test"))
                implementation(libs.kotlinx.coroutines.test)
            }
        }
        
        val androidMain by getting {
            dependencies {
                implementation(compose.preview)
                implementation(libs.koin.android)
                implementation(libs.kotlinx.coroutines.android)
                implementation(libs.sqldelight.driver.android)
                implementation(libs.androidx.biometric)
                implementation(libs.androidx.fragment)
                implementation(libs.androidx.activity.compose)
                implementation(libs.zxing.android)
            }
        }

        val androidInstrumentedTest by getting {
            dependencies {
                implementation(kotlin("test"))
                implementation(libs.androidx.test.runner)
                implementation(libs.androidx.test.ext.junit)
            }
        }
        
        val desktopMain by getting {
            dependencies {
                implementation(compose.desktop.currentOs)
                implementation(libs.sqldelight.driver.sqlite)
                implementation(libs.zxing.core)
                implementation(libs.opencv.desktop)
            }
        }
    }
}

sqldelight {
    databases {
        create("PasswordDatabase") {
            packageName.set("com.passwordmanager.db")
            srcDirs("src/commonMain/sqldelight")
        }
    }
}

android {
    namespace = "com.passwordmanager"
    compileSdk = 35
    
    defaultConfig {
        applicationId = "com.passwordmanager"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "2.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    
    buildFeatures {
        compose = true
    }
    
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

tasks.register("packageDebugTestApk") {
    group = "build"
    description = "Build debug APK and copy it with version name plus second-level timestamp."
    dependsOn("assembleDebug")

    doLast {
        val appVersionName = android.defaultConfig.versionName ?: "unknown"
        val timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
        val outputFileName = "PasswordManager-debug-v${appVersionName}-${timestamp}.apk"
        val outputDir = layout.buildDirectory.dir("outputs/test-apk/debug").get().asFile
        val outputFile = outputDir.resolve(outputFileName)

        outputDir.mkdirs()
        delete(fileTree(outputDir) {
            include("*.apk")
        })
        copy {
            from(layout.buildDirectory.file("outputs/apk/debug/composeApp-debug.apk"))
            into(outputDir)
            rename { outputFileName }
        }
        println(outputFile.path)
    }
}

compose.desktop {
    application {
        mainClass = "com.passwordmanager.MainKt"
        
        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "PasswordManager"
            packageVersion = "2.0.0"
            
            windows {
                menuGroup = "Password Manager"
            }
            
            macOS {
                bundleID = "com.passwordmanager.desktop"
                infoPlist {
                    extraKeysRawXml = """
                        <key>NSCameraUsageDescription</key>
                        <string>用于扫描另一台设备上的密码二维码。</string>
                    """.trimIndent()
                }
            }
            
            linux {
                packageName = "password-manager"
            }
        }
    }
}
