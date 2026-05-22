/*
 * Java-OCA-OCPP ocpp2 gradle build configuration
 */

//dependencies {
//    compile project(':ocpp-common')
//    compile project(':ocpp-json')
//
//    compile 'com.google.code.findbugs:jsr305:3.0.2'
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
//description = 'Java-OCA-OCPP OCPP 2.x'
//publishing.publications.maven.artifact(javadocJar)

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

    implementation(project(":ocpp-common"))
    implementation(project(":ocpp-json"))

    implementation(libs.jsr305)
    implementation(libs.slf4j.api)
    implementation(libs.logback.classic)
    implementation(libs.jaxb.api)
    implementation(libs.java.websocket)

    implementation(libs.mockito.core)
    implementation(libs.hamcrest.all)
}