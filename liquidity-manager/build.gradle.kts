plugins {
    id("apps.java-library")
}

dependencies {
    implementation(project(":apps-common"))
    implementation(project(":access-manager"))
    implementation(libs.spring.context)
    implementation(libs.spring.tx)
    implementation(libs.spring.web)
    implementation(libs.jakarta.validation.api)
    testImplementation(libs.spring.boot.starter.test)
    testRuntimeOnly(libs.jakarta.servlet.api)
    testRuntimeOnly(libs.spring.boot.starter.jackson)
    testRuntimeOnly(libs.spring.boot.starter.validation)
    testRuntimeOnly(libs.spring.webmvc)
}
