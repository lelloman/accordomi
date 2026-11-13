pluginManagement {
    // PARAVOID_SOURCE_DIRECTORY uses a Paravoid source tree as it is. Otherwise the revision
    // pinned in paravoid.rev is extracted from the sibling paravoid-android repository, whatever
    // that checkout has checked out.
    val paravoidDirectory = providers.environmentVariable("PARAVOID_SOURCE_DIRECTORY").orNull
        ?: providers.exec { commandLine(file("scripts/prepare-paravoid-source.sh").absolutePath) }
            .standardOutput.asText.get().trim()
    includeBuild("$paravoidDirectory/paravoid-gradle-plugin")
    includeBuild("$paravoidDirectory/paravoid-hilt")
    repositories {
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
        exclusiveContent {
            forRepository {
                maven {
                    name = "Fucina"
                    url = uri("https://fucina.homelab/api/packages/lelloman/maven")
                    credentials {
                        username = "lelloman"
                        password = providers.environmentVariable("FUCINA_MAVEN_TOKEN").orNull
                            ?: providers.environmentVariable("FUCINA_MAVEN_TOKEN_FILE").orNull
                                ?.let { file(it).takeIf { f -> f.isFile }?.readText()?.trim() }
                            ?: file(System.getProperty("user.home") + "/.config/fucina/lellodesign-maven-consume.token")
                                .takeIf { it.isFile }?.readText()?.trim()
                    }
                }
            }
            filter { includeModule("com.lelloman", "lellodesign-compose") }
        }
    }
}

rootProject.name = "Accordomi"
include(":app")
include(":paravoid-api", ":paravoid-contract", ":paravoid-runtime", ":paravoid-recovery-api")
// Prepared by scripts/prepare-paravoid-source.sh while evaluating pluginManagement above.
val paravoidDirectory = file(providers.environmentVariable("PARAVOID_SOURCE_DIRECTORY").orNull
    ?: ".paravoid-source/" + file("paravoid.rev").readText().trim())
// Older installed shells predate the standalone update API.
if (paravoidDirectory.resolve("paravoid-update-api").isDirectory) {
    include(":paravoid-update-api")
    project(":paravoid-update-api").projectDir = paravoidDirectory.resolve("paravoid-update-api")
}
if (paravoidDirectory.resolve("paravoid-update-ipc").isDirectory) {
    include(":paravoid-update-ipc")
    project(":paravoid-update-ipc").projectDir = paravoidDirectory.resolve("paravoid-update-ipc")
}
project(":paravoid-api").projectDir = paravoidDirectory.resolve("paravoid-api")
project(":paravoid-contract").projectDir = paravoidDirectory.resolve("paravoid-contract")
project(":paravoid-runtime").projectDir = paravoidDirectory.resolve("paravoid-runtime")

project(":paravoid-recovery-api").projectDir = paravoidDirectory.resolve("paravoid-recovery-api")
