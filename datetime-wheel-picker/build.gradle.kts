//import com.google.devtools.ksp.gradle.KspTaskMetadata
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
  alias(libs.plugins.multiplatform)
  alias(libs.plugins.compose)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.android.kotlin.multiplatform.library)
  alias(libs.plugins.maven.publish)
  alias(libs.plugins.ksp)
}

kotlin {
  applyDefaultHierarchyTemplate()

  android {
    namespace = "dev.darkokoa.datetimewheelpicker"
    compileSdk {
      version = release(37) {
        minorApiLevel = 1
      }
    }
    minSdk = 21

    compilerOptions {
      jvmTarget.set(JvmTarget.JVM_17)
    }

    withHostTest {}
  }

  jvm {
    compilerOptions {
      jvmTarget.set(JvmTarget.JVM_17)
    }
  }

  js {
    browser()
    binaries.executable()
  }

  @OptIn(org.jetbrains.kotlin.gradle.ExperimentalWasmDsl::class)
  wasmJs {
    browser()
    binaries.executable()
  }

  listOf(
    iosArm64(),
    iosSimulatorArm64()
  ).forEach {
    it.binaries.framework {
      baseName = "ComposeApp"
      isStatic = true
    }
  }

  sourceSets {
    all {
      languageSettings {
        optIn("kotlin.time.ExperimentalTime")
      }
    }
    commonMain.dependencies {
      implementation(libs.compose.runtime)
      implementation(libs.compose.foundation)
      implementation(libs.compose.ui)
      implementation(libs.compose.material3)
      implementation(libs.kotlinx.datetime)

      implementation(libs.lyricist)
    }

    commonTest.dependencies {
      implementation(kotlin("test"))
    }

    androidMain.dependencies {
    }

    jvmMain.dependencies {
    }

    jvmTest.dependencies {
      implementation(libs.compose.ui.test)
      implementation(compose.desktop.currentOs)
    }

    jsMain.dependencies {
    }

    wasmJsMain.dependencies {
    }

    iosMain.dependencies {
    }

  }
}

dependencies {
  add("kspCommonMainMetadata", libs.lyricist.processor)
}

//kotlin.sourceSets.commonMain {
//  tasks.withType<KspTaskMetadata> { kotlin.srcDir(destinationDirectory) }
//}

// Add task dependencies after plugin configuration is complete
afterEvaluate {
  // Make all compilation tasks depend on KSP
  tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask<*>>().configureEach {
    if (name != "kspCommonMainKotlinMetadata") {
      dependsOn("kspCommonMainKotlinMetadata")
    }
  }

  // KSP >= 2.3.11 no longer skips the per-target KSP tasks (kspKotlinJvm, ...) when they have no
  // processors, and they see the generated commonMain directory as an input, so they must also
  // run after kspCommonMainKotlinMetadata.
  tasks.withType<com.google.devtools.ksp.gradle.KspAATask>().configureEach {
    if (name != "kspCommonMainKotlinMetadata") {
      dependsOn("kspCommonMainKotlinMetadata")
    }
  }

  // Make all tasks depend on KSP if their names contain specific patterns
  tasks.configureEach {
    if (name.contains("SourcesJar") || name == "sourcesJar") {
      dependsOn("kspCommonMainKotlinMetadata")
      logger.info("Added KSP dependency to task: $name")
    }
  }
}

kotlin.sourceSets.commonMain {
  kotlin.srcDir("build/generated/ksp/metadata/commonMain/kotlin")
}

ksp {
  arg("lyricist.internalVisibility", "true")
  arg("lyricist.packageName", "dev.darkokoa.datetimewheelpicker")
}

mavenPublishing {
  publishToMavenCentral(automaticRelease = true)
  signAllPublications()
}

// https://youtrack.jetbrains.com/issue/CMP-4906
tasks.withType<org.jetbrains.kotlin.gradle.targets.js.testing.KotlinJsTest> {
  enabled = false
}

tasks.withType<Test> {
  failOnNoDiscoveredTests.set(false)
}
