import org.gradle.jvm.tasks.Jar

plugins {
    java
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
}

val projectGroup: String by project
val projectVersion: String by project
val projectDescription: String by project
val javaVersion: String by project
group = projectGroup
version = projectVersion
description = projectDescription

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(javaVersion.toInt())
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(project(":plugin-sdk"))
    implementation(project(":plugin-runtime"))

    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.mybatis.plus.spring.boot4.starter)
    implementation(libs.hutool.all)

    // Commons pool2
    implementation(libs.commons.pool2)

    // FastJson2
    implementation(libs.fastjson2)

    // Guava
    implementation(libs.guava)

    // Mapstruct Plus
    implementation(libs.mapstruct.plus)
    annotationProcessor(libs.mapstruct.plus.processor)
    implementation(libs.mybatis.plus.join)
    implementation(platform(libs.mybatis.plus.bom))
    implementation(libs.mybatis.plus.jsqlparser)

    // Security
    implementation(libs.spring.boot.starter.security)
    implementation(libs.spring.boot.starter.security.oauth2.resource.server)

    // Redis
    implementation(libs.spring.boot.starter.data.redis)

    // Validation
    implementation(libs.spring.boot.starter.validation)
    implementation("org.springframework.boot:spring-boot-starter-mail")

    // PostgreSQL
    implementation(libs.postgresql)

    // Lombok
    compileOnly(libs.lombok)
    annotationProcessor(libs.lombok)

    // Test
    testImplementation(libs.spring.boot.starter.webmvc.test)
    testImplementation(libs.spring.security.test)
    testCompileOnly(libs.lombok)
    testRuntimeOnly(libs.junit.platform.launcher)
    testAnnotationProcessor(libs.lombok)
}

tasks.withType<Test> {
    useJUnitPlatform()
}

evaluationDependsOn(":plugin-weaver")
val weaverAgentJar = project(":plugin-weaver").tasks.named<Jar>("agentJar")

tasks.named<JavaExec>("bootRun") {
    dependsOn(weaverAgentJar)

    doFirst {
        val agentFile = weaverAgentJar.get().archiveFile.get().asFile
        jvmArgs("-javaagent:${agentFile.absolutePath}")
    }
}