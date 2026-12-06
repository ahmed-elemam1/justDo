import com.android.build.api.dsl.LibraryExtension
import com.ahmedelemam.justdo.buildlogic.JustDoConfig
import com.ahmedelemam.justdo.buildlogic.configureKotlin
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.library")

        extensions.configure<LibraryExtension> {
            compileSdk = JustDoConfig.COMPILE_SDK
            defaultConfig {
                minSdk = JustDoConfig.MIN_SDK
                testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                // Only modules that actually ship consumer rules need the file.
                if (file("consumer-rules.pro").exists()) {
                    consumerProguardFiles("consumer-rules.pro")
                }
            }
            compileOptions {
                sourceCompatibility = JustDoConfig.JAVA_VERSION
                targetCompatibility = JustDoConfig.JAVA_VERSION
            }
            lint.targetSdk = JustDoConfig.TARGET_SDK
            testOptions.targetSdk = JustDoConfig.TARGET_SDK
            // Unique resource prefix per module avoids clashes, e.g. "core_designsystem_"
            resourcePrefix = path.split("""\W""".toRegex()).drop(1).distinct()
                .joinToString("_").lowercase() + "_"
        }
        configureKotlin()
    }
}