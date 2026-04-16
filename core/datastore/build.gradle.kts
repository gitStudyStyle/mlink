plugins {
    alias(libs.plugins.mlink.android.library)
    alias(libs.plugins.mlink.hilt)
}

android {
    namespace = "kr.co.meta_m.metahub_mlink.core.datastore"
}

dependencies {
    implementation(projects.core.common)
    implementation(projects.core.model)

    implementation(libs.androidx.dataStore)
    implementation(libs.timber)
}