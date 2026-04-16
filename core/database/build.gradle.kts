plugins {
    alias(libs.plugins.mlink.android.library)
    alias(libs.plugins.mlink.android.library.room)
    alias(libs.plugins.mlink.hilt)
}

android {
    namespace = "kr.co.meta_m.metahub_mlink.core.database"
}

dependencies {
    api(projects.core.model)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}