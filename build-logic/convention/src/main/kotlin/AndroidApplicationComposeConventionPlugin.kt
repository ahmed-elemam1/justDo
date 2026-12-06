import com.android.build.api.dsl.ApplicationExtension
import com.ahmedelemam.justdo.buildlogic.configureComposeCompiler
import com.ahmedelemam.justdo.buildlogic.configureComposeDependencies
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidApplicationComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
        extensions.configure<ApplicationExtension> {
            buildFeatures { compose = true }
        }
        configureComposeDependencies()
        configureComposeCompiler()
    }
}