plugins {
    alias(libs.plugins.justdo.android.feature)
}

android {
    namespace = "com.ahmedelemam.justdo.feature.onboarding"
}

dependencies {
    implementation(libs.androidx.activity.compose) // BackHandler between pager pages
    testImplementation(projects.core.testing)
}