plugins {
    alias(libs.plugins.android.library)
}

// Code the phone app and the watch app share: command shapes, status rules, the one way to send
// a command. Kept free of Android UI and resources so its tests run as plain JUnit.
android {
    namespace = "com.ferhatsanli.comapp.shared"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        minSdk = 33
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    testOptions {
        unitTests.all { test ->
            test.testLogging {
                events("passed", "skipped", "failed")
                exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
            }
        }
    }
}

dependencies {
    api(platform(libs.firebase.bom))
    api(libs.firebase.database)
    testImplementation(libs.junit)
}
