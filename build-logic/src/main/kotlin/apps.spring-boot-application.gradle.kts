import org.gradle.api.plugins.jvm.JvmTestSuite
import org.springframework.boot.gradle.plugin.SpringBootPlugin

plugins {
    id("apps.java-common")
    id("org.springframework.boot")
}

testing {
    suites {
        val integrationTest by registering(JvmTestSuite::class) {
            dependencies {
                implementation(project())
                implementation(platform(SpringBootPlugin.BOM_COORDINATES))
                implementation("org.springframework.boot:spring-boot-starter-test")
                runtimeOnly("org.junit.platform:junit-platform-launcher")
            }

            targets {
                all {
                    testTask.configure {
                        description = "Runs repository-level integration tests."
                        group = "verification"
                        shouldRunAfter(tasks.named("test"))
                    }
                }
            }
        }
    }
}

tasks.named("check") {
    dependsOn(testing.suites.named("integrationTest"))
}
