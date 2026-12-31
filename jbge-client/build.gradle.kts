plugins {
    java
    application
    `java-library`
}

group = "cn.jbge"

repositories {
    mavenCentral()
}

dependencies {

    api(project(":jbge-core"))
    api(project(":jbge-server"))
    api("io.github.juicefries:fct-lwjgl:1.0.8") // LWJGL GLFW OpenGL stb
    api("org.apache.logging.log4j:log4j-core:2.26.1")
    api("org.apache.logging.log4j:log4j-jul:2.26.1")

    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

tasks.named<JavaExec>("run") {
    workingDir = rootProject.projectDir
}

application {
    applicationName = "jbge"
    mainClass.set("cn.jbge.client.launcher.ClientEntrance")

    applicationDefaultJvmArgs = listOf(
        "--enable-native-access=ALL-UNNAMED",
        "--add-exports=java.base/jdk.internal.misc=ALL-UNNAMED",
        "--sun-misc-unsafe-memory-access=allow",
        "-ea",
        "-DJBGE.log.level=DEBUG",
        "-DJBGE.library.out.level=INFO",
        "-DJBGE.dev.summarize=.run",
        "-DJBGE.dev=true"
    )
}