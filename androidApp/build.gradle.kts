import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
}
dependencies {
    implementation(project(":shared"))

    implementation(libs.androidx.activity.compose)

    implementation(libs.compose.uiToolingPreview)
    debugImplementation(libs.compose.uiTooling)
}

android {
    namespace = "io.github.parkjiminnnn.actionfit_test"
    compileSdk {
        version =
            release(
                libs.versions.android.compileSdk
                    .get()
                    .toInt(),
            ) {
                minorApiLevel =
                    libs.versions.android.compileSdkMinor
                        .get()
                        .toInt()
            }
    }

    defaultConfig {
        applicationId = "io.github.parkjiminnnn.actionfit_test"
        minSdk =
            libs.versions.android.minSdk
                .get()
                .toInt()
        targetSdk =
            libs.versions.android.targetSdk
                .get()
                .toInt()
        versionCode = 1
        versionName = "1.0"

        // 서버 선택. 기본은 앱 내장 Mock 서버이고, 실서버는 -PuseMock=false -PbaseUrl=<주소/> 로 빌드한다.
        val useMock = providers.gradleProperty("useMock").orNull?.toBoolean() ?: true
        val baseUrl = providers.gradleProperty("baseUrl").orNull
        check(useMock || baseUrl != null) { "useMock=false이면 -PbaseUrl=<서버 주소/> 를 함께 지정해야 합니다." }
        buildConfigField("boolean", "USE_MOCK", useMock.toString())
        buildConfigField("String", "BASE_URL", "\"${baseUrl.orEmpty()}\"")
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}
