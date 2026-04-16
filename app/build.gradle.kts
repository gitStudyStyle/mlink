import java.util.Properties

plugins {
    alias(libs.plugins.mlink.android.application)
    alias(libs.plugins.mlink.android.application.compose)
    alias(libs.plugins.mlink.hilt)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.google.gms)
    alias(libs.plugins.firebase.crashlytics)
}

android {
    /**
     * root/signing 폴더에 signing.properties 파일과 mlink.jks 파일이 필수로 있어야 함.
     * - mlink.jks : Android Keystore 파일
     * - signing.properties : Android Keystore 및 서명 파일의 비밀번호
     */
    signingConfigs {
        val propertiesFile = rootProject.file("signing/signing.properties")
        val properties =
            Properties().apply {
                if (propertiesFile.exists()) propertiesFile.inputStream().use { load(it) }
            }
        create("mlink") {
            val storePath = properties["STORE_FILE"]?.toString() ?: "signing/mlink.jks"
            val jksFile = rootProject.file(storePath)
            if (!jksFile.exists()) error("Store file not found: $storePath")

            storeFile = jksFile
            storePassword = properties["STORE_PASSWORD"]?.toString()
            keyAlias = properties["KEY_ALIAS"]?.toString()
            keyPassword = properties["KEY_PASSWORD"]?.toString()
            enableV3Signing = true
            enableV4Signing = true
        }
    }
    namespace = "kr.co.meta_m.metahub_mlink"

    defaultConfig {
        applicationId = "kr.co.meta_m.metahub_mlink"
        versionCode = 30
        versionName = "1.2.6"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    flavorDimensions += "version"
    productFlavors {
        create("production") {
            dimension = "version"
            // 프로덕션 버전 (기본값과 동일)
            // applicationIdSuffix 없음 = "kr.co.meta_m.metahub_mlink"
            resValue("string", "app_name", "Mlink")
        }
        create("beta") {
            dimension = "version"
            // 베타 버전 패키지명: kr.co.meta_m.metahub_mlink.beta
            // 프로덕션과 동시 설치 가능하도록 applicationIdSuffix 사용
            applicationIdSuffix = ".beta"
            versionNameSuffix = "-beta"
            resValue("string", "app_name", "Mlink (Beta)")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("mlink")
        }
    }

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    implementation(projects.core.common)
    implementation(projects.core.data)
    implementation(projects.core.designsystem)
    implementation(projects.core.network)
    implementation(projects.core.notifications)
    implementation(projects.core.ui)
    implementation(projects.core.model)

    implementation(projects.feature.callHistory)
    implementation(projects.feature.consultations)
    implementation(projects.feature.customerManagement)
    implementation(projects.feature.customers)
    implementation(projects.feature.home)
    implementation(projects.feature.login)
    implementation(projects.feature.main)
    implementation(projects.feature.messages)
    implementation(projects.feature.permission)
    implementation(projects.feature.recorder)
    implementation(projects.feature.recordings)
    implementation(projects.feature.resendFiles)
    implementation(projects.feature.settings)
    implementation(projects.feature.splash)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)

    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.androidx.navigation.compose)

    implementation(libs.kotlinx.serialization.json)

    implementation(libs.timber)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.message)

    implementation(libs.work.runtime.ktx)
}