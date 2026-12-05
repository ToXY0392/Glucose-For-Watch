import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

val gfwVersionCode = providers.gradleProperty("gfwVersionCode").get().toInt()
val gfwVersionName = providers.gradleProperty("gfwVersionName").get()

android {
    namespace = "com.glucoseforwatch.mobile"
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

    signingConfigs {
        // Project release key, kept outside the repository (see docs/dev/setup.md). Without it
        // (CI, other machines) release builds fall back to the debug key.
        providers.gradleProperty("gfwReleaseStoreFile").orNull?.let { keystore ->
            create("release") {
                storeFile = file(keystore)
                storePassword = providers.gradleProperty("gfwReleaseStorePassword").get()
                keyAlias = providers.gradleProperty("gfwReleaseKeyAlias").get()
                keyPassword = providers.gradleProperty("gfwReleaseKeyPassword").get()
            }
        }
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

val prepareWearApkForDebugAssets by tasks.registering(PrepareWearApkAssetTask::class) {
    description = "Copie wear-debug.apk → assets packagés (clé wear/glucose-for-watch-wear.apk)."
    group = "glucose for watch"
    dependsOn(":wear:assembleDebug")
    wearApk.set(rootProject.layout.projectDirectory.file("wear/build/outputs/apk/debug/wear-debug.apk"))
}

androidComponents {
    onVariants(selector().withBuildType("debug")) { variant ->
        variant.sources.assets?.addGeneratedSourceDirectory(
            prepareWearApkForDebugAssets,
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
