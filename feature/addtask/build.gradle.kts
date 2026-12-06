plugins {
    alias(libs.plugins.justdo.android.feature)
}

android {
    namespace = "com.ahmedelemam.justdo.feature.addtask"
}

dependencies {
    testImplementation(projects.core.testing)
}