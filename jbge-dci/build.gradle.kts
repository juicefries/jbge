plugins {
    java
    application
}

group = "cn.jbge"
version = "0.0.1"
description = "The desktop implementation of JBGE's client."

repositories {
    mavenCentral()
}

dependencies {

    implementation(project(":jbge-core"))
    implementation(project(":jbge-server"))
    implementation(project(":jbge-client"))

    implementation("io.github.juicefries:fct-util:1.0.8") // 工具和第三方依赖
    implementation("io.github.juicefries:fct-lwjgl:1.0.7.1") // LWJGL GLFW OpenGL stb

    implementation("com.google.code.gson:gson:2.11.0") // 模组描述文件与索引的 JSON 解析

    implementation("org.apache.logging.log4j:log4j-core:2.26.1")
    implementation("org.apache.logging.log4j:log4j-jul:2.26.1")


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
    mainClass.set("cn.jbge.client.DesktopClientEntrance")

    applicationDefaultJvmArgs = listOf(
        "--enable-native-access=ALL-UNNAMED",
        "--add-exports=java.base/jdk.internal.misc=ALL-UNNAMED",
        "--sun-misc-unsafe-memory-access=allow",
        "-ea",
        "-DJBGE.library.out.level=INFO",
        "-DJBGE.dev.summarize=.run",
        "-DJBGE.dev=true"
    )
}