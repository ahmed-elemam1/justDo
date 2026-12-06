plugins {
    alias(libs.plugins.justdo.android.library)
    alias(libs.plugins.justdo.hilt)
}

android {
    namespace = "com.ahmedelemam.justdo.core.datastore"
}

dependencies {
    api(projects.core.model)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.coroutines.core)
}