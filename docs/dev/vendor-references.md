# Vendor references

Official documentation for the platforms and libraries the project relies on. Links only:
versions live in [gradle/libs.versions.toml](../../gradle/libs.versions.toml).

Collected on 2026-05-06 in the former `docs/ref/` folder (branch `archive/docs-widget-g7`),
recovered on 2026-12-08. Not re-checked since; fix a dead link when you meet one.

## Dexcom

The Share endpoints (`ShareWebServices/...`) used by `:feature:dexcom-share` are **not published**
by Dexcom as a third-party API; server changes can break the client without notice. The app
does not use the official OAuth v3 API below; it is listed for comparison.

| Topic | Link |
|-------|------|
| Dexcom Developer (official API) | https://developer.dexcom.com/ |
| API v3 endpoint overview | https://developer.dexcom.com/docs/dexcomv3/endpoint-overview |
| API v3 authentication | https://developer.dexcom.com/docs/dexcom/authentication/ |
| Direct to Watch (FAQ) | https://www.dexcom.com/en-us/faqs/what-is-direct-to-watch |
| G7 compatibility | https://www.dexcom.com/compatibility/g7 |
| Direct to Watch (healthcare providers) | https://provider.dexcom.com/what-direct-watch |
| Share on the watch (healthcare providers) | https://provider.dexcom.com/share-available-my-patients-watch-when-direct-watch-mode |

## Wear OS

| Topic | Link |
|-------|------|
| Wear OS training | https://developer.android.com/training/wearables |
| Data Layer API | https://developer.android.com/training/wearables/data/events |
| Wear UI principles | https://developer.android.com/design/ui/wear |
| Tiles | https://developer.android.com/training/wearables/tiles |
| Complications | https://developer.android.com/training/wearables/user-interface/complications |
| `com.google.android.gms.wearable` reference | https://developers.google.com/android/reference/com/google/android/gms/wearable/package-summary |

## Android and Jetpack

| Topic | Link |
|-------|------|
| Android documentation | https://developer.android.com/ |
| Architecture libraries | https://developer.android.com/topic/libraries/architecture |
| WorkManager | https://developer.android.com/topic/libraries/architecture/workmanager |
| AndroidX Security | https://developer.android.com/jetpack/androidx/releases/security |
| Material 3 | https://m3.material.io/ |

## Kotlin, Gradle and build

| Topic | Link |
|-------|------|
| Kotlin | https://kotlinlang.org/docs/home.html |
| Gradle user manual | https://docs.gradle.org/current/userguide/userguide.html |
| Android Gradle Plugin | https://developer.android.com/build |
| AGP release notes | https://developer.android.com/build/releases/gradle-plugin |
| JDKs for Android builds | https://developer.android.com/build/jdks |
| R8 / code shrinking | https://developer.android.com/build/shrink-code |
| adb | https://developer.android.com/tools/adb |
| kadb | https://github.com/flyfishxu/kadb |
| Guava | https://github.com/google/guava/wiki |
