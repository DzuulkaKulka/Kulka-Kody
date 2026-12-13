plugins {
    id("java-library")
    alias(libs.plugins.run.paper)
}

version = providers.fileContents(layout.projectDirectory.file("version.txt")).asText.get().trim()
require(version.toString().matches(Regex("""[0-9]{1,9}\.[0-9]{1,9}\.[0-9]{1,9}"""))) {
    "Expected X.Y.Z in version.txt"
}

repositories {
    maven("https://repo.extendedclip.com/releases/") {
        content { includeGroup("me.clip") }
    }
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly(libs.placeholder.api) { isTransitive = false }
    compileOnly(libs.paper.api)
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
}

tasks {
    withType<JavaCompile>().configureEach {
        options.release.set(21)
        options.encoding = "UTF-8"
    }

    runServer {
        minecraftVersion(libs.versions.minecraft.get())
        jvmArgs("-Xms2G", "-Xmx2G")
    }

    processResources {
        val props = mapOf("version" to version)
        inputs.properties(props)
        filesMatching("paper-plugin.yml") {
            expand(props)
        }
    }
}
