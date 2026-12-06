plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // Project 2 支柱 1：Room 的 @Entity / @Dao / @Database 由 KSP 在编译期生成实现
    alias(libs.plugins.ksp)
}

// Project 2 支柱 3：Firebase Firestore
// 只在 app/google-services.json 存在时才接入 —— 这样没有凭证的机器也能编译和演示
// 前三个支柱；把真实的 json 放进来后，下次构建自动生效（无需改任何代码）。
if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
}

android {
    namespace = "com.a206734.siramiq"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.a206734.siramiq"
        minSdk = 24
        targetSdk = 37
        versionCode = 6
        versionName = "6.0 · Project 2"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.animation)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // ---- Lab 4：导航 + ViewModel ----
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    // ---- Project 2 · 支柱 1：Room 本地持久化 ----
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.lifecycle.runtime.compose)

    // ---- Project 2 · 异步：协程 ----
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.play.services)

    // ---- Project 2 · 支柱 2：Retrofit 拉 Open-Meteo 降雨预报 ----
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging.interceptor)

    // ---- Project 2 · 支柱 3：Firebase Firestore 社区共享数据 ----
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.firestore)

    // ---- Project 2 · 支柱 4：GPS 定位 ----
    implementation(libs.play.services.location)

    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
