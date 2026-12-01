plugins {
    id("io.github.ben-manes.versions") version "0.67.0"

    kotlin("jvm") version "2.4.21"
    application
}

group = "me.nicolas.adventofcode"
version = "1.0-SNAPSHOT"

kotlin {
    jvmToolchain(25)
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("tools.aqua:z3-turnkey:5.3.3") // use Z3 to solve 2023 day 24 part two and 2025 day 10 part two
    implementation("org.ojalgo:ojalgo:58.0.0") // use Ojalgo to solve 2025 day 10 part two
    implementation("net.sf.jung:jung-algorithms:2.1.1") // use JUNG to solve 2023 day 25
    implementation("net.sf.jung:jung-graph-impl:2.1.1")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0") // to solve 2015 day 12
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0") // use coroutines for parallel processing

    testImplementation(kotlin("test-junit5"))
    testImplementation("org.assertj:assertj-core:3.27.7")
}

tasks.withType<Test>().configureEach {
    maxParallelForks = (Runtime.getRuntime().availableProcessors() / 2).coerceAtLeast(1)
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        showStandardStreams = true
        events("passed", "skipped", "failed")
    }
}
