plugins {
    alias(libs.plugins.mlink.android.library)
}

android {
    namespace = "kr.co.meta_m.metahub_mlink.core.common"
}

dependencies {
    implementation(libs.timber)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
}