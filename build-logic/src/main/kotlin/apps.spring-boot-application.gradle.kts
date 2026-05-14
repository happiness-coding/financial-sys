import org.springframework.boot.gradle.plugin.SpringBootPlugin

plugins {
    id("apps.java-common")
    id("org.springframework.boot")
}

val mainSourceSet = sourceSets.main.get()

val integrationTestSourceSet = sourceSets.create("integrationTest") {
    compileClasspath += mainSourceSet.output + mainSourceSet.compileClasspath
    runtimeClasspath += output + compileClasspath
}

configurations[integrationTestSourceSet.implementationConfigurationName].extendsFrom(configurations.testImplementation.get())
configurations[integrationTestSourceSet.runtimeOnlyConfigurationName].extendsFrom(configurations.testRuntimeOnly.get())

dependencies {
    add(integrationTestSourceSet.implementationConfigurationName, platform(SpringBootPlugin.BOM_COORDINATES))
    add(integrationTestSourceSet.implementationConfigurationName, "org.springframework.boot:spring-boot-starter-test")
    add(integrationTestSourceSet.runtimeOnlyConfigurationName, "org.junit.platform:junit-platform-launcher")
}

val integrationTest by tasks.registering(Test::class) {
    description = "Runs repository-level integration tests."
    group = "verification"
    testClassesDirs = integrationTestSourceSet.output.classesDirs
    classpath = integrationTestSourceSet.runtimeClasspath
    shouldRunAfter(tasks.named("test"))
    useJUnitPlatform()
}

tasks.named("check") {
    dependsOn(integrationTest)
}
