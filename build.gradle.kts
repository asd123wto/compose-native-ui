import org.jetbrains.compose.compose
import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    kotlin("multiplatform")
    id("org.jetbrains.compose")
}

group = "xyz.labmem"
version = "1.0-SNAPSHOT"


repositories {
    google()
    mavenCentral()
    maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
}
//subprojects {
//    apply(plugin = "org.jetbrains.kotlin.jvm")
//    group = "xyz.labmem"
//    version = "1.0-SNAPSHOT"
//    val implementation by configurations
//    dependencies {
////        implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.6.3")
////        implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.6.2")
//        implementation("androidx.compose.material:material-icons-extended:1.2.1")
//    }
//}

kotlin {
    jvm {
        compilations.all {
            kotlinOptions.jvmTarget = "11"
        }
        withJava()
    }
    sourceSets {
        val jvmMain by getting {
            dependencies {
                implementation(compose.desktop.currentOs)
            }
        }
        val jvmTest by getting
    }
}

compose.desktop {
    application {
        mainClass = "xyz.labmme.demo.MainKt"
        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "composejb-ui Demo"
            packageVersion = "1.0.0"
        }
    }
}
