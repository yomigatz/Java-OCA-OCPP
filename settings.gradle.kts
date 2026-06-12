/*
 * Java-OCA-OCPP gradle settings
 */

//rootProject.name = 'java-oca-ocpp'
//
//import org.gradle.util.GradleVersion
//
//        if (GradleVersion.current() < GradleVersion.version("5.0")) {
//            enableFeaturePreview('STABLE_PUBLISHING')
//        }
//
//include(':ocpp16')
//include(':ocpp16j')
//include(':ocpp16s')
//include(':ocpp16-test')
//include(':ocpp2')
//include(':ocpp2-test')
//include(':ocpp-common')
//include(':ocpp-json')
//
//project(':ocpp16').projectDir = file('ocpp-v1_6')
//project(':ocpp16j').projectDir = file('ocpp-v1_6-json')
//project(':ocpp16s').projectDir = file('ocpp-v1_6-soap')
//project(':ocpp16-test').projectDir = file('ocpp-v1_6-test')
//project(':ocpp2').projectDir = file('ocpp-v2')
//project(':ocpp2-test').projectDir = file('ocpp-v2-test')


pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
        maven { url = uri("https://jitpack.io") }
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()

        maven { url = uri("https://jitpack.io") }
        gradlePluginPortal()
    }
}

rootProject.name = "Java-OCA-OCPP"
include(":app")
include(":net-core")
include(":net-gson")

//include(":ocpp16")
//include(":ocpp16j")
////include(":ocpp16s")
//include(":ocpp16-test")
//include(":ocpp2")
//include(":ocpp2-test")
//include(":ocpp-common")
//include(":ocpp-json")

//project(":ocpp16").projectDir = file("./ocpp-v1_6")
//project(":ocpp16j").projectDir = file("./ocpp-v1_6-json")
////project(":ocpp16s").projectDir = file("./ocpp-v1_6-soap")
//project(":ocpp16-test").projectDir = file("./ocpp-v1_6-test")
//project(":ocpp2").projectDir = file("./ocpp-v2")
//project(":ocpp2-test").projectDir = file("./ocpp-v2-test")


project(":net-core").projectDir = file("./net/core")
project(":net-gson").projectDir = file("./net/gson")


include(":lib-server-data")
project(":lib-server-data").projectDir = file("./common-data/lib-server-data")

include(":lib-utils")
project(":lib-utils").projectDir = file("./common/lib-utils")

include(":lib-ocpp-common")
project(":lib-ocpp-common").projectDir = file("./ocpp/lib-ocpp-common")
include(":lib-ocpp-json")
project(":lib-ocpp-json").projectDir = file("./ocpp/lib-ocpp-json")
