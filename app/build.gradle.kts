plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.roccoapps.diagmemo"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.roccoapps.diagmemo"
        minSdk = 26
        targetSdk = 34
        versionCode = 2
        versionName = "1.0.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Dati del repo GitHub usati dal controllo autoaggiornamenti (nessun
        // segreto: il repo è pubblico e l'API Releases non richiede token).
        buildConfigField("String", "REPO_OWNER", "\"rocco92rc-png\"")
        buildConfigField("String", "REPO_NAME", "\"diagmemo\"")
    }

    // Firma dedicata. La chiave NON è versionata (il repo è pubblico): in locale
    // sta in app/diagmemo.keystore, su GitHub Actions viene ricreata da un secret
    // cifrato. Usando sempre lo stesso keystore, ogni APK ha lo stesso
    // certificato — condizione necessaria perché l'app possa aggiornarsi da sola.
    // Se il keystore non è presente (es. un contributor esterno), si builda
    // comunque, semplicemente senza firma di release.
    val keystoreFile = file("diagmemo.keystore")
    val keystorePresente = keystoreFile.exists()
    signingConfigs {
        if (keystorePresente) {
            create("diagmemo") {
                storeFile = keystoreFile
                storePassword = System.getenv("DIAGMEMO_STORE_PASSWORD") ?: "diagmemo"
                keyAlias = System.getenv("DIAGMEMO_KEY_ALIAS") ?: "diagmemo"
                keyPassword = System.getenv("DIAGMEMO_KEY_PASSWORD") ?: "diagmemo"
            }
        }
    }

    buildTypes {
        debug {
            if (keystorePresente) signingConfig = signingConfigs.getByName("diagmemo")
        }
        release {
            isMinifyEnabled = false
            if (keystorePresente) signingConfig = signingConfigs.getByName("diagmemo")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.8"
    }
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

// Il worker JVM dei test non eredita org.gradle.jvmargs: gli passiamo lo stesso
// trustStore WINDOWS-ROOT così Robolectric può scaricare l'android-all jar
// attraverso il TLS intercettato dall'antivirus (vedi nota in gradle.properties).
tasks.withType<Test>().configureEach {
    // Serve solo su Windows (TLS intercettato dall'antivirus). Su Linux/CI il
    // tipo di trustStore WINDOWS-ROOT non esiste e romperebbe i download.
    if (System.getProperty("os.name").orEmpty().startsWith("Windows")) {
        jvmArgs("-Djavax.net.ssl.trustStoreType=WINDOWS-ROOT")
    }
}

// Il test Compose (createComposeRule) ha bisogno dell'activity fornita da
// `ui-test-manifest`, disponibile solo nella variante debug. Lo eseguiamo quindi
// nella sola variante debug ed escludiamo dalla release, dove mancherebbe il
// manifest di test (i test di logica girano invece su entrambe le varianti).
tasks.matching { it.name == "testReleaseUnitTest" }.configureEach {
    this as Test
    exclude("**/ComposeRipassaTest*")
}

dependencies {
    // Room (KSP, non kapt)
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    // Core / lifecycle / compose
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.7.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    implementation("androidx.activity:activity-compose:1.8.2")
    implementation(platform("androidx.compose:compose-bom:2024.02.02"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")

    // Unit test
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
    testImplementation("androidx.room:room-testing:2.6.1")
    testImplementation("org.robolectric:robolectric:4.11.1")
    testImplementation("androidx.test:core:1.5.0")
    testImplementation("androidx.test.ext:junit:1.1.5")
    testImplementation("androidx.arch.core:core-testing:2.2.0")
    // Compose test sotto Robolectric (test #3)
    testImplementation(platform("androidx.compose:compose-bom:2024.02.02"))
    testImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    debugImplementation("androidx.compose.ui:ui-tooling")

    // Instrumented test (facoltativi)
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.02.02"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
}
