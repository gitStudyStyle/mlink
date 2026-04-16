plugins {
    alias(libs.plugins.mlink.android.feature)
    alias(libs.plugins.mlink.android.library.compose)
}

android {
    namespace = "kr.co.meta_m.metahub_mlink.feature.home"
}

dependencies {
    implementation(libs.coil.compose)
    implementation(libs.coil.svg)
}