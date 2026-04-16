plugins {
    alias(libs.plugins.mlink.android.library)
    alias(libs.plugins.mlink.hilt)
}

android {
    namespace = "kr.co.meta_m.metahub_mlink.core.notifications"
}

dependencies {
    api(projects.core.model)

    implementation(projects.core.common)

    implementation(libs.androidx.core.ktx)

    compileOnly(platform(libs.androidx.compose.bom))
}