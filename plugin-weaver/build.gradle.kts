import org.gradle.jvm.tasks.Jar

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
    implementation("org.ow2.asm:asm:9.7.1")
    implementation("org.ow2.asm:asm-tree:9.7.1")
    implementation("org.ow2.asm:asm-analysis:9.7.1")
    implementation("org.ow2.asm:asm-util:9.7.1")
    implementation("org.ow2.asm:asm-commons:9.7.1")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

val agentJar = tasks.register<Jar>("agentJar") {
    archiveClassifier.set("agent")
    from(sourceSets.main.get().output) {
        include("com/zeeyeh/quyvera/plugin/weaver/agent/**")
    }
    manifest {
        attributes(
            mapOf(
                "Premain-Class" to "com.zeeyeh.quyvera.plugin.weaver.agent.WeaverAgent",
                "Can-Retransform-Classes" to "true"
            )
        )
    }
}

tasks.named("assemble") {
    dependsOn(agentJar)
}
