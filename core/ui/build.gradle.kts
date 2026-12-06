plugins {
    alias(libs.plugins.justdo.android.library)
    alias(libs.plugins.justdo.android.library.compose)
}

android {
    namespace = "com.ahmedelemam.justdo.core.ui"
}

dependencies {
    api(projects.core.designsystem)
    api(projects.core.model)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.core.ktx)

    testImplementation(libs.junit)
}