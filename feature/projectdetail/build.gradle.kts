plugins {
    alias(libs.plugins.justdo.android.feature)
}

android {
    namespace = "com.ahmedelemam.justdo.feature.projectdetail"
}

dependencies {
    testImplementation(projects.core.testing)
}