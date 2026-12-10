import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.kotlin.serialization)
}

kotlin {
    android {
        namespace = "com.family.tree.core"
        compileSdk {
            version = release(libs.versions.android.compileSdk.get().toInt()) {
                minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
            }
        }
        minSdk = libs.versions.android.minSdk.get().toInt()
    }

    jvm("desktop")
    
    // iOS targets
    iosArm64()
    iosSimulatorArm64()
    
    // Web target
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }

    val generateBuildConfig = tasks.register("generateBuildConfig") {
        val version = project.version.toString()
        val packageName = "com.family.tree.core"
        val outputDir = layout.buildDirectory.dir("generated/buildConfig/commonMain/kotlin").get().asFile
        inputs.property("version", version)
        outputs.dir(outputDir)

        doLast {
            val outputFile = file("${outputDir.path}/${packageName.replace(".", "/")}/BuildConfig.kt")
            outputFile.parentFile.mkdirs()
            outputFile.writeText(
                """
                package $packageName

                /**
                 * Build configuration constants.
                 * Automatically generated from gradle.properties.
                 */
                object BuildConfig {
                    const val APP_VERSION = "$version"
                }
                """.trimIndent()
            )
        }
    }

    sourceSets {
        commonMain {
            kotlin.srcDir(generateBuildConfig.map { it.outputs.files.asPath })
            dependencies {
                implementation(libs.kotlinx.serialization.json)
                implementation(libs.ktor.client.core)
                implementation(libs.okio)
                implementation(libs.llamatik)
                implementation(libs.commons.compress)
                api(libs.koin.core)
                api(libs.koog.agents)
            }
        }
        
        commonTest.dependencies {
            implementation(kotlin("test"))
        }

        androidMain.dependencies {
            implementation(libs.ktor.client.okhttp)
            implementation(libs.androidx.security.crypto)
            implementation(libs.pdfbox.android)
            api(libs.koin.android)
            implementation(libs.kotlin.reflect)
            compileOnly(files("../libs/sherpa-onnx/sherpa-onnx-1.13.8.aar"))
        }
        
        named("desktopMain") {
            dependencies {
                implementation(libs.ktor.client.cio)
                implementation(libs.kotlin.reflect)
                implementation(files("../libs/sherpa-onnx/sherpa-onnx-jvm-1.13.8.jar"))
                implementation(libs.jna)
            }
        }
        
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
        
        named("wasmJsMain") {
            dependencies {
                implementation(libs.ktor.client.js)
            }
        }
    }
    targets.all {
        compilations.all {
            compileTaskProvider.configure {
                compilerOptions {
                    freeCompilerArgs.add("-Xexpect-actual-classes")
                }
            }
        }
    }
    // Align Kotlin JVM toolchain in this module to 25
    jvmToolchain(libs.versions.java.get().toInt())
}
