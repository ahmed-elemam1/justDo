plugins {
    alias(libs.plugins.justdo.android.application)
    alias(libs.plugins.justdo.android.application.compose)
    alias(libs.plugins.justdo.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.ahmedelemam.justdo"

    buildFeatures {
        buildConfig = true
    }
    defaultConfig {
        applicationId = "com.ahmedelemam.justdo"
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
}

dependencies {
    implementation(projects.core.data)
    implementation(projects.core.designsystem)
    implementation(projects.feature.onboarding)
    implementation(projects.feature.calendar)
    implementation(projects.feature.addtask)
    implementation(projects.core.ui)
    implementation(projects.core.navigation)
    implementation(projects.feature.addproject)
    implementation(projects.feature.projects)
    implementation(projects.feature.projectdetail)
    implementation(projects.feature.profile)
    implementation(projects.feature.search)
    implementation(projects.feature.taskdetail)
    implementation(projects.feature.notifications)
    implementation(projects.core.notifications)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.hilt.work)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.appcompat) // AppCompatActivity: per-app language below Android 13
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.material3)
    implementation(projects.feature.home)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}