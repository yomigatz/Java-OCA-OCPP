plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    // For ObjectBox: apply the kapt and ObjectBox plugin
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.objectbox)
    alias(libs.plugins.serialization)
}

android {
    namespace = "com.common.charge.data"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        minSdk = libs.versions.minSdk.get().toInt()

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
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
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // JSON序列化库, 首选推荐使用
    implementation(libs.kotlinx.serialization.json)

    // mail
    // Jakarta Mail 项目: https://eclipse-ee4j.github.io/mail/
    // GitHub 仓库: https://github.com/eclipse-ee4j/mail
    // 问题追踪: https://github.com/eclipse-ee4j/mail/issues
    implementation("org.simplejavamail:simple-java-mail:8.12.6") {
        // 排除之前冲突的注解库
        exclude(group = "com.github.bbottema", module = "jetbrains-runtime-annotations")
    }
//    implementation("org.jetbrains:annotations:23.0.0")
//    implementation("com.sun.mail:android-mail:1.6.8")
//    implementation("com.sun.mail:android-activation:1.6.8")

}