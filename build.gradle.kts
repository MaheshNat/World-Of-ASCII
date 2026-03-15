plugins {
    application
    java
    id("org.openjfx.javafxplugin") version "0.1.0"
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.google.code.gson:gson:2.13.2")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

sourceSets {
    named("main") {
        java.setSrcDirs(listOf("src"))
        resources.setSrcDirs(listOf("src"))
    }
}

tasks.processResources {
    exclude("**/*.java", "**/.DS_Store", "**/*.icloud")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

tasks.named<JavaExec>("run") {
    systemProperty(
        "worldofascii.debug",
        providers.systemProperty("worldofascii.debug")
            .orElse(providers.environmentVariable("WORLD_OF_ASCII_DEBUG"))
            .orElse("false")
            .get(),
    )
}

application {
    mainClass = "main.Main"
    applicationDefaultJvmArgs = listOf("--enable-native-access=javafx.graphics,javafx.media")
}

javafx {
    version = "25"
    modules("javafx.controls", "javafx.media")
}
