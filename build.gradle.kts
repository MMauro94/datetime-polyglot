plugins {
    id("dev.mmauro.gitver")
    id("org.jetbrains.dokka")
    id("dev.mmauro.dokka-versioning-gitver") version "0.1.0"
}

group = "dev.mmauro.datetime-polyglot"
version = gitver.currentVersion.get()

dokka {
    dokkaPublications.html {
        failOnWarning = true
        moduleName = "datetime-polyglot"
    }
}

dependencies {
    dokkaHtmlPlugin(libs.dokka.versioning)
    dokka(project(":datetime-polyglot"))
    dokka(project(":core"))
    dokka(project(":compose"))
}
