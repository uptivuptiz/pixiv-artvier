import java.util.Properties
import java.io.FileInputStream

plugins {
    id("com.android.application")
    id("kotlin-android")
    // The Flutter Gradle Plugin must be applied after the Android and Kotlin Gradle plugins.
    id("dev.flutter.flutter-gradle-plugin")
}

val keystoreProperties = Properties()
val keystorePropertiesFile = rootProject.file("key.properties")
if (keystorePropertiesFile.exists()) {
    keystoreProperties.load(FileInputStream(keystorePropertiesFile))
}

android {
    namespace = "org.augenblick.artvier"
    compileSdk = flutter.compileSdkVersion
    ndkVersion = flutter.ndkVersion

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = JavaVersion.VERSION_11.toString()
    }

    defaultConfig {
        // TODO: Specify your own unique Application ID (https://developer.android.com/studio/build/application-id.html).
        applicationId = "org.augenblick.artvier"
        minSdk = flutter.minSdkVersion
        targetSdk = flutter.targetSdkVersion // 33
        versionCode = flutter.versionCode
        versionName = flutter.versionName
    }

    buildFeatures {
        buildConfig = true
    }

    signingConfigs {
        create("release") {
            // Use debug signing for development if no release keys are configured
            if (keystoreProperties.containsKey("keyAlias") &&
                keystoreProperties.containsKey("keyPassword") &&
                keystoreProperties.containsKey("storeFile") &&
                keystoreProperties.containsKey("storePassword")) {
                keyAlias = keystoreProperties["keyAlias"] as String
                keyPassword = keystoreProperties["keyPassword"] as String
                storeFile = keystoreProperties["storeFile"]?.let { file(it) }
                storePassword = keystoreProperties["storePassword"] as String
            } else {
                // Fallback to debug keys for development builds
                keyAlias = "androiddebugkey"
                keyPassword = "android"
                storeFile = file("${System.getProperty("user.home")}/.android/debug.keystore")
                storePassword = "android"
            }
        }
    }

    buildTypes {
        release {
            // 启用分包
            isMinifyEnabled = true
            isShrinkResources = true

            // Use debug signing for development builds
            signingConfig = signingConfigs.getByName("release")

            // 分包配置
            splits {
                abi {
                    isEnable = true
                    reset()
                    include("armeabi-v7a", "arm64-v8a", "x86_64")
                    isUniversalApk = true  // 是否生成通用 APK
                }
            }
        }
        debug {
            signingConfig = signingConfigs.getByName("release")
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-DEBUG"
        }
        named("profile")  {
            signingConfig = signingConfigs.getByName("release")
            // applicationIdSuffix = ".profile"
            versionNameSuffix = "-PROFILE"
        }
    }
}

flutter {
    source = "../.."
}
