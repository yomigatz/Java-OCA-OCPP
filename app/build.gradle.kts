plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
//    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.serialization)

}

android {
    namespace = "com.charge.ocpp.sample"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.charge.ocpp.sample"
        minSdk = 26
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        viewBinding = true
        dataBinding = true
    }

    // 将 packaging 块移到这里
    packaging {
//        resources.excludes.add("META-INF/NOTICE.md")
        resources.excludes.add("META-INF/LICENSE-2.0.txt")
        resources.excludes.add("META-INF/LICENSE.md")
        resources.excludes.add("META-INF/NOTICE.md")
        resources.pickFirsts.add("LICENSE-2.0.txt")
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    // androidx
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.work)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.fragment)
    implementation(libs.androidx.multidex)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.constraintlayout)

    // compose
//    implementation(libs.androidx.activity.compose)
//    implementation(platform(libs.androidx.compose.bom))
//    implementation(libs.androidx.compose.ui)
//    implementation(libs.androidx.compose.ui.graphics)
//    implementation(libs.androidx.compose.ui.tooling.preview)
//    implementation(libs.androidx.compose.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
//    androidTestImplementation(platform(libs.androidx.compose.bom))
//    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
//    debugImplementation(libs.androidx.compose.ui.tooling)
//    debugImplementation(libs.androidx.compose.ui.test.manifest)
//    implementation(libs.androidx.lifecycle.viewmodel.compose)
//    implementation(libs.androidx.navigation.compose)

    implementation(libs.kotlinx.serialization.json)
    // 协程(版本自定)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)

    implementation(libs.nanohttpd)
    implementation(libs.nanohttpd.websocket)
    implementation(libs.nanohttpd.webserver)
    implementation(libs.roundView)

//    implementation(libs.androidServer.core)
//    implementation(libs.androidServer.gson)
    implementation(project(":net-core"))
    implementation(project(":net-gson"))

    implementation("io.netty:netty-all:4.1.48.Final")

    implementation("com.github.fengzhizi715.Kotlin-Coroutines-Utils:common:v1.1.4")
    implementation("com.github.fengzhizi715.SAF-Kotlin-Utils:saf-kotlin-ext:v0.23")
    implementation("com.github.fengzhizi715.SAF-Kotlin-Utils:saf-kotlin-utils:v0.23")
    implementation("com.neovisionaries:nv-websocket-client:2.14")

    // 扫码
    implementation("com.github.jenly1314:zxing-lite:3.4.1")
    // 弹窗实现
    implementation(libs.xpopup)
    implementation(project(":lib-server-data"))
    implementation(project(":lib-utils"))

}