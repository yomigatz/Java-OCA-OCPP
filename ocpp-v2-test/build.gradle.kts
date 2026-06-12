/*
 * Java-OCA-OCPP ocpp2-test gradle build configuration
 */

//dependencies {
//    compile project(':ocpp16j')
//    compile project(':ocpp16s')
//    compile project(':ocpp16-test')
//    compile project(':ocpp2')
//
//    compile 'com.google.code.findbugs:jsr305:3.0.2'
//
//    testCompile 'junit:junit:4.13.2'
//    testCompile 'org.mockito:mockito-core:4.11.0'
//    testCompile 'org.hamcrest:hamcrest-core:3.0'
//}
//
//description = 'Java-OCA-OCPP OCPP 2.x Integration Tests'

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "eu.chargetime.ocpp.test"
    compileSdk = 36

    defaultConfig {
        minSdk = 26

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

//    implementation(project(":ocpp16j"))
//    implementation(project(":ocpp16s"))
//    implementation(project(":ocpp16-test"))
    implementation(project(":ocpp-common"))
    implementation(project(":ocpp-json"))
    implementation(project(":ocpp16"))
    implementation(project(":ocpp16j"))
    implementation(project(":ocpp2"))

    implementation(libs.jsr305)
//    implementation(libs.slf4j.api)
//    implementation(libs.logback.classic)
//    implementation(libs.jaxb.api)
//    implementation(libs.java.websocket)

    implementation(libs.mockito.core)
    implementation(libs.hamcrest.all)

}