package kr.co.meta_m.metahub_mlink.feature.splash

internal enum class SplashState {
    FirstRun,
    NeedRuntimePermission,
    NeedOverlayPermission,
    NeedFcm,
    GoLogin,
    Idle
}