plugins {
    alias(libs.plugins.justdo.android.feature)
}

android {
    namespace = "com.ahmedelemam.justdo.feature.calendar"
}

dependencies {
    testImplementation(projects.core.testing)
}