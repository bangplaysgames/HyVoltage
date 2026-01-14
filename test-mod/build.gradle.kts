plugins {
    id("java-library")
    id("com.gradleup.shadow") version "9.3.1"
}

group = "games.bangplays"
version = "1.0.0"

repositories {
    mavenLocal()
    mavenCentral()
}

dependencies {
    // Hytale Server API (compileOnly - provided by server at runtime)
    compileOnly(files("../ServerJarExtract"))

    // HyVoltage dependency (compileOnly - provided by HyVoltage plugin at runtime)
    compileOnly(project(":"))

    // Common dependencies (will be bundled in JAR)
    implementation("com.google.code.gson:gson:2.10.1")
    implementation("org.jetbrains:annotations:24.1.0")
}

tasks {
    compileJava {
        options.encoding = Charsets.UTF_8.name()
        options.release = 25
    }

    processResources {
        filteringCharset = Charsets.UTF_8.name()

        val props = mapOf(
            "group" to project.group,
            "version" to project.version,
            "description" to "Test mod for HyVoltage"
        )
        inputs.properties(props)

        filesMatching("manifest.json") {
            expand(props)
        }
    }

    shadowJar {
        archiveBaseName.set("TestMod")
        archiveClassifier.set("")

        // Relocate Gson to avoid conflicts
        relocate("com.google.gson", "games.bangplays.test.libs.gson")

        minimize()
    }

    build {
        dependsOn(shadowJar)
    }
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}
