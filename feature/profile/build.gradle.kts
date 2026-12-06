plugins {
    alias(libs.plugins.justdo.android.feature)
}

android {
    namespace = "com.ahmedelemam.justdo.feature.profile"
}

dependencies {
    testImplementation(projects.core.testing)
}