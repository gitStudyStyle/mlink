plugins {
    alias(libs.plugins.mlink.android.library)
    alias(libs.plugins.mlink.android.library.compose)
    alias(libs.plugins.mlink.hilt)
}

android {
    namespace = "kr.co.meta_m.metahub_mlink.core.ui"
}

dependencies {
    api(projects.core.designsystem)
    api(projects.core.model)
    api(projects.core.common)

    implementation(libs.coil.compose)
    implementation(libs.androidx.lifecycle.viewModelCompose)
}