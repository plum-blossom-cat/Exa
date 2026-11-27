plugins {
    alias(mihonx.plugins.android.library)
    alias(mihonx.plugins.compose)

    alias(mihonx.plugins.spotless)
}

android {
    namespace = "mihon.presentation.glass"
}

dependencies {
    implementation(libs.androidx.annotation)
    api(libs.androidx.compose.foundation)
    api(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.uiUtil)
}
