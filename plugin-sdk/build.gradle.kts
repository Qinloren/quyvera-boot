plugins {
    `java-library`
    `maven-publish`
}

group = providers.gradleProperty("quyveraPluginGroup").get()
version = providers.gradleProperty("quyveraPluginVersion").get()

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }

    withSourcesJar()
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])
            pom {
                name.set("Quyvera 插件SDK")
                description.set("Quyvera 插件开发API")
            }
        }
    }
}