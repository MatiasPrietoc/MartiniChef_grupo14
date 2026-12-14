import java.util.Properties
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    jacoco
}

val propiedadesFirma = Properties()
val archivoFirma = rootProject.file("keystore.properties")

if (archivoFirma.exists()) {
    archivoFirma.inputStream().use {
        propiedadesFirma.load(it)
    }
}

android {
    namespace = "com.example.martinichef_grupo14"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.martinichef_grupo14"
        minSdk = 24
        targetSdk = 37
        versionCode = 2
        versionName = "2.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("entrega") {
            if (archivoFirma.exists()) {
                storeFile = rootProject.file(
                    propiedadesFirma.getProperty("storeFile")
                )
                storePassword = propiedadesFirma.getProperty("storePassword")
                keyAlias = propiedadesFirma.getProperty("keyAlias")
                keyPassword = propiedadesFirma.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            enableUnitTestCoverage = false
        }

        release {
            signingConfig = signingConfigs.getByName("entrega")

            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation("androidx.compose.material3:material3-window-size-class:1.2.1")
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.0")
    implementation("androidx.compose.material:material-icons-extended:1.6.8")
    implementation("androidx.datastore:datastore-preferences:1.1.0")
    implementation("io.coil-kt:coil-compose:2.6.0")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    //dependencias junit debajo 6 dependencias nuevas para simula rpreubas de repsuesta api
    testImplementation(libs.junit)
    testImplementation("io.kotest:kotest-runner-junit5:5.8.0")
    testImplementation("io.kotest:kotest-assertions-core:5.8.0")
    testImplementation("io.mockk:mockk:1.13.10")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
    testImplementation("org.robolectric:robolectric:4.18.1") //roboelectric permite ejecutar codigo que utiliza clase android sin abrir el emulador
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.10.0")
    testRuntimeOnly("org.junit.vintage:junit-vintage-engine:5.10.0")
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
//para usar junit platform pruebas de kotest
jacoco {
    toolVersion = "0.8.14"
}

tasks.withType<org.gradle.api.tasks.testing.Test>().configureEach {
    useJUnitPlatform()

    extensions.configure<
            org.gradle.testing.jacoco.plugins.JacocoTaskExtension
            > {
        isIncludeNoLocationClasses = true
        excludes = listOf("jdk.internal.*")
    }
}

tasks.register<org.gradle.testing.jacoco.tasks.JacocoReport>(
    "informeCobertura"
) {
    dependsOn("testDebugUnitTest")

    executionData(
        layout.buildDirectory.file(
            "jacoco/testDebugUnitTest.exec"
        )
    )

    classDirectories.setFrom(
        fileTree(
            layout.buildDirectory.dir(
                "intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes"
            )
        ) {
            include("com/example/martinichef_grupo14/**")
            exclude("**/R.class", "**/R$*.class", "**/BuildConfig.class")
        }
    )

    sourceDirectories.setFrom(
        files("src/main/java", "src/main/kotlin")
    )

    reports {
        html.required.set(true)
        xml.required.set(true)

        html.outputLocation.set(
            layout.buildDirectory.dir("reports/jacoco/completo")
        )

        xml.outputLocation.set(
            layout.buildDirectory.file("reports/jacoco/completo.xml")
        )
    }
}