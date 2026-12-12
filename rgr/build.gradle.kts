plugins {
    kotlin("jvm") version "2.4.21"
}

group = "io.allitov"
version = "1.0"

dependencies {
    testImplementation(kotlin("test"))
    testImplementation(libs.assertj)
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testImplementation(libs.mockito)

    testRuntimeOnly(libs.junit.launcher)
}

kotlin {
    jvmToolchain(25)
}

tasks.test {
    useJUnitPlatform()
}