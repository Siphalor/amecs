plugins {
	id("de.siphalor.amecs.core")
	id("de.siphalor.amecs.publishing.maven")
}

val testmodModifiersSourceSet = sourceSets.register("testmodModifiers") {
	compileClasspath += sourceSets.main.get().compileClasspath
	runtimeClasspath += sourceSets.main.get().runtimeClasspath
}

smcmtk {
	createModConfigurations(listOf(testmodModifiersSourceSet.get()))
	useAccessWidener(project.layout.projectDirectory.file("src/main/resources/amecs_mouse_inputs.accesswidener"))
}

dependencies {
	compileOnly(project(":amecs-priority-key-mappings", configuration = "namedElements"))
	modRuntimeOnly(fabricApi.module("fabric-resource-loader-v0", mcLibs.versions.fabric.api.get()))

	modTestmodImplementation(fabricApi.module(smcmtk.mcProps.getting("fabric.api.key_mapping_module").get(), mcLibs.versions.fabric.api.get()))
	testmodImplementation(project(":amecs-priority-key-mappings", configuration = "namedElements"))

	"testmodModifiersImplementation"(sourceSets.main.map { it.output })
	"testmodModifiersRuntimeOnly"(project(":amecs-key-modifiers", configuration = "namedElements"))
}
