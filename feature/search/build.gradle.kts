plugins {
    alias(libs.plugins.justdo.android.feature)
}

android {
    namespace = "com.ahmedelemam.justdo.feature.search"
}

dependencies {
    testImplementation(projects.core.testing)
}