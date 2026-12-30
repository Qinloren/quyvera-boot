plugins {
    `java-gradle-plugin`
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

repositories {
    mavenCentral()
    gradlePluginPortal()
}

dependencies {
    implementation(project(":plugin-package"))
    implementation(project(":plugin-sdk"))
    implementation("org.yaml:snakeyaml:2.4")
}

gradlePlugin {
    plugins {
        create("quyveraPlugin") {
            id = "com.zeeyeh.quyvera.plugin"
            implementationClass = "com.zeeyeh.quyvera.plugin.gradle.QuyveraGradlePlugin"
            displayName = "Quyvera 插件开发工具"
            description = "Quyvera 插件打包工具"
        }
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}
