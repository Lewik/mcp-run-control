import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.intellij.platform.gradle.IntelliJPlatformType

plugins {
    kotlin("jvm") version "2.3.0"
    id("org.jetbrains.intellij.platform") version "2.10.5"
}

group = "dev.lewik"
version = "0.1.2"

val intellijPlatformVersion = providers.gradleProperty("intellijPlatformVersion").orElse("2026.1.2")
val localIdePath = providers.gradleProperty("localIdePath").orElse("/Applications/IntelliJ IDEA.app")

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

kotlin {
    jvmToolchain(21)
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_21)
    }
}

dependencies {
    intellijPlatform {
        val localIde = file(localIdePath.get())
        if (localIde.exists()) {
            local(localIde.absolutePath)
        } else {
            intellijIdeaUltimate(intellijPlatformVersion.get())
        }

        bundledPlugin("com.intellij.mcpServer")
        pluginVerifier()
        zipSigner()
    }
}

intellijPlatform {
    pluginConfiguration {
        id = "dev.lewik.mcp-run-control"
        name = "MCP Run Control"
        version = project.version.toString()
        description = """
            Adds MCP tools for stopping IDE run configurations.
            <p>
            This plugin is a temporary bridge for MCP clients that need to stop and restart long-running IDE run configurations until native support is available upstream.
            </p>
            <p>
            Tracks upstream request:
            <a href="https://youtrack.jetbrains.com/issue/IJPL-214387">IJPL-214387</a>.
            </p>
        """.trimIndent()
        changeNotes = """
            <ul>
                <li>Keep the MCP tool surface focused on listing and stopping run configurations.</li>
                <li>Add list_running_run_configurations.</li>
                <li>Add stop_run_configuration.</li>
            </ul>
        """.trimIndent()

        vendor {
            name = "Lewik"
        }

        ideaVersion {
            sinceBuild = "261"
        }
    }

    pluginVerification {
        ides {
            val localIde = file(localIdePath.get())
            if (localIde.exists()) {
                local(localIde.absolutePath)
            } else {
                ide(IntelliJPlatformType.IntellijIdeaUltimate, intellijPlatformVersion.get())
            }
        }
    }

    publishing {
        token = providers.gradleProperty("intellijPlatformPublishingToken")
            .orElse(providers.environmentVariable("JETBRAINS_MARKETPLACE_TOKEN"))
        channels = listOf("default")
    }

    signing {
        certificateChain = providers.environmentVariable("CERTIFICATE_CHAIN")
        privateKey = providers.environmentVariable("PRIVATE_KEY")
        password = providers.environmentVariable("PRIVATE_KEY_PASSWORD")
    }
}
