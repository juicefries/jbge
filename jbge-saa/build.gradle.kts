plugins {
    java
    `java-library`
}

group = "cn.jbge"
description = "JBGE's standard material library provides some resources."

repositories {
    mavenCentral()
}

dependencies {
    implementation(project(":jbge-core"))
    api(project(":jbge-sml"))

    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}