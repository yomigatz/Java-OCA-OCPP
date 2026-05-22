/*
 * Java-OCA-OCPP ocpp-json gradle build configuration
 */

//dependencies {
//    compile project(':ocpp-common')
//    compile 'com.google.code.gson:gson:2.13.2'
//    compile 'org.java-websocket:Java-WebSocket:1.6.0'
//
//    testCompile 'junit:junit:4.13.2'
//    testCompile 'org.mockito:mockito-core:4.11.0'
//    testCompile 'org.hamcrest:hamcrest-core:3.0'
//}
//
//task javadocJar(type: Jar) {
//    classifier = 'javadoc'
//    from(javadoc.destinationDir)
//}
//
//description = 'Java-OCA-OCPP OCPP JSON Transport'
//publishing.publications.maven.artifact(javadocJar)
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "eu.chargetime.ocpp.json"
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

    implementation(project(":ocpp-common"))
    implementation(libs.gson)
    implementation(libs.java.websocket)
    implementation(libs.mockito.core)
    implementation(libs.hamcrest.all)
}