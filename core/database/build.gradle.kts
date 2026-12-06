plugins {
    alias(libs.plugins.justdo.android.library)
    alias(libs.plugins.justdo.hilt)
    alias(libs.plugins.room)
}

android {
    namespace = "com.ahmedelemam.justdo.core.database"
}

room3 {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    api(projects.core.model)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.sqlite.bundled)
    ksp(libs.androidx.room.compiler)
}