# Gradle Introduction

This project uses Gradle to compile Java code, run tests, package the Spring Boot application, and manage dependencies.

Use the Gradle wrapper from the project root:

```bash
./gradlew build
```

Avoid using a locally installed `gradle` command. The wrapper keeps everyone on the same Gradle version.

## Common Commands

```bash
./gradlew build
```

Compiles all modules, runs tests, runs integration tests, and builds the application.

```bash
./gradlew clean build
```

Deletes previous build output and runs a fresh build.

```bash
./gradlew :access-manager:test
```

Runs tests for one module.

```bash
./gradlew integrationTest
```

Runs repository-level integration tests.

```bash
./gradlew bootRun
```

Starts the Spring Boot application locally.

```bash
./gradlew tasks
```

Shows available Gradle tasks.

```bash
./gradlew dependencies
```

Shows dependency trees. For one module:

```bash
./gradlew :access-manager:dependencies --configuration compileClasspath
```

## Project Structure

This is a multi-module Gradle project:

```text
apps-workflow-manager
├── build.gradle.kts
├── settings.gradle.kts
├── gradle/libs.versions.toml
├── apps-common
├── access-manager
├── liquidity-manager
└── build-logic
```

The root project is the runnable Spring Boot application.

The submodules are Java library modules:

- `apps-common`: shared code used by other modules
- `access-manager`: access/payment instruction logic
- `liquidity-manager`: liquidity-related logic

The root application depends on the library modules and packages them into the final Spring Boot application.

## Gradle Knowledge

### Project

In Gradle, each module is called a project.

Examples:

```text
:                    root project
:apps-common         subproject
:access-manager      subproject
:liquidity-manager   subproject
```

The `:` syntax is Gradle's project path syntax.

### Task

A task is one unit of build work.

Examples:

```text
compileJava
test
jar
bootJar
bootRun
integrationTest
build
```

When you run:

```bash
./gradlew build
```

Gradle runs a graph of tasks. `build` depends on other tasks such as compile, test, check, and package tasks.

### Plugin

A Gradle plugin is reusable build behavior.

The built-in Java plugin:

```kotlin
plugins {
    java
}
```

adds Java build features:

```text
compileJava
test
jar
implementation
testImplementation
```

The built-in Java Library plugin:

```kotlin
plugins {
    `java-library`
}
```

adds Java library behavior, including the `api(...)` dependency scope.

The Spring Boot plugin:

```kotlin
plugins {
    id("org.springframework.boot")
}
```

adds Spring Boot behavior:

```text
bootRun
bootJar
Spring Boot executable packaging
```

This project also has custom plugins from `build-logic`:

```kotlin
id("apps.java-library")
id("apps.spring-boot-application")
```

These are our own reusable build rules.

### Configuration

A configuration is a dependency bucket.

Common configurations:

```kotlin
implementation(...)
```

Use this for dependencies needed by the module's production code.

```kotlin
api(...)
```

Use this in library modules when consumers of this module also need to see the dependency.

```kotlin
compileOnly(...)
```

Use this when the dependency is needed only to compile, but is provided at runtime by something else.

```kotlin
testImplementation(...)
```

Use this for dependencies needed by tests.

```kotlin
testRuntimeOnly(...)
```

Use this for dependencies needed only when tests run.

Prefer the narrowest configuration that works.

### Version Catalog

The file `gradle/libs.versions.toml` is the version catalog.

It gives dependencies short aliases:

```toml
spring-context = { module = "org.springframework:spring-context" }
```

Then build files can use:

```kotlin
implementation(libs.spring.context)
```

This avoids repeating dependency strings everywhere.

### BOM

BOM means Bill of Materials.

The Spring Boot BOM manages compatible dependency versions for Spring and related libraries.

That is why this alias has no explicit version:

```toml
spring-context = { module = "org.springframework:spring-context" }
```

The version comes from Spring Boot.

## Important Files

### `gradlew` and `gradlew.bat`

These are wrapper scripts.

- `gradlew` is for macOS/Linux.
- `gradlew.bat` is for Windows.

Use:

```bash
./gradlew build
```

### `gradle/wrapper/gradle-wrapper.properties`

This defines the Gradle version used by the project.

Current version:

```properties
distributionUrl=https\://services.gradle.org/distributions/gradle-8.14.5-bin.zip
```

If this version changes, everyone who uses `./gradlew` will use the new Gradle version.

### `settings.gradle.kts`

This file defines the project layout and where plugins/dependencies can be resolved from.

Current file:

```kotlin
pluginManagement {
    includeBuild("build-logic")

    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { mavenCentral() }
}

rootProject.name = "apps-workflow-manager"
include("apps-common", "access-manager", "liquidity-manager")
```

Line by line:

```kotlin
pluginManagement {
```

Configures where Gradle should look for plugins.

```kotlin
includeBuild("build-logic")
```

Tells Gradle: custom plugins can be found in the local `build-logic` folder.

This is why root and submodules can use:

```kotlin
id("apps.java-library")
```

```kotlin
repositories {
    gradlePluginPortal()
    mavenCentral()
}
```

Tells Gradle where external plugins can be downloaded from.

```kotlin
dependencyResolutionManagement {
```

Configures where normal dependencies are resolved from.

```kotlin
repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
```

Forces repositories to be declared centrally here instead of inside every module.

```kotlin
repositories { mavenCentral() }
```

Normal dependencies come from Maven Central.

```kotlin
rootProject.name = "apps-workflow-manager"
```

Sets the root project name.

```kotlin
include("apps-common", "access-manager", "liquidity-manager")
```

Registers the three submodules.

### Root `build.gradle.kts`

The root build file represents the runnable Spring Boot application.

Current file:

```kotlin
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
```

Line by line:

```kotlin
plugins {
    id("apps.spring-boot-application")
}
```

Applies our custom Spring Boot application setup from `build-logic`.

This gives the root project:

```text
Java setup
Spring Boot plugin
bootRun
bootJar
integrationTest
common test setup
```

```kotlin
dependencies {
```

Declares dependencies for the root application.

```kotlin
implementation(project(":apps-common"))
implementation(project(":access-manager"))
implementation(project(":liquidity-manager"))
```

The root app depends on internal modules.

```kotlin
implementation(libs.spring.boot.starter.web)
```

Adds Spring Web MVC and embedded web server dependencies.

```kotlin
implementation(libs.spring.boot.starter.actuator)
```

Adds Spring Boot Actuator endpoints.

```kotlin
implementation(libs.spring.boot.starter.validation)
```

Adds validation support.

```kotlin
implementation(libs.logstash.logback.encoder)
```

Adds structured JSON logging support.

```kotlin
testImplementation(libs.spring.boot.starter.test)
```

Adds Spring Boot testing dependencies.

### Module `build.gradle.kts` Files

Each module declares its own plugin and dependencies.

Example from `access-manager`:

```kotlin
plugins {
    id("apps.java-library")
}

dependencies {
    implementation(project(":apps-common"))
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
```

This means:

- `access-manager` is a Java library module.
- it depends on `apps-common`.
- it uses Spring Context, transactions, web abstractions, and validation.
- it has Spring Boot test support.

## Why Library Modules Do Not Use The Spring Boot Plugin

Submodules like `access-manager`, `liquidity-manager`, and `apps-common` use:

```kotlin
plugins {
    id("apps.java-library")
}
```

They do not use:

```kotlin
id("apps.spring-boot-application")
```

because they are not runnable applications.

They are library modules used by the root application.

A library module should:

```text
compile Java code
run its tests
produce a normal JAR
be consumed by another module
```

The Spring Boot application module should:

```text
have the application entry point
run with bootRun
package with bootJar
assemble all internal modules into one app
```

If `access-manager` used the Spring Boot plugin, Gradle would add app-specific behavior like `bootJar` and `bootRun` to a module that is not supposed to run by itself.

Rule:

```text
Use apps.java-library for reusable code modules.
Use apps.spring-boot-application for the runnable application module.
```

## Build Logic

`build-logic` contains reusable Gradle convention plugins.

Think of it as:

```text
build-logic = our shared Gradle build rules
```

It is similar in purpose to shared build configuration in a Maven parent POM, but Gradle modules apply it explicitly.

### `build-logic/settings.gradle.kts`

This is the settings file for the `build-logic` build itself.

Important part:

```kotlin
versionCatalogs {
    create("libs") {
        from(files("../gradle/libs.versions.toml"))
    }
}
```

This lets `build-logic` use the same `libs` version catalog as the main build.

### `build-logic/build.gradle.kts`

Current file:

```kotlin
plugins {
    `kotlin-dsl`
}

dependencies {
    implementation(libs.spring.boot.gradle.plugin)
}
```

Line by line:

```kotlin
plugins {
    `kotlin-dsl`
}
```

Means this folder contains Gradle plugins written with Kotlin DSL.

```kotlin
dependencies {
    implementation(libs.spring.boot.gradle.plugin)
}
```

Adds Spring Boot Gradle plugin classes to `build-logic`.

This is needed because our custom plugins use:

```kotlin
import org.springframework.boot.gradle.plugin.SpringBootPlugin
```

and:

```kotlin
SpringBootPlugin.BOM_COORDINATES
```

### `apps.java-common.gradle.kts`

This is the base plugin used by Java modules.

Current shape:

```kotlin
plugins {
    java
}
```

Applies Gradle's Java plugin.

```kotlin
group = providers.gradleProperty("appGroup").get()
version = providers.gradleProperty("appVersion").get()
```

Reads `appGroup` and `appVersion` from `gradle.properties`.

```kotlin
java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}
```

Uses Java 21 for compilation.

```kotlin
"implementation"(platform(SpringBootPlugin.BOM_COORDINATES))
"testImplementation"(platform(SpringBootPlugin.BOM_COORDINATES))
```

Imports Spring Boot's dependency management for production and test dependencies.

```kotlin
"testImplementation"("org.junit.jupiter:junit-jupiter")
"testImplementation"("org.assertj:assertj-core")
"testImplementation"("org.mockito:mockito-junit-jupiter")
```

Adds common test libraries.

```kotlin
"testRuntimeOnly"("org.junit.platform:junit-platform-launcher")
```

Adds the JUnit test launcher at test runtime.

```kotlin
plugins.withId("java-library") {
    dependencies {
        "api"(platform(SpringBootPlugin.BOM_COORDINATES))
    }
}
```

If the module is a Java library, also expose the Spring Boot BOM to its `api` configuration.

```kotlin
tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}
```

Makes all test tasks use JUnit Platform.

### `apps.java-library.gradle.kts`

Current file:

```kotlin
plugins {
    `java-library`
    id("apps.java-common")
}
```

This plugin combines:

```text
Gradle java-library behavior
our common Java setup
```

A module that applies `apps.java-library` gets:

```text
Java compilation
normal JAR packaging
api/implementation dependency separation
Java 21
Spring Boot BOM
JUnit setup
common test dependencies
```

### `apps.spring-boot-application.gradle.kts`

Current shape:

```kotlin
plugins {
    id("apps.java-common")
    id("org.springframework.boot")
}
```

This combines:

```text
our common Java setup
Spring Boot application behavior
```

Then it registers:

```kotlin
val integrationTest by registering(JvmTestSuite::class)
```

This creates a separate integration test suite.

```kotlin
implementation(project())
implementation(platform(SpringBootPlugin.BOM_COORDINATES))
implementation("org.springframework.boot:spring-boot-starter-test")
runtimeOnly("org.junit.platform:junit-platform-launcher")
```

These are dependencies for integration tests.

```kotlin
shouldRunAfter(tasks.named("test"))
```

Integration tests should run after normal unit tests.

```kotlin
tasks.named("check") {
    dependsOn(testing.suites.named("integrationTest"))
}
```

Makes `./gradlew build` run integration tests too, because `build` depends on `check`.

## Build Flow

When you run:

```bash
./gradlew build
```

Gradle roughly does this:

1. Reads `settings.gradle.kts`.
2. Finds `build-logic` through `includeBuild("build-logic")`.
3. Builds/loads custom plugins from `build-logic`.
4. Registers subprojects: `apps-common`, `access-manager`, `liquidity-manager`.
5. Reads root `build.gradle.kts`.
6. Applies `apps.spring-boot-application` to the root project.
7. Reads each submodule's `build.gradle.kts`.
8. Applies `apps.java-library` to library modules.
9. Resolves dependencies from Maven Central.
10. Runs the task graph for `build`.

## Maven Comparison

If you come from Maven:

```text
Maven parent POM shared plugin config
≈ Gradle build-logic convention plugins
```

```text
Maven dependencyManagement
≈ Gradle version catalog + Spring Boot BOM
```

```text
Maven module inherits parent automatically
≈ Gradle module explicitly applies a convention plugin
```

Gradle is more explicit. A module usually says which build rules it wants:

```kotlin
plugins {
    id("apps.java-library")
}
```

## Working With Multiple Modules

### Add A New Library Module

1. Create a folder:

```text
new-module
```

2. Add it to `settings.gradle.kts`:

```kotlin
include("new-module")
```

3. Create `new-module/build.gradle.kts`:

```kotlin
plugins {
    id("apps.java-library")
}

dependencies {
    implementation(project(":apps-common"))
}
```

4. Run:

```bash
./gradlew build
```

### Add A Dependency

1. Add an alias in `gradle/libs.versions.toml`.

Example:

```toml
[libraries]
xmlunit = { module = "org.xmlunit:xmlunit-core", version = "2.10.0" }
```

2. Use the alias in the module that needs it.

Example:

```kotlin
testImplementation(libs.xmlunit)
```

3. Run:

```bash
./gradlew build
```

### Choose The Right Dependency Scope

Use `implementation` by default:

```kotlin
implementation(libs.spring.context)
```

Use `api` only when consumers of your module need that dependency in their compile classpath:

```kotlin
api(libs.slf4j.api)
```

Use `compileOnly` when something is provided elsewhere:

```kotlin
compileOnly(libs.jakarta.servlet.api)
```

Use `testImplementation` for test libraries:

```kotlin
testImplementation(libs.spring.boot.starter.test)
```

## Best Practices

- Keep module `build.gradle.kts` files small.
- Put repeated build setup in `build-logic`.
- Put dependency aliases in `gradle/libs.versions.toml`.
- Do not apply the Spring Boot application plugin to library modules.
- Prefer `implementation` over `api`.
- Use `api` only when the dependency is part of the module's public API.
- Keep `apps-common` small and generic.
- Do not make every module depend on every other module.
- Run the narrowest useful test during development, then run `./gradlew build` before committing.

## What We Removed For Simplicity

This repo does not currently use:

- dependency lockfiles
- dependency verification metadata
- Gradle distribution checksum validation

Those features are useful later for stricter reproducible and secure builds, but they add maintenance overhead while the repo is still being shaped.

If we add them back later:

- lockfiles pin exact resolved dependency versions
- verification metadata pins artifact checksums
- wrapper checksum verifies the downloaded Gradle distribution

For now, dependency upgrades should be simple.

## Practical Rule

For normal development:

```bash
./gradlew build
```

If you add code to one module, run that module's test task:

```bash
./gradlew :liquidity-manager:test
```

If you change Gradle files, run the full build:

```bash
./gradlew clean build
```
