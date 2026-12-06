import com.android.build.api.dsl.ApplicationExtension
import com.ahmedelemam.justdo.buildlogic.JustDoConfig
import com.ahmedelemam.justdo.buildlogic.configureKotlin
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.application")

        extensions.configure<ApplicationExtension> {
            compileSdk = JustDoConfig.COMPILE_SDK
            defaultConfig {
                minSdk = JustDoConfig.MIN_SDK
                targetSdk = JustDoConfig.TARGET_SDK
            }
            compileOptions {
                sourceCompatibility = JustDoConfig.JAVA_VERSION
                targetCompatibility = JustDoConfig.JAVA_VERSION
            }
        }
        configureKotlin()
    }
}