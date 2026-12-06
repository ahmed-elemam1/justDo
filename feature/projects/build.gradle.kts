plugins {
    alias(libs.plugins.justdo.android.feature)
}

android {
    namespace = "com.ahmedelemam.justdo.feature.projects"
}

dependencies {
    testImplementation(projects.core.testing)
}