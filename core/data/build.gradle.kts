plugins {
    alias(libs.plugins.mlink.android.library)
    alias(libs.plugins.mlink.hilt)
    id("kotlinx-serialization")
}

android {
    namespace = "kr.co.meta_m.metahub_mlink.core.data"
}

dependencies {
    implementation(projects.core.common)
    implementation(projects.core.database)
    implementation(projects.core.datastore)
    implementation(projects.core.network)
    implementation(projects.core.notifications)

    implementation(libs.kotlinx.serialization.json)
    implementation(libs.timber)
    implementation(libs.paging.runtime)
}