/*
 * Java-OCA-OCPP ocpp-common gradle build configuration
 */

//dependencies {
//    compile 'com.google.code.findbugs:jsr305:3.0.2'
//    compile 'org.slf4j:slf4j-api:2.0.17'
//    compile 'ch.qos.logback:logback-classic:1.3.16'
//    compile group: 'javax.xml.bind', name: 'jaxb-api', version: '2.3.1'
//
//    testCompile 'junit:junit:4.13.2'
//    testCompile 'org.mockito:mockito-core:4.11.0'
//    testCompile 'org.hamcrest:hamcrest-all:1.3'
//}
//
//description = 'Java-OCA-OCPP OCPP Common Package'
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "eu.chargetime.ocpp"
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

    implementation(libs.jsr305)
    implementation(libs.slf4j.api)
    implementation(libs.logback.classic)
    implementation(libs.jaxb.api)
    implementation(libs.mockito.core)
    implementation(libs.hamcrest.all)
}