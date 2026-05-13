# Gradle Introduction

This project uses Gradle as the build tool. Gradle compiles the Java code, runs tests, packages the Spring Boot application, manages dependencies, and helps make builds repeatable across developer machines and CI.

You normally do not need to install Gradle manually. Use the wrapper script that is committed with the project.

## Common Commands

Run these commands from the project root.

```bash
./gradlew build
```

Compiles all modules, runs unit tests and integration tests, and builds the application JAR.

```bash
./gradlew clean build
```

Deletes previous build outputs and runs a fresh build.

```bash
./gradlew test
```

Runs root project unit tests. In this project most module tests are under subprojects, so `build` is usually more useful.

```bash
./gradlew :access-manager:test
```

Runs tests for one module only.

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

Shows the dependency tree. You can scope it to a module:

```bash
./gradlew :access-manager:dependencies --configuration compileClasspath
```

## Project Structure

This is a multi-module Gradle project:

```text
apps-workflow-manager
├── apps-common
├── access-manager
├── liquidity-manager
└── build-logic
```

The root project is the runnable Spring Boot application. The business modules are Java library modules.

## Gradle Files In This Project

### `gradlew` and `gradlew.bat`

These are the Gradle wrapper scripts.

- `gradlew` is for macOS/Linux.
- `gradlew.bat` is for Windows.

Always use `./gradlew` instead of a locally installed `gradle` command. This guarantees everyone uses the same Gradle version.

### `gradle/wrapper/gradle-wrapper.properties`

Defines the Gradle version used by the wrapper.

Important fields:

```properties
distributionUrl=https\://services.gradle.org/distributions/gradle-9.5.1-bin.zip
distributionSha256Sum=...
```

`distributionUrl` tells Gradle which Gradle distribution to download.

`distributionSha256Sum` verifies that the downloaded Gradle ZIP is exactly the expected file. This protects the project from corrupted or tampered Gradle distributions.

### `settings.gradle.kts`

Defines the Gradle project layout.

It includes:

- plugin repositories
- central dependency repositories
- included build logic
- project name
- module list

Example:

```kotlin
include("apps-common", "access-manager", "liquidity-manager")
```

This is where Gradle learns that the project has these modules.

### `build.gradle.kts`

This is the root project build file.

In this project, the root build file represents the runnable Spring Boot application. It declares:

- the Spring Boot application convention plugin
- dependencies on business modules
- root application dependencies such as web, actuator, validation, and logging

The root project is where `bootJar` and `bootRun` come from.

### `access-manager/build.gradle.kts`

Build file for the `access-manager` module.

This module handles core banking payment instruction ingress, such as `pacs.008` and `pacs.009`.

It applies the Java library convention and declares only dependencies needed by this module.

### `liquidity-manager/build.gradle.kts`

Build file for the `liquidity-manager` module.

This module owns liquidity-related domain and application logic.

It is also a Java library module.

### `apps-common/build.gradle.kts`

Build file for shared common code.

Examples:

- correlation ID handling
- domain event publisher abstraction
- common error response
- money value object

Common code should stay small and generic. Avoid turning `apps-common` into a dumping ground.

### `gradle/libs.versions.toml`

This is the version catalog.

It centralizes dependency and plugin coordinates. Instead of repeating dependency strings everywhere, build files can reference aliases such as:

```kotlin
implementation(libs.spring.context)
testImplementation(libs.spring.boot.starter.test)
```

Benefits:

- one place to review dependencies
- easier upgrades
- less typo risk
- better IDE support

### `gradle.properties`

Defines project-wide Gradle properties.

Current examples:

```properties
org.gradle.caching=true
org.gradle.configuration-cache=true
org.gradle.parallel=true
```

These improve build speed by enabling:

- build cache
- configuration cache
- parallel project execution

It also defines project identity:

```properties
appGroup=com.company.apps
appVersion=0.1.0-SNAPSHOT
```

### `build-logic`

This folder contains custom Gradle convention plugins.

Instead of copying the same Java/toolchain/test setup into every module, we define reusable build rules here.

Important files:

```text
build-logic/build.gradle.kts
build-logic/settings.gradle.kts
build-logic/src/main/kotlin/apps.java-common.gradle.kts
build-logic/src/main/kotlin/apps.java-library.gradle.kts
build-logic/src/main/kotlin/apps.spring-boot-application.gradle.kts
```

The convention plugins define things like:

- Java 21 toolchain
- dependency locking
- Spring Boot BOM usage
- JUnit Platform setup
- common test dependencies
- integration test suite

This is a modern Gradle pattern for enterprise projects because it keeps module build files small and consistent.

### `gradle.lockfile`

Dependency lockfiles pin the exact dependency versions resolved by Gradle.

This project has lockfiles at:

```text
gradle.lockfile
access-manager/gradle.lockfile
apps-common/gradle.lockfile
liquidity-manager/gradle.lockfile
build-logic/gradle.lockfile
```

Why this matters:

- builds are more repeatable
- CI and local machines resolve the same versions
- dependency upgrades become explicit changes

When dependencies intentionally change, update locks with:

```bash
./gradlew build --write-locks
```

### `gradle/verification-metadata.xml`

This file stores checksums for downloaded dependencies.

Gradle uses it to verify that dependency artifacts have not changed unexpectedly.

This is a supply-chain security feature. It is especially important for financial systems because dependencies are part of the trusted runtime.

The file can contain checksums for different artifact types:

- binary JARs, used to compile and run the application
- POM/module metadata, used by Gradle to understand dependencies
- source JARs, often downloaded by IntelliJ for code navigation
- Gradle distribution artifacts, used by Gradle tooling

When adding or upgrading dependencies, update verification metadata with:

```bash
./gradlew --write-verification-metadata sha256 build
```

Review the generated changes before committing.

Important: IntelliJ may resolve extra `*-sources.jar` files during Gradle reload. A command-line build may not resolve those files. If IntelliJ reports missing checksums for source JARs, add those checksums to this file and commit the update.

## Important Concepts

### Wrapper

The Gradle wrapper lets the project control its Gradle version.

Use:

```bash
./gradlew build
```

Avoid:

```bash
gradle build
```

The second command uses whatever Gradle version is installed on your machine, which can create inconsistent behavior.

### Tasks

A Gradle task is a unit of work.

Examples:

- `compileJava`
- `test`
- `integrationTest`
- `bootRun`
- `bootJar`
- `build`

Tasks can depend on other tasks. For example, `build` depends on compilation and tests.

### Projects and Modules

Gradle calls each module a project.

Examples:

- root project: `apps-workflow-manager`
- subproject: `:access-manager`
- subproject: `:apps-common`
- subproject: `:liquidity-manager`

To run a task for a specific module:

```bash
./gradlew :liquidity-manager:test
```

### Configurations

A configuration is a dependency bucket.

Common examples:

- `implementation`: needed to compile and run production code
- `api`: exposed to consumers of a library module
- `compileOnly`: needed only during compilation
- `testImplementation`: needed for tests
- `testRuntimeOnly`: needed only when tests run

Prefer the narrowest configuration that works.

### Spring Boot BOM

BOM means Bill of Materials.

The Spring Boot BOM manages compatible versions for Spring and related dependencies. This allows us to declare many dependencies without hardcoding versions.

Example:

```kotlin
implementation(libs.spring.context)
```

The version is supplied by the Spring Boot BOM.

### Convention Plugins

Convention plugins are reusable Gradle build rules.

Instead of this in every module:

```kotlin
java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}
```

We apply:

```kotlin
plugins {
    id("apps.java-library")
}
```

That keeps module build files short and consistent.

## How To Add A Dependency

1. Add it to `gradle/libs.versions.toml`.

Example:

```toml
[libraries]
xmlunit = { module = "org.xmlunit:xmlunit-core", version = "2.10.0" }
```

2. Use it in the module build file.

Example:

```kotlin
testImplementation(libs.xmlunit)
```

3. Update lockfiles and verification metadata.

```bash
./gradlew build --write-locks
./gradlew --write-verification-metadata sha256 build
```

4. Reload Gradle in IntelliJ.

IntelliJ may download source JARs for IDE navigation. If dependency verification fails with missing checksums for `*-sources.jar`, update `gradle/verification-metadata.xml` with those source artifact checksums too.

5. Run final verification.

```bash
./gradlew clean build --warning-mode all
```

6. Review and commit all build metadata changes.

Usually this means:

```text
gradle/libs.versions.toml
gradle.lockfile
*/gradle.lockfile
build-logic/gradle.lockfile
gradle/verification-metadata.xml
```

Do not commit these files blindly. Check that the changed dependencies are expected.

## Dependency Verification And Checksums

Dependency verification is Gradle's way of saying:

```text
Only use this artifact if its checksum matches what we have approved.
```

This protects the build from accidental or malicious artifact changes.

### Missing Checksum

Example:

```text
Dependency verification failed
Checksums are missing from verification metadata
```

Meaning:

- Gradle downloaded an artifact.
- The artifact is not listed in `gradle/verification-metadata.xml`.
- Gradle does not know whether the artifact is trusted yet.

This is common after:

- adding a new dependency
- upgrading a dependency
- upgrading Gradle or Kotlin
- reloading Gradle in IntelliJ
- IntelliJ downloading `*-sources.jar` files for source navigation

What to do:

1. Confirm the error says missing checksum, not checksum mismatch.
2. Confirm the artifact is expected.
3. Add the checksum to `gradle/verification-metadata.xml`.
4. Run `./gradlew build --warning-mode all`.
5. Reload Gradle in IntelliJ.
6. Commit the metadata update.

### Checksum Mismatch

Example:

```text
Dependency verification failed
actual checksum did not match expected checksum
```

Meaning:

- The artifact is already listed in `gradle/verification-metadata.xml`.
- The downloaded file does not match the approved checksum.

Treat this as suspicious.

Do not simply overwrite the checksum. First check:

- did the dependency version change intentionally?
- is the artifact from the expected repository?
- did someone modify `verification-metadata.xml` incorrectly?
- is the local Gradle cache corrupted?
- is there a supply-chain issue?

For a checksum mismatch, it can be reasonable to clear the local Gradle cache for that artifact and download it again. For a missing checksum, cache cleaning usually does not help.

### IntelliJ Source JAR Issue

IntelliJ Gradle reload does more than `./gradlew build`.

The IDE resolves extra artifacts so it can provide:

- source code navigation
- Gradle Kotlin DSL completion
- build script highlighting
- build-logic source assistance

Those artifacts often look like:

```text
kotlin-stdlib-2.3.20-sources.jar
spring-core-7.0.7-sources.jar
gradle-kotlin-dsl-plugins-6.5.7-sources.jar
```

They are not runtime dependencies of the application. They are source attachments for IDE tooling. Gradle still verifies them because dependency verification applies to every resolved artifact.

If the source JAR is expected and the error says missing checksum, add it to `gradle/verification-metadata.xml`.

### How To Add Missing Verification Metadata

First try Gradle's metadata writer:

```bash
./gradlew --write-verification-metadata sha256 build
```

If the missing artifact is only resolved by IntelliJ, this command may not see it. In that case:

1. Open the generated dependency verification report.
2. Find the missing artifact path.
3. Calculate its checksum.
4. Add it to `gradle/verification-metadata.xml`.

Example checksum command:

```bash
openssl dgst -sha256 /path/to/artifact-sources.jar
```

The XML entry should be under the matching component:

```xml
<component group="org.example" name="example-lib" version="1.2.3">
   <artifact name="example-lib-1.2.3-sources.jar">
      <sha256 value="..." origin="Generated from IntelliJ source artifact resolution"/>
   </artifact>
</component>
```

After editing:

```bash
./gradlew help --configuration-cache
./gradlew build --warning-mode all
```

Then reload Gradle in IntelliJ again.

## How To Upgrade Gradle

Use the wrapper task.

```bash
./gradlew wrapper \
  --gradle-version 9.5.1 \
  --distribution-type bin \
  --gradle-distribution-sha256-sum <official-sha256>
```

Get the checksum from the official Gradle distribution checksum file.

After upgrading:

```bash
./gradlew --version
./gradlew clean build --warning-mode all
```

Commit the wrapper files together:

```text
gradlew
gradlew.bat
gradle/wrapper/gradle-wrapper.jar
gradle/wrapper/gradle-wrapper.properties
```

## Best Practices

- Always use `./gradlew`, not local `gradle`.
- Keep repositories centralized in `settings.gradle.kts`.
- Do not add repositories inside module build files.
- Keep module build files small.
- Put shared build rules in `build-logic`.
- Use `libs.versions.toml` for dependencies.
- Use dependency locking for repeatable builds.
- Use dependency verification for supply-chain safety.
- Understand the difference between missing checksum and checksum mismatch.
- Do not clean Gradle cache for missing checksum errors; update metadata instead.
- Prefer narrow dependencies in library modules.
- Keep Spring Boot starters mostly in the runnable application module.
- Run `./gradlew clean build --warning-mode all` before opening a PR.
- Review generated lockfile and verification metadata changes carefully.
- Do not update many dependencies casually in the same change as business code.
- For enterprise systems, treat build changes as production-impacting changes.

## Troubleshooting

### Dependency cannot be resolved

Try:

```bash
./gradlew dependencies
```

Check:

- is the dependency in `libs.versions.toml`?
- is it used in the correct module?
- is the version managed by Spring Boot BOM or explicitly declared?
- do lockfiles need updating?

### Build fails after dependency change

Update locks and verification metadata:

```bash
./gradlew build --write-locks
./gradlew --write-verification-metadata sha256 build
```

Then run:

```bash
./gradlew clean build
```

### Dependency verification fails in IntelliJ

Read the error carefully.

If it says:

```text
Checksums are missing from verification metadata
```

then the artifact is not approved yet. This often happens for IntelliJ source JARs.

What to do:

1. Open the dependency verification report shown by IntelliJ.
2. Check whether the missing artifacts are expected.
3. Add their checksums to `gradle/verification-metadata.xml`.
4. Run:

```bash
./gradlew help --configuration-cache
./gradlew build --warning-mode all
```

5. Reload Gradle in IntelliJ.

If it says:

```text
checksum did not match
```

stop and investigate. That means Gradle found an artifact with a checksum different from the one already approved.

### Should I clean the Gradle cache?

Usually no.

Do not clean cache for:

- missing checksum
- new dependency
- IntelliJ source JAR missing from metadata

Cleaning cache can help only when:

- checksum mismatch suggests a corrupted local cached file
- a download was interrupted
- Gradle explicitly reports cache corruption

For normal missing-checksum errors, cleaning cache will download the same artifact again and fail again.

### IntelliJ does not see new dependencies

Reload Gradle:

- open the Gradle tool window
- click Reload All Gradle Projects

Or run:

```bash
./gradlew clean build
```

Then reload the project in IntelliJ.
