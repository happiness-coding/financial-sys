plugins {
    `kotlin-dsl`
}

dependencyLocking {
    lockAllConfigurations()
}

dependencies {
    implementation(libs.spring.boot.gradle.plugin)
}
