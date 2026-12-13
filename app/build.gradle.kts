import groovy.json.JsonSlurper

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

val appPackageName = "com.example.allergytrack"
val firebaseConfigFile = file("google-services.json")
val hasFirebaseConfig = firebaseConfigFile.isFile
if (hasFirebaseConfig) {
    val config = JsonSlurper().parse(firebaseConfigFile) as Map<*, *>
    val clients = (config["client"] as? List<*>)?.filterIsInstance<Map<*, *>>().orEmpty()
    val androidClient = clients.firstOrNull { client ->
        val clientInfo = client["client_info"] as? Map<*, *>
        val androidInfo = clientInfo?.get("android_client_info") as? Map<*, *>
        androidInfo?.get("package_name") == appPackageName
    }
    val oauthClients = (androidClient?.get("oauth_client") as? List<*>)?.filterIsInstance<Map<*, *>>().orEmpty()
    if (oauthClients.none { it["client_type"] == 3 && (it["client_id"] as? String)?.isNotBlank() == true }) {
        throw GradleException(
            "google-services.json belum memiliki Web OAuth client untuk $appPackageName. " +
                "Di Firebase Console: simpan SHA-1 aplikasi, aktifkan Authentication > Google, " +
                "lalu unduh ulang google-services.json dan timpa file di folder app."
        )
    }
    apply(plugin = "com.google.gms.google-services")
}

android {
    namespace = "com.example.allergytrack"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = appPackageName
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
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
    if (!hasFirebaseConfig) sourceSets["main"].res.srcDir("src/unconfigured/res")
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)
    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services)
    implementation(libs.googleid)
    implementation(libs.kotlinx.coroutines.play.services)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    testImplementation(libs.junit)
    testImplementation(libs.sqlite.jdbc)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
