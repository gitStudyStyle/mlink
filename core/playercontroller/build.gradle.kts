plugins {
    alias(libs.plugins.mlink.android.library)
    alias(libs.plugins.mlink.hilt)
}

android {
    namespace = "kr.co.meta_m.metahub_mlink.core.playercontroller"
}

dependencies {
    implementation(projects.core.model)
    implementation(projects.core.datastore)
}