plugins {
    kotlin("jvm") version "2.2.20"
    kotlin("plugin.serialization") version "2.2.20"
    application
}

kotlin {
    jvmToolchain(17)
}

application {
    mainClass = "MainKt"
}

dependencies {
    implementation("io.ktor:ktor-server-core:3.3.0")
    implementation("io.ktor:ktor-server-cio:3.3.0")
    implementation("io.ktor:ktor-server-call-logging:3.3.0")
    implementation("io.ktor:ktor-server-content-negotiation:3.3.0")
    implementation("io.ktor:ktor-serialization-kotlinx-json:3.3.0")
    implementation("software.amazon.awssdk:bedrockruntime:2.33.9")
    runtimeOnly("org.slf4j:slf4j-simple:2.0.9")
}

// note that the description & group make it show up in the gradle tasks so that the Heroku Buildpack works
tasks.register("stage") {
    description = "Prepare the application for deployment"
    group = "deployment"
    dependsOn("installDist")
}
