import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.androidKmpLibrary)
    alias(libs.plugins.jetbrainsCompose)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.dokka)
    alias(libs.plugins.vanniktechMavenPublish)
}

group = "xyz.labmem.compose"
version = "0.4.0"

fun nonBlankGradleProperty(name: String): Boolean =
    providers.gradleProperty(name).map { it.isNotBlank() }.orElse(false).get()

val hasMavenCentralCredentials = nonBlankGradleProperty("mavenCentralUsername") &&
    nonBlankGradleProperty("mavenCentralPassword")
val hasSigningCredentials = nonBlankGradleProperty("signingInMemoryKey") &&
    nonBlankGradleProperty("signingInMemoryKeyPassword")
val generatedAndroidLicenseResourcesDir = layout.buildDirectory.dir("generated/androidApacheLicenseResources")
val prepareAndroidApacheLicenseResources by tasks.registering(Sync::class) {
    from(rootProject.layout.projectDirectory.file("LICENSE")) {
        into("META-INF/licenses/xyz.labmem.compose/nativeui-debug")
        rename { "LICENSE-APACHE-2.0.txt" }
    }
    into(generatedAndroidLicenseResourcesDir)
}

kotlin {
    jvm("desktop")
    androidLibrary {
        namespace = "xyz.labmem.compose.nativeui.debug"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
        withHostTest {}
    }
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }
    jvmToolchain(21)

    sourceSets {
        val commonMain by getting {
            dependencies {
                api(projects.nativeui)
                api(compose.runtime)
                api(compose.foundation)
                api(compose.ui)
                implementation(libs.kotlinx.coroutines.core)
            }
        }
        val commonTest by getting {
            dependencies {
                implementation(libs.kotlin.test)
            }
        }
        val androidMain by getting {
            resources.srcDir(prepareAndroidApacheLicenseResources)
        }
        val desktopTest by getting {
            dependencies {
                implementation(libs.kotlin.test.junit)
            }
        }
    }
}

dokka {
    moduleName.set("NativeUI Debug")
    moduleVersion.set(project.version.toString())

    dokkaPublications.named("html") {
        outputDirectory.set(layout.buildDirectory.dir("dokka/html"))
        includes.from("src/dokka/module.md")
    }

    dokkaSourceSets.configureEach {
        includes.from("src/dokka/module.md")
        jdkVersion.set(21)
        reportUndocumented.set(false)
        skipDeprecated.set(false)
    }
}

mavenPublishing {
    coordinates(
        groupId = "xyz.labmem.compose",
        artifactId = "nativeui-debug",
        version = project.version.toString(),
    )

    publishToMavenCentral()

    if (hasSigningCredentials) {
        signAllPublications()
    }

    pom {
        name.set("NativeUI Debug Inspector")
        description.set("Optional NativeUI Inspector, bounds overlay, sampled composition statistics, and in-app DevTools for Compose Multiplatform.")
        inceptionYear.set("2026")
        url.set("https://gitee.com/notar_development_group/compose-desktop-ui")
        licenses {
            license {
                name.set("The Apache License, Version 2.0")
                url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                distribution.set("repo")
            }
        }
        developers {
            developer {
                id.set("ltty")
                name.set("ltty")
                url.set("https://gitee.com/notar_development_group")
            }
        }
        scm {
            url.set("https://gitee.com/notar_development_group/compose-desktop-ui")
            connection.set("scm:git:https://gitee.com/notar_development_group/compose-desktop-ui.git")
            developerConnection.set("scm:git:https://gitee.com/notar_development_group/compose-desktop-ui.git")
        }
    }
}

tasks.matching { task ->
    task.name.contains("MavenCentral", ignoreCase = false)
}.configureEach {
    doFirst {
        check(hasMavenCentralCredentials) {
            "Maven Central publishing requires mavenCentralUsername and mavenCentralPassword Gradle properties."
        }
        check(hasSigningCredentials) {
            "Maven Central publishing requires signingInMemoryKey and signingInMemoryKeyPassword Gradle properties."
        }
    }
}

tasks.matching { it.name == "bundleAndroidMainAar" }.configureEach {
    dependsOn(prepareAndroidApacheLicenseResources)
}
