package kr.co.meta_m.metahub_mlink.core.data.util

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

internal suspend inline fun <T> commitNonCancellable(crossinline block: suspend () -> T): T =
    withContext(NonCancellable) { block() }