plugins {
    alias(libs.plugins.justdo.android.feature)
}

android {
    namespace = "com.ahmedelemam.justdo.feature.addproject"
}

dependencies {
    testImplementation(projects.core.testing)
}