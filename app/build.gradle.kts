plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.agriplatform"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.agriplatform"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    sourceSets {
        getByName("main") {
            assets.srcDirs("src/main/assets")
        }
    }
}

dependencies {
    implementation (libs.appcompat)
    implementation (libs.material)
    testImplementation (libs.junit)
    androidTestImplementation (libs.ext.junit)
    androidTestImplementation (libs.espresso.core)
    implementation ("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation ("androidx.recyclerview:recyclerview:1.3.0")
    implementation ("com.github.smarteist:Android-Image-Slider:1.4.0")
    // 高德地图 SDK - 使用兼容版本
    implementation("com.amap.api:map2d:6.0.0") // 2D地图
    implementation("com.amap.api:location:6.3.0") // 定位（使用最新版本）
    implementation("com.amap.api:search:9.7.0") // 搜索
    implementation ("com.github.bumptech.glide:glide:4.14.2")
    annotationProcessor ("com.github.bumptech.glide:compiler:4.14.2")
    implementation ("androidx.cardview:cardview:1.0.0")
}