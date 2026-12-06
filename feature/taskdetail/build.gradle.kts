plugins {
    alias(libs.plugins.justdo.android.feature)
}

android {
    namespace = "com.ahmedelemam.justdo.feature.taskdetail"
}

dependencies {
    testImplementation(projects.core.testing)
}