import org.springframework.boot.gradle.plugin.SpringBootPlugin

plugins {
    java
}

group = providers.gradleProperty("appGroup").get()
version = providers.gradleProperty("appVersion").get()

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

dependencyLocking {
    lockAllConfigurations()
}

dependencies {
    "implementation"(platform(SpringBootPlugin.BOM_COORDINATES))
    "testImplementation"(platform(SpringBootPlugin.BOM_COORDINATES))
    "testImplementation"("org.junit.jupiter:junit-jupiter")
    "testImplementation"("org.assertj:assertj-core")
    "testImplementation"("org.mockito:mockito-junit-jupiter")
    "testRuntimeOnly"("org.junit.platform:junit-platform-launcher")
}

plugins.withId("java-library") {
    dependencies {
        "api"(platform(SpringBootPlugin.BOM_COORDINATES))
    }
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}
