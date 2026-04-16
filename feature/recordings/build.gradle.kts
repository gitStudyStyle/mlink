plugins {
    alias(libs.plugins.mlink.android.feature)
    alias(libs.plugins.mlink.android.library.compose)
}

android {
    namespace = "kr.co.meta_m.metahub_mlink.feature.recordings"
}

dependencies {
    implementation(projects.core.playercontroller)
    implementation(projects.core.datastore)
}