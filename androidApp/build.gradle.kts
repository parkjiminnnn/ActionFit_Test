import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
}
// Release 서명 정보. 서명 키와 비밀번호는 git에 올리지 않고 프로젝트 루트의 keystore.properties(git 제외)에서 읽는다.
val releaseSigning: Properties? =
    providers
        .fileContents(rootProject.layout.projectDirectory.file("keystore.properties"))
        .asText
        .orNull
        ?.let { text -> Properties().apply { load(text.reader()) } }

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
    signingConfigs {
        releaseSigning?.let { props ->
            create("release") {
                storeFile = rootProject.file(props.getProperty("storeFile"))
                storePassword = props.getProperty("storePassword")
                keyAlias = props.getProperty("keyAlias")
                keyPassword = props.getProperty("keyPassword")
            }
        }
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("release")
            // 코드 축소는 끈다. 켜면 직렬화·Ktor 등이 쓰는 클래스가 지워지지 않도록 keep 규칙을 확인해야 한다.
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

// 서명 정보 없이 Release APK를 만들지 않는다. 서명하지 않은 APK는 기기에 설치할 수 없다.
tasks.matching { it.name == "packageRelease" }.configureEach {
    val signed = releaseSigning != null
    doFirst {
        check(signed) { "Release 빌드에는 프로젝트 루트의 keystore.properties가 필요합니다. README의 Release 빌드 방법을 참고하세요." }
    }
}
