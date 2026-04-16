plugins {
    alias(libs.plugins.mlink.android.feature)
    alias(libs.plugins.mlink.android.library.compose)
}

android {
    namespace = "kr.co.meta_m.metahub_mlink.feature.splash"
}

dependencies {
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.message)
}