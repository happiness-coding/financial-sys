plugins {
    id("apps.spring-boot-application")
}

dependencies {
    implementation(project(":apps-common"))
    implementation(project(":access-manager"))
    implementation(project(":liquidity-manager"))

    implementation(libs.spring.boot.starter.web)
    implementation(libs.spring.boot.starter.actuator)
    implementation(libs.spring.boot.starter.validation)
    implementation(libs.logstash.logback.encoder)

    testImplementation(libs.spring.boot.starter.test)
}
