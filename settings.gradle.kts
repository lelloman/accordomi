pluginManagement {
    // Paravoid's plugins are commit builds on Fucina; the version is libs.versions.toml's
    // "paravoid", applied in the root build.gradle.kts. The token file keeps its historical
    // name: it is the workstation's read credential for Fucina's package registry.
    repositories {
        exclusiveContent {
            forRepository {
                maven {
                    name = "Fucina"
                    url = uri("https://fucina.homelab/api/packages/lelloman/maven")
                    credentials {
                        username = "lelloman"
                        password = providers.environmentVariable("FUCINA_MAVEN_TOKEN").orNull?.takeIf { it.isNotBlank() }
                            ?: providers.environmentVariable("FUCINA_MAVEN_TOKEN_FILE").orNull
                                ?.let { file(it).takeIf { f -> f.isFile }?.readText()?.trim() }
                            ?: file(System.getProperty("user.home") + "/.config/fucina/lellodesign-maven-consume.token")
                                .takeIf { it.isFile }?.readText()?.trim()
                    }
                }
            }
            filter { includeGroupByRegex("com\\.lelloman\\.paravoid(\\..*)?") }
        }
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // Paravoid's API and runtime libraries, with the same credentials as the plugins above.
        exclusiveContent {
            forRepository {
                maven {
                    name = "Fucina"
                    url = uri("https://fucina.homelab/api/packages/lelloman/maven")
                    credentials {
                        username = "lelloman"
                        password = providers.environmentVariable("FUCINA_MAVEN_TOKEN").orNull?.takeIf { it.isNotBlank() }
                            ?: providers.environmentVariable("FUCINA_MAVEN_TOKEN_FILE").orNull
                                ?.let { file(it).takeIf { f -> f.isFile }?.readText()?.trim() }
                            ?: file(System.getProperty("user.home") + "/.config/fucina/lellodesign-maven-consume.token")
                                .takeIf { it.isFile }?.readText()?.trim()
                    }
                }
            }
            filter { includeGroup("com.lelloman.paravoid") }
        }
    }
}

rootProject.name = "Accordomi"
include(":app")
