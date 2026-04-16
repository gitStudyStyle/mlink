plugins {
    alias(libs.plugins.mlink.android.library)
    alias(libs.plugins.mlink.hilt)
    id("kotlinx-serialization")
}

android {
    namespace = "kr.co.meta_m.metahub_mlink.core.network"

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        debug {
            buildConfigField("String", "BASE_URL", "\"https://mlinkserver.metahub.co.kr:3331\"")
        }
        release {
            buildConfigField("String", "BASE_URL", "\"https://mlinkserver.metahub.co.kr:3331\"")
        }
    }
}

dependencies {
    implementation(projects.core.common)
    implementation(projects.core.model)
    implementation(projects.core.datastore)

    implementation(libs.timber)
    implementation(libs.kotlinx.serialization.json)
    implementation(platform(libs.okhttp.bom))
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.kotlinx.serialization)
}