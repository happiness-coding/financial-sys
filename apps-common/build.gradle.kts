plugins {
    id("apps.java-library")
}

dependencies {
    api(libs.slf4j.api)
    implementation(libs.spring.context)
    implementation(libs.spring.web)
    compileOnly(libs.jakarta.servlet.api)
}
