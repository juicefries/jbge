plugins {
    java
    `java-library`
}

group = "cn.jbge"

repositories {
    mavenCentral()
}

dependencies {
    api("io.github.juicefries:fct-util:1.0.9")
    api("com.google.code.gson:gson:2.11.0") // 模组描述文件与索引的 JSON 解析
    testImplementation(platform("org.junit:junit-bom:6.0.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}
