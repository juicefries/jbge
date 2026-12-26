plugins {
    java
}

allprojects {
    group = "cn.jbge"
    version = "0.0.3"
    repositories {
        mavenCentral()
    }
}

subprojects {
    // Fill the ${version} placeholder in mod descriptions at build time, so the
    // version only has to be maintained once (in the root build script).
    tasks.withType<ProcessResources>().configureEach {
        val projectVersion = rootProject.version.toString()
        filesMatching("**/mod.json") {
            filter { line -> line.replace($$"${version}", projectVersion) }
        }
        filesMatching("**/mod_loader.json") {
            filter { line -> line.replace($$"${version}", projectVersion) }
        }
    }
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}
