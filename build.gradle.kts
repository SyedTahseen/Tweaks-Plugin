// Versions mirror the Xed-Editor release the plugin is built against (see its gradle/libs.versions.toml).
plugins {
    id("com.android.application") version "9.3.1"
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21"
}

android {
    namespace = "com.forge.tweaks"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.forge.tweaks.plugin"
        minSdk = 26
        targetSdk = 37
        versionCode = 2
        versionName = "1.1.0"
    }

    buildFeatures { compose = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

kotlin { jvmToolchain(21) }

// Everything below is compileOnly on purpose: the editor already contains these classes and the plugin class
// loader resolves them from the editor at runtime. Bundling them would only bloat/conflict.
dependencies {
    // Xed-Editor's own classes (ExtensionAPI, ServiceTabRegistry, MainActivity, ...). Downloaded by CI or by hand.
    compileOnly(files("libs/sdk.jar"))

    compileOnly(platform("androidx.compose:compose-bom:2025.12.00"))
    compileOnly("androidx.compose.ui:ui")
    compileOnly("androidx.compose.ui:ui-graphics")
    compileOnly("androidx.compose.foundation:foundation")
    compileOnly("androidx.compose.material3:material3")
    compileOnly("androidx.compose.material:material-icons-core:1.7.8")
    compileOnly("androidx.lifecycle:lifecycle-runtime-compose:2.10.0")
    compileOnly("androidx.core:core-ktx:1.17.0")

    // Supertypes of Xed's own classes (MainActivity : AppCompatActivity, MainViewModel/DrawerViewModel : ViewModel).
    // sdk.jar only contains Xed's classes, so the compiler needs these on the classpath to resolve them.
    compileOnly("androidx.appcompat:appcompat:1.7.1")
    compileOnly("androidx.activity:activity:1.12.0")
    compileOnly("androidx.activity:activity-compose:1.12.0")
    compileOnly("androidx.lifecycle:lifecycle-viewmodel-ktx:2.10.0")
    compileOnly("androidx.lifecycle:lifecycle-runtime-ktx:2.10.0")

    compileOnly("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
}
