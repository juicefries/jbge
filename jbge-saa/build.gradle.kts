plugins {
    id("java")
}

group = "cn.jbge"
description = "JBGE's standard material library provides some resources."

repositories {
    mavenCentral()
}

dependencies {
    implementation(project(":jbge-core"))
    implementation(project(":jbge-sml"))
    implementation("io.github.juicefries:fct-util:1.0.8")

    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}