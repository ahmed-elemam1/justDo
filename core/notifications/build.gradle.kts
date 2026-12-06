plugins {
    alias(libs.plugins.justdo.android.library)
    alias(libs.plugins.justdo.hilt)
}

android {
    namespace = "com.ahmedelemam.justdo.core.notifications"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.ui) // category colours and icons for the large icon
    implementation(platform(libs.androidx.compose.bom)) // core:ui's Compose artifacts take their versions from the BOM
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.hilt.work)
    ksp(libs.androidx.hilt.compiler) // generates the @HiltWorker factories
}