plugins {
    alias(libs.plugins.justdo.android.library)
    alias(libs.plugins.justdo.android.library.compose)
}

android {
    namespace = "com.ahmedelemam.justdo.core.designsystem"
}

dependencies {
    // api: every module using the design system also gets Compose + Material 3
    api(libs.androidx.compose.foundation)
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.ui)
}