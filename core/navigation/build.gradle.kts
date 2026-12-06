plugins {
    alias(libs.plugins.justdo.android.library)
    alias(libs.plugins.justdo.android.library.compose)
}

android {
    namespace = "com.ahmedelemam.justdo.core.navigation"
}

dependencies {
    api(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3) // a ViewModel store per entry, kept per tab

    testImplementation(libs.junit)
}
