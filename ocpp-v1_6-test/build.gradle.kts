/*
 * Java-OCA-OCPP ocpp16-test gradle build configuration
 */

//plugins {
//    id 'groovy'
//}
//
//dependencies {
//    compile project(':ocpp16j')
//    compile project(':ocpp16s')
//
//    testCompile 'junit:junit:4.13.2'
//    testCompile 'org.codehaus.groovy:groovy-all:3.0.25'
//    testCompile 'org.spockframework:spock-core:2.3-groovy-3.0'
//    testCompile 'org.hamcrest:hamcrest-core:3.0'
//    testCompile 'ch.qos.logback:logback-core:1.3.16'
//    testCompile 'ch.qos.logback:logback-classic:1.3.16'
//    testCompile 'org.slf4j:jul-to-slf4j:2.0.17'
//}
//
//description = 'Java-OCA-OCPP OCPP 1.6 Integration Tests'


plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "eu.chargetime.ocpp.test16"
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
//    implementation(project(":ocpp2"))

    implementation(libs.jsr305)
    implementation(libs.slf4j.api)
    implementation(libs.logback.classic)
    implementation(libs.jaxb.api)
    implementation(libs.java.websocket)

    testImplementation("org.codehaus.groovy:groovy-all:3.0.25")
    testImplementation("org.spockframework:spock-core:2.3-groovy-3.0")
    testImplementation("org.hamcrest:hamcrest-core:3.0")
    testImplementation("ch.qos.logback:logback-core:1.3.16")
    testImplementation("ch.qos.logback:logback-classic:1.3.16")
    testImplementation("org.slf4j:jul-to-slf4j:2.0.17")

//    testCompile 'org.codehaus.groovy:groovy-all:3.0.25'
//    testCompile 'org.spockframework:spock-core:2.3-groovy-3.0'
//    testCompile 'org.hamcrest:hamcrest-core:3.0'
//    testCompile 'ch.qos.logback:logback-core:1.3.16'
//    testCompile 'ch.qos.logback:logback-classic:1.3.16'
//    testCompile 'org.slf4j:jul-to-slf4j:2.0.17'


    implementation(libs.mockito.core)
    implementation(libs.hamcrest.all)

}