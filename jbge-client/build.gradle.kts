plugins {
    id("java")
}

group = "cn.jbge"
version = "0.0.1"

repositories {
    mavenCentral()
}

dependencies {
    implementation(project(":jbge-core"))
    implementation(project(":jbge-server"))
    implementation("io.github.juicefries:fct-util:1.0.8")
    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}