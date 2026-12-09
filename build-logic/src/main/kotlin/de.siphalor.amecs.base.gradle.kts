import de.siphalor.amecs.gradle.ProjectInfoExtension
import de.siphalor.jcyo.gradle.JcyoTask
import de.siphalor.minecraft_modding_toolkit.gradle.project_plugin.filter.JsonMergeFilterReader
import org.gradle.api.artifacts.component.ModuleComponentSelector
import java.util.*

plugins {
	alias(libs.plugins.licenser)
	alias(mcLibs.plugins.smcmtk)
	alias(mcLibs.plugins.fabric.loom)
	alias(libs.plugins.jcyo)
	id("de.siphalor.amecs.repositories")
	id("de.siphalor.amecs.project-info")
}

val projectInfo = extensions.getByType<ProjectInfoExtension>()

license {
	rule(layout.settingsDirectory.file("LICENSE_HEADER"))
	include("**/*.java")
	projectCreationYear = 2019
}

val testmodSourceSet = sourceSets.register("testmod") {
	compileClasspath += sourceSets.main.get().compileClasspath
	runtimeClasspath += sourceSets.main.get().runtimeClasspath
}
val compatibilityCheckSourceSet = sourceSets.register("compatibilityCheck") {
	compileClasspath += testmodSourceSet.get().compileClasspath
	runtimeClasspath += testmodSourceSet.get().runtimeClasspath
}

val fabricLoaderVersion = libs.versions.fabric.loader.get()
configurations.configureEach {
	resolutionStrategy {
		dependencySubstitution {
			all {
				val selector = requested
				if (selector is ModuleComponentSelector
					&& selector.group == "remapped.net.fabricmc"
					&& selector.module.startsWith("fabric-loader")
				) {
					useTarget("net.fabricmc:fabric-loader:$fabricLoaderVersion")
				}
			}
		}
	}
}

smcmtk {
	useMojangMappings()
	createModConfigurations(listOf(sourceSets.main.get(), testmodSourceSet.get(), compatibilityCheckSourceSet.get()))
}

loom {
	runs {
		register("testmodClient") {
			sourceSet = "testmod"
			client()
		}
	}
}

tasks.validateAccessWidener {
	enabled = false
}

dependencies {
	annotationProcessor(libs.lombok)
	compileOnly(libs.lombok)
	testAnnotationProcessor(libs.lombok)
	testCompileOnly(libs.lombok)

	minecraft(mcLibs.minecraft)
	"modCompileOnly"(libs.fabric.loader)
	"modLocalRuntime"(libs.fabric.loader)

	"testmodImplementation"(sourceSets.main.map { it.output })
	"compatibilityCheckImplementation"(sourceSets.named("testmod").map { it.output })

	"modCompatibilityCheckImplementation"(mcLibs.bundles.compatibility) {
		exclude(group = "net.fabricmc")
	}

	constraints {
		"modCompileOnly"(libs.fabric.loader)
		"modLocalRuntime"(libs.fabric.loader)
		"modImplementation"(libs.fabric.loader)
	}
}

tasks.processResources {
	val version = project.version
	inputs.property("version", version)
	val extraMixins = (smcmtk.mcProps.getting("mixins.extra").orNull?.split(",")?.map { it.trim() } ?: listOf())
		.filter { file("src/main/mixins/$it").exists() }

	inputs.property("extraMixins", extraMixins)

	filesMatching("fabric.mod.json") {
		filter<JsonMergeFilterReader>("merge" to mapOf("version" to version, "mixins" to extraMixins))
	}

	if (extraMixins.isNotEmpty()) {
		from(file("src/main/mixins")) {
			include(extraMixins)
		}
	}
}

java {
	sourceCompatibility = JavaVersion.toVersion(mcLibs.versions.java.get())
	targetCompatibility = JavaVersion.toVersion(mcLibs.versions.java.get())
}

tasks.jar {
	from(layout.settingsDirectory.file("LICENSE"))
}

tasks.register<Jar>("sourcesJar") {
	group = JavaBasePlugin.DOCUMENTATION_GROUP

	dependsOn(tasks.processResources)
	from(sourceSets.main.get().allJava)
	from(layout.buildDirectory.file("resources/main"))
	archiveClassifier.set("sources")
}
java.withSourcesJar()

afterEvaluate {
	tasks.withType<JavaCompile> {
		val compileTask = this
		val scope = name.removeSurrounding("compile", "Java")

		val sourceSetName = if (scope.isEmpty()) { "main" } else { scope.lowercase(Locale.ROOT) }
		val sources = project.file("src/${sourceSetName}/java")
		if (sources.exists()) {
			val jcyoTask = tasks.register<JcyoTask>("jcyo${scope}") {
				inputDirectory = sources
				variables = smcmtk.mcProps.map { props -> props.filterKeys { it.startsWith("preprocessor.") } .mapKeys { it.key.substring("preprocessor.".length)} }
				importOrder = listOf(
					"",
					"com.mojang|net.minecraft",
					"\\#",
				)
			}

			compileTask.dependsOn(jcyoTask)

			if (scope.isEmpty()) {
				tasks.getByName("sourcesJar").dependsOn(jcyoTask)
			}
		}
	}
}
