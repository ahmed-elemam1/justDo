plugins {
    alias(libs.plugins.justdo.android.feature)
}

android {
    namespace = "com.ahmedelemam.justdo.feature.home"
}

dependencies {
    testImplementation(projects.core.testing)
}