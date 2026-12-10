rootProject.name = "isent-java"

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        mavenCentral()
    }
}

include(":isent")
// The live smoke test: compiled and linted by `./gradlew build`, run with `./gradlew :smoke:run`. Not published.
include(":smoke")

// Spring Boot 4 needs Java 17, so the starter builds only when Gradle runs on 17 or later. The core SDK targets 11.
if (JavaVersion.current().isCompatibleWith(JavaVersion.VERSION_17)) {
    include(":isent-spring-boot-starter")
} else {
    logger.lifecycle("isent-spring-boot-starter skipped: it needs Java 17 or later (Gradle runs on ${JavaVersion.current()}).")
}
