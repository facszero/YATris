plugins {
    id("com.android.application")
}

// En GitHub Actions el número de ejecución sirve de versionCode, así cada APK actualiza a la anterior
val runNumber = (System.getenv("GITHUB_RUN_NUMBER") ?: "1").toInt()
// Firma de release opcional: si no hay keystore configurado, se firma con la clave de depuración
val keystorePath: String? = System.getenv("YATRIS_KEYSTORE")

android {
    namespace = "io.github.facszero.yatris"
    compileSdk = 35

    defaultConfig {
        applicationId = "io.github.facszero.yatris"
        minSdk = 26
        targetSdk = 35
        versionCode = runNumber
        versionName = "1.0.$runNumber"
    }

    signingConfigs {
        if (keystorePath != null) {
            create("release") {
                storeFile = file(keystorePath)
                storePassword = System.getenv("YATRIS_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("YATRIS_KEY_ALIAS")
                keyPassword = System.getenv("YATRIS_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = if (keystorePath != null) signingConfigs.getByName("release")
                            else signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }
}

// El juego es el mismo index.html de la raíz del repositorio: se copia a assets en cada compilación,
// así la versión web y la APK nunca se separan.
val copyGame by tasks.registering(Copy::class) {
    from(rootProject.file("../index.html"))
    into(layout.projectDirectory.dir("src/main/assets"))
}
tasks.named("preBuild") { dependsOn(copyGame) }
