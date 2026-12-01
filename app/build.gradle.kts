plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.ubuntubox.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.ubuntubox.app"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"

        ndk { 
            abiFilters += listOf("arm64-v8a") 
        }

        externalNativeBuild { 
            cmake { 
                cppFlags += "-O2 -s" 
            } 
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }

    androidResources { 
        noCompress += listOf("xz", "tar", "gz") 
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug { 
            isMinifyEnabled = false 
        }
    }

    externalNativeBuild { 
        cmake { 
            path = file("src/main/cpp/CMakeLists.txt") 
        } 
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.webkit:webkit:1.11.0")
    implementation("androidx.core:core-ktx:1.13.1")
    
    // Library untuk ekstrak tar.gz secara aman
    implementation("org.apache.commons:commons-compress:1.26.2")
}