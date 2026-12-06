plugins {
    alias(libs.plugins.justdo.android.library)
    alias(libs.plugins.justdo.hilt)
}

android {
    namespace = "com.ahmedelemam.justdo.core.data"
}

dependencies {
    api(projects.core.domain)            // features see the interfaces + use cases…
    implementation(projects.core.database)  // …but never Room
    implementation(projects.core.datastore) // …or DataStore
    implementation(libs.androidx.appcompat) // per-app language (back-ported below Android 13)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}