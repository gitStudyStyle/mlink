plugins {
    alias(libs.plugins.mlink.android.feature)
    alias(libs.plugins.mlink.android.library.compose)
}

android {
    namespace = "kr.co.meta_m.metahub_mlink.feature.main"
}

dependencies {
    implementation(projects.feature.home)
    implementation(projects.feature.customers)
    implementation(projects.feature.callHistory)
    implementation(projects.feature.recordings)
    implementation(projects.feature.recorder)
}