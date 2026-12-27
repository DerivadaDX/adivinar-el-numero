buildscript {
    dependencies {
        classpath(libs.kotlin.gradle.plugin)
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
}

val ktlint = configurations.create("ktlint")

dependencies {
    ktlint(libs.ktlint.cli) {
        attributes {
            attribute(Bundling.BUNDLING_ATTRIBUTE, objects.named(Bundling.SHADOWED))
        }
    }
}

val ktlintArgs = listOf("--relative", "**/*.kt", "**/*.kts", "!**/build/**")

tasks.register<JavaExec>("ktlintCheck") {
    group = "verification"
    description = "Verifica el formato del código Kotlin."
    classpath = ktlint
    mainClass = "io.github.ktlint.core.Main"
    args(ktlintArgs)
}

tasks.register<JavaExec>("ktlintFormat") {
    group = "formatting"
    description = "Corrige el formato del código Kotlin."
    classpath = ktlint
    mainClass = "io.github.ktlint.core.Main"
    args("--format")
    args(ktlintArgs)
}
