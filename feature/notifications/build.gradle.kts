plugins {
    alias(libs.plugins.justdo.android.feature)
}

android {
    namespace = "com.ahmedelemam.justdo.feature.notifications"
}

dependencies {
    testImplementation(projects.core.testing)
}
