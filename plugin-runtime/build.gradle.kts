plugins {
    `java-library`
}

group = rootProject.group
version = rootProject.version

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
    withSourcesJar()
}

repositories {
    mavenCentral()
}

dependencies {
    api(project(":plugin-sdk"))
    implementation(project(":plugin-weaver"))
    implementation(project(":plugin-package"))
    implementation("org.yaml:snakeyaml:2.4")
    implementation(libs.fastjson2)
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}
