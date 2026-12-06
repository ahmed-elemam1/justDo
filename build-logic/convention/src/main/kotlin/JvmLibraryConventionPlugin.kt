import com.ahmedelemam.justdo.buildlogic.JustDoConfig
import com.ahmedelemam.justdo.buildlogic.configureKotlin
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.kotlin.dsl.configure

class JvmLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("org.jetbrains.kotlin.jvm")
        extensions.configure<JavaPluginExtension> {
            sourceCompatibility = JustDoConfig.JAVA_VERSION
            targetCompatibility = JustDoConfig.JAVA_VERSION
        }
        configureKotlin()
    }
}