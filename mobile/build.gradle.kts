import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

val gfwVersionCode = providers.gradleProperty("gfwVersionCode").get().toInt()
val gfwVersionName = providers.gradleProperty("gfwVersionName").get()

// Release key from the root keystore.properties (git-ignored, owner's machine only). Without it,
// release keeps the debug key as before (CI, other machines). Same key as :wear: one applicationId.
val releaseKeystore =
    rootProject.file("keystore.properties").takeIf { it.isFile }?.let { file ->
        Properties().apply { file.inputStream().use { load(it) } }
    }

android {
    namespace = "com.glucoseforwatch.mobile"

    signingConfigs {
        if (releaseKeystore != null) {
            create("release") {
                storeFile = rootProject.file(releaseKeystore.getProperty("storeFile"))
                storePassword = releaseKeystore.getProperty("storePassword")
                keyAlias = releaseKeystore.getProperty("keyAlias")
                keyPassword = releaseKeystore.getProperty("keyPassword")
            }
        }
    }
    compileSdk {
        // 37.1: Compose 1.13 (compose-bom 2026.11.01) requires it in its AAR metadata.
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        //noinspection SpellCheckingInspection
        val dexcomShareApplicationId =
            ((project.findProperty("dexcomShareApplicationId") as? String)
                ?: "d89443d2-327c-4a6f-89e5-496bbb0317db").replace("\"", "\\\"")

        applicationId = "com.glucoseforwatch.mobile"
        minSdk = 28
        targetSdk = 37
        versionCode = gfwVersionCode
        versionName = gfwVersionName

        buildConfigField("String", "DEXCOM_SHARE_APPLICATION_ID", "\"$dexcomShareApplicationId\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
        }
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // Per-app language (Android 13+): French by default, English.
    androidResources {
        generateLocaleConfig = true
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }

    packaging {
        resources {
            // BouncyCastle 1.86 (via kadb) ships the same license file in bcprov, bcpkix and bcutil.
            excludes += "META-INF/LICENSE.md"
        }
    }

}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

// AGP wires generated assets through a task @OutputDirectory property; a plain Copy task is never run.
abstract class PrepareWearApkAssetTask : DefaultTask() {
    @get:InputFile
    abstract val wearApk: RegularFileProperty

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun copy() {
        val target = outputDir.get().file("wear/glucose-for-watch-wear.apk").asFile
        target.parentFile.mkdirs()
        wearApk.get().asFile.copyTo(target, overwrite = true)
    }
}

// The phone installs the watch app of the same build type during setup.
val prepareWearApkAssets =
    listOf("debug", "release").associateWith { buildType ->
        tasks.register<PrepareWearApkAssetTask>("prepareWearApkFor${buildType.replaceFirstChar { it.uppercase() }}Assets") {
            description = "Copie wear-$buildType.apk → assets packagés (clé wear/glucose-for-watch-wear.apk)."
            group = "glucose for watch"
            dependsOn(":wear:assemble${buildType.replaceFirstChar { it.uppercase() }}")
            wearApk.set(rootProject.layout.projectDirectory.file("wear/build/outputs/apk/$buildType/wear-$buildType.apk"))
        }
    }

androidComponents {
    onVariants { variant ->
        val prepareTask = prepareWearApkAssets[variant.buildType] ?: return@onVariants
        variant.sources.assets?.addGeneratedSourceDirectory(
            prepareTask,
            PrepareWearApkAssetTask::outputDir,
        )
    }
}
dependencies {
    implementation(project(":core:datalayer-contract"))
    implementation(project(":core:model"))
    implementation(project(":feature:sync"))
    implementation(project(":feature:dexcom-share"))
    implementation(project(":feature:watch-install"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.security.crypto)
    implementation(libs.play.services.wearable)
    // play-services-wearable pulls fragment 1.1.0; registerForActivityResult needs >= 1.3.
    implementation(libs.androidx.fragment)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.kotlinx.coroutines.play.services)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)

    debugImplementation(libs.showkase)
    debugImplementation(libs.showkase.annotation)
    kspDebug(libs.showkase.processor)

    debugImplementation(project(":core:testing"))

    testImplementation(project(":core:testing"))
    testImplementation(libs.junit)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.robolectric)
}
